package com.example.ramadan

import android.icu.util.IslamicCalendar
import android.icu.util.ULocale
import com.example.ui.components.toBengaliDigits
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/**
 * Pure Kotlin astronomical prayer time engine calibrated for Bangladesh (UTC+6,
 * Karachi/Islamic Foundation method: Fajr 18°, Maghrib 0.833° solar depression
 * with standard Bangladesh Ihtiyat: Sehri -3 min before Fajr, Iftar +1 min after sunset).
 * Also performs silent live coordinate-based sync from Aladhan API when online.
 */
object PrayerTimeCalculator {
  private val bdTz = TimeZone.getTimeZone("Asia/Dhaka")
  private val bdIcuTz = android.icu.util.TimeZone.getTimeZone("Asia/Dhaka")
  private val syncedTodayCache = ConcurrentHashMap<String, DayClock>()

  private val bnMonths = arrayOf(
    "জানু", "ফেব্রু", "মার্চ", "এপ্রিল", "মে", "জুন",
    "জুলাই", "আগস্ট", "সেপ্টে", "অক্টো", "নভে", "ডিসে",
  )
  private val bnWeekdays = arrayOf(
    "রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি",
  )

  data class DayClock(
    val sehriHour: Int,
    val sehriMin: Int,
    val fajrHour: Int,
    val fajrMin: Int,
    val iftarHour: Int,
    val iftarMin: Int,
  )

  fun calculateForDate(city: BangladeshCity, year: Int, monthZeroBased: Int, dayOfMonth: Int): DayClock {
    val jd = julianDate(year, monthZeroBased + 1, dayOfMonth)
    val tzOffset = 6.0 // Bangladesh Standard Time UTC+6
    val d = jd - 2451545.0

    val g = fixAngle(357.529 + 0.98560028 * d)
    val q = fixAngle(280.459 + 0.98564736 * d)
    val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
    val e = 23.439 - 0.00000036 * d
    val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
    val decl = asinDeg(sinDeg(e) * sinDeg(l))
    val rawEq = q / 15.0 - fixHour(ra)
    val eqTime = when {
      rawEq > 12.0 -> rawEq - 24.0
      rawEq < -12.0 -> rawEq + 24.0
      else -> rawEq
    }
    val noon = fixHour(12.0 + tzOffset - city.longitude / 15.0 - eqTime)

    val fajrAngle = 18.0
    val maghribAngle = 0.833 // standard horizon sunset with atmospheric refraction

    val fajrTime = noon - sunAngleTime(fajrAngle, city.latitude, decl)
    val maghribTime = noon + sunAngleTime(maghribAngle, city.latitude, decl)

    val (fH, fM) = toHourMin(fajrTime)
    // Islamic Foundation Bangladesh Ihtiyat: Sehri ends 3 minutes before Fajr start
    var sTotal = fH * 60 + fM - 3
    if (sTotal < 0) sTotal += 1440
    val sH = sTotal / 60
    val sM = sTotal % 60

    val (sunsetH, sunsetM) = toHourMin(maghribTime)
    // Islamic Foundation Bangladesh Ihtiyat: Iftar begins 1 minute after true sunset
    val mTotal = (sunsetH * 60 + sunsetM + 1) % 1440
    val mH = mTotal / 60
    val mM = mTotal % 60

    return DayClock(sH, sM, fH, fM, mH, mM)
  }

  fun getTodayClock(city: BangladeshCity): DayClock {
    syncedTodayCache[city.id]?.let { return it }
    val cal = Calendar.getInstance(bdTz)
    return calculateForDate(
      city,
      cal.get(Calendar.YEAR),
      cal.get(Calendar.MONTH),
      cal.get(Calendar.DAY_OF_MONTH),
    )
  }

  fun getTodayTimes(city: BangladeshCity): TodayFastTimes {
    val cal = Calendar.getInstance(bdTz)
    val y = cal.get(Calendar.YEAR)
    val m = cal.get(Calendar.MONTH)
    val d = cal.get(Calendar.DAY_OF_MONTH)
    val clock = getTodayClock(city)

    val sehriCal = Calendar.getInstance(bdTz).apply {
      set(y, m, d, clock.sehriHour, clock.sehriMin, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val iftarCal = Calendar.getInstance(bdTz).apply {
      set(y, m, d, clock.iftarHour, clock.iftarMin, 0)
      set(Calendar.MILLISECOND, 0)
    }

    return TodayFastTimes(
      sehriLastTimeBn = formatTimeBn(clock.sehriHour, clock.sehriMin),
      fajrTimeBn = formatTimeBn(clock.fajrHour, clock.fajrMin),
      iftarTimeBn = formatTimeBn(clock.iftarHour, clock.iftarMin),
      sehriEpochMillis = sehriCal.timeInMillis,
      iftarEpochMillis = iftarCal.timeInMillis,
      sourceNoteBn = "${city.nameBn} • স্থানীয় সময়",
    )
  }

  fun getActiveRamadanHijriYear(): Int {
    return try {
      val ic = IslamicCalendar(bdIcuTz, ULocale("en@calendar=islamic-umalqura"))
      val hYear = ic.get(IslamicCalendar.YEAR)
      val hMonth = ic.get(IslamicCalendar.MONTH)
      if (hMonth > IslamicCalendar.RAMADAN) hYear + 1 else hYear
    } catch (_: Exception) {
      1448
    }
  }

  /**
   * Generates a complete 30-day Ramadan timetable for the current or upcoming Hijri year
   * using exact solar astronomy so it is always accurate even offline.
   */
  fun generateOfflineRamadanSchedule(city: BangladeshCity): List<RamadanDaySchedule> {
    val startCal = try {
      val hijriYear = getActiveRamadanHijriYear()
      val ic = IslamicCalendar(bdIcuTz, ULocale("en@calendar=islamic-umalqura"))
      ic.set(hijriYear, IslamicCalendar.RAMADAN, 1, 0, 0, 0)
      val millis = ic.timeInMillis
      Calendar.getInstance(bdTz).apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    } catch (_: Exception) {
      Calendar.getInstance(bdTz).apply {
        set(2027, Calendar.FEBRUARY, 8, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }
    }

    val todayCal = Calendar.getInstance(bdTz)
    val todayIso = String.format(
      "%04d-%02d-%02d",
      todayCal.get(Calendar.YEAR),
      todayCal.get(Calendar.MONTH) + 1,
      todayCal.get(Calendar.DAY_OF_MONTH),
    )

    return (1..30).map { ramadanDay ->
      val cur = (startCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, ramadanDay - 1) }
      val y = cur.get(Calendar.YEAR)
      val m = cur.get(Calendar.MONTH)
      val d = cur.get(Calendar.DAY_OF_MONTH)
      val iso = String.format("%04d-%02d-%02d", y, m + 1, d)
      val wDay = cur.get(Calendar.DAY_OF_WEEK) - 1
      val clock = calculateForDate(city, y, m, d)

      val ashra = when {
        ramadanDay <= 10 -> "রহমত"
        ramadanDay <= 20 -> "মাগফিরাত"
        else -> "নাজাত"
      }

      RamadanDaySchedule(
        ramadanDay = ramadanDay,
        dateLabelBn = "${d.toBengaliDigits()} ${bnMonths[m]}",
        weekdayBn = bnWeekdays[wDay.coerceIn(0, 6)],
        ashraLabelBn = ashra,
        sehriLastTimeBn = formatTimeBn(clock.sehriHour, clock.sehriMin),
        fajrTimeBn = formatTimeBn(clock.fajrHour, clock.fajrMin),
        iftarTimeBn = formatTimeBn(clock.iftarHour, clock.iftarMin),
        sehriHour = clock.sehriHour,
        sehriMinute = clock.sehriMin,
        iftarHour = clock.iftarHour,
        iftarMinute = clock.iftarMin,
        isoDate = iso,
        isToday = iso == todayIso,
      )
    }
  }

  /**
   * Silently syncs today's exact Sehri & Iftar times by city coordinates from Aladhan API.
   */
  suspend fun fetchTodayTimesFromApi(city: BangladeshCity): TodayFastTimes? =
    withContext(Dispatchers.IO) {
      var conn: HttpURLConnection? = null
      try {
        val cal = Calendar.getInstance(bdTz)
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH)
        val d = cal.get(Calendar.DAY_OF_MONTH)
        val dateStr = String.format("%02d-%02d-%04d", d, m + 1, y)
        val urlStr =
          "https://api.aladhan.com/v1/timings/$dateStr?latitude=${city.latitude}&longitude=${city.longitude}&method=1&timezonestring=Asia/Dhaka"
        conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
          connectTimeout = 6000
          readTimeout = 6000
          requestMethod = "GET"
        }
        if (conn.responseCode != 200) return@withContext null
        val json = JSONObject(conn.inputStream.bufferedReader().readText())
        val timings = json.optJSONObject("data")?.optJSONObject("timings") ?: return@withContext null

        val fajrRaw = timings.getString("Fajr").substringBefore(" ")
        val maghribRaw = timings.getString("Maghrib").substringBefore(" ")
        val (fH, fM) = parseHm(fajrRaw)
        val (sunsetH, sunsetM) = parseHm(maghribRaw)

        var sTotal = fH * 60 + fM - 3
        if (sTotal < 0) sTotal += 1440
        val sH = sTotal / 60
        val sM = sTotal % 60

        val mTotal = (sunsetH * 60 + sunsetM + 1) % 1440
        val mH = mTotal / 60
        val mM = mTotal % 60

        val clock = DayClock(sH, sM, fH, fM, mH, mM)
        syncedTodayCache[city.id] = clock

        val sehriCal = Calendar.getInstance(bdTz).apply {
          set(y, m, d, sH, sM, 0)
          set(Calendar.MILLISECOND, 0)
        }
        val iftarCal = Calendar.getInstance(bdTz).apply {
          set(y, m, d, mH, mM, 0)
          set(Calendar.MILLISECOND, 0)
        }

        TodayFastTimes(
          sehriLastTimeBn = formatTimeBn(sH, sM),
          fajrTimeBn = formatTimeBn(fH, fM),
          iftarTimeBn = formatTimeBn(mH, mM),
          sehriEpochMillis = sehriCal.timeInMillis,
          iftarEpochMillis = iftarCal.timeInMillis,
          sourceNoteBn = "${city.nameBn} • স্থানীয় সময়",
        )
      } catch (_: Exception) {
        null
      } finally {
        conn?.disconnect()
      }
    }

  /**
   * Silently syncs the 30-day Ramadan timetable by city coordinates from Aladhan public API.
   * Returns null gracefully on any network issue so offline astronomical times remain active.
   */
  suspend fun fetchRamadanFromApi(
    city: BangladeshCity,
    hijriYear: Int = getActiveRamadanHijriYear(),
  ): List<RamadanDaySchedule>? =
    withContext(Dispatchers.IO) {
      var conn: HttpURLConnection? = null
      try {
        val urlStr =
          "https://api.aladhan.com/v1/hijriCalendar/$hijriYear/9?latitude=${city.latitude}&longitude=${city.longitude}&method=1&timezonestring=Asia/Dhaka"
        conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
          connectTimeout = 6000
          readTimeout = 6000
          requestMethod = "GET"
        }
        if (conn.responseCode != 200) return@withContext null
        val json = JSONObject(conn.inputStream.bufferedReader().readText())
        val data = json.optJSONArray("data") ?: return@withContext null
        if (data.length() < 28) return@withContext null

        val todayCal = Calendar.getInstance(bdTz)
        val todayIso = String.format(
          "%04d-%02d-%02d",
          todayCal.get(Calendar.YEAR),
          todayCal.get(Calendar.MONTH) + 1,
          todayCal.get(Calendar.DAY_OF_MONTH),
        )

        val result = mutableListOf<RamadanDaySchedule>()
        for (i in 0 until data.length()) {
          val obj = data.getJSONObject(i)
          val timings = obj.getJSONObject("timings")
          val dateObj = obj.getJSONObject("date")
          val greg = dateObj.getJSONObject("gregorian")
          val gDay = greg.getString("day").toIntOrNull() ?: (i + 1)
          val gMonth = greg.getJSONObject("month").getInt("number") - 1
          val gYear = greg.getString("year").toIntOrNull() ?: 2027
          val iso = String.format("%04d-%02d-%02d", gYear, gMonth + 1, gDay)

          val fajrRaw = timings.getString("Fajr").substringBefore(" ")
          val maghribRaw = timings.getString("Maghrib").substringBefore(" ")
          val (fH, fM) = parseHm(fajrRaw)
          val (sunsetH, sunsetM) = parseHm(maghribRaw)

          var sTotal = fH * 60 + fM - 3
          if (sTotal < 0) sTotal += 1440
          val sH = sTotal / 60
          val sM = sTotal % 60

          val mTotal = (sunsetH * 60 + sunsetM + 1) % 1440
          val mH = mTotal / 60
          val mM = mTotal % 60

          val cur = Calendar.getInstance(bdTz).apply { set(gYear, gMonth, gDay) }
          val wDay = (cur.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
          val rDay = i + 1
          val ashra = when {
            rDay <= 10 -> "রহমত"
            rDay <= 20 -> "মাগফিরাত"
            else -> "নাজাত"
          }

          result.add(
            RamadanDaySchedule(
              ramadanDay = rDay,
              dateLabelBn = "${gDay.toBengaliDigits()} ${bnMonths[gMonth.coerceIn(0, 11)]}",
              weekdayBn = bnWeekdays[wDay],
              ashraLabelBn = ashra,
              sehriLastTimeBn = formatTimeBn(sH, sM),
              fajrTimeBn = formatTimeBn(fH, fM),
              iftarTimeBn = formatTimeBn(mH, mM),
              sehriHour = sH,
              sehriMinute = sM,
              iftarHour = mH,
              iftarMinute = mM,
              isoDate = iso,
              isToday = iso == todayIso,
            )
          )
        }
        result
      } catch (_: Exception) {
        null
      } finally {
        conn?.disconnect()
      }
    }

  private fun parseHm(hm: String): Pair<Int, Int> {
    val parts = hm.split(":")
    return Pair(parts.getOrNull(0)?.toIntOrNull() ?: 5, parts.getOrNull(1)?.toIntOrNull() ?: 0)
  }

  fun formatTimeBn(hour24: Int, minute: Int): String {
    val period = if (hour24 < 12) "ভোর" else if (hour24 < 16) "দুপুর" else "সন্ধ্যা"
    val h12 = when {
      hour24 == 0 -> 12
      hour24 > 12 -> hour24 - 12
      else -> hour24
    }
    val minStr = minute.toString().padStart(2, '0').map {
      if (it in '0'..'9') charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')[it - '0'] else it
    }.joinToString("")
    return "$period ${h12.toBengaliDigits()}:$minStr"
  }

  private fun toHourMin(rawHour: Double): Pair<Int, Int> {
    val h = fixHour(rawHour)
    val totalMin = (h * 60.0 + 0.5).toInt() % 1440
    return Pair(totalMin / 60, totalMin % 60)
  }

  private fun sunAngleTime(angle: Double, lat: Double, decl: Double): Double {
    val numerator = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
    val denominator = cosDeg(lat) * cosDeg(decl)
    val ratio = (numerator / denominator).coerceIn(-1.0, 1.0)
    return acosDeg(ratio) / 15.0
  }

  private fun julianDate(year: Int, month: Int, day: Int): Double {
    var y = year
    var m = month
    if (m <= 2) {
      y -= 1
      m += 12
    }
    val a = floor(y / 100.0)
    val b = 2 - a + floor(a / 4.0)
    return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
  }

  private fun sinDeg(d: Double) = sin(Math.toRadians(d))
  private fun cosDeg(d: Double) = cos(Math.toRadians(d))
  private fun asinDeg(x: Double) = Math.toDegrees(asin(x))
  private fun acosDeg(x: Double) = Math.toDegrees(acos(x))
  private fun atan2Deg(y: Double, x: Double) = Math.toDegrees(atan2(y, x))

  private fun fixAngle(a: Double): Double {
    val v = a - 360.0 * floor(a / 360.0)
    return if (v < 0) v + 360.0 else v
  }

  private fun fixHour(a: Double): Double {
    val v = a - 24.0 * floor(a / 24.0)
    return if (v < 0) v + 24.0 else v
  }
}
