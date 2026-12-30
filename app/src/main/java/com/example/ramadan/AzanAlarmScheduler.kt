package com.example.ramadan

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.TimeZone

object AzanAlarmScheduler {
  const val ACTION_SEHRI_ALARM = "com.example.ramadan.ACTION_SEHRI_ALARM"
  const val ACTION_IFTAR_ALARM = "com.example.ramadan.ACTION_IFTAR_ALARM"
  const val EXTRA_TITLE = "extra_title"
  const val EXTRA_BODY = "extra_body"

  private const val REQ_SEHRI = 9001
  private const val REQ_IFTAR = 9002
  private const val AZAN_CACHE_FILE = "azan_recitation.mp3"

  fun getCachedAzanFile(context: Context): File = File(context.filesDir, AZAN_CACHE_FILE)

  fun hasCachedAzan(context: Context): Boolean {
    val file = getCachedAzanFile(context)
    return file.exists() && file.length() > 10_000L
  }

  suspend fun cacheAzanAudio(context: Context): Boolean = withContext(Dispatchers.IO) {
    val target = getCachedAzanFile(context)
    if (target.exists() && target.length() > 10_000L) return@withContext true
    var conn: HttpURLConnection? = null
    try {
      conn = (URL(RamadanRepository.AZAN_AUDIO_URL).openConnection() as HttpURLConnection).apply {
        connectTimeout = 8000
        readTimeout = 15000
        requestMethod = "GET"
      }
      if (conn.responseCode != 200) return@withContext false
      val tmp = File(context.filesDir, "azan_tmp.mp3")
      conn.inputStream.use { input ->
        tmp.outputStream().use { output -> input.copyTo(output) }
      }
      if (tmp.length() > 10_000L) {
        tmp.renameTo(target)
        true
      } else {
        tmp.delete()
        false
      }
    } catch (_: Exception) {
      false
    } finally {
      conn?.disconnect()
    }
  }

  fun scheduleSehriAlarm(
    context: Context,
    city: BangladeshCity,
    minutesBefore: Int,
  ) {
    val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val tz = TimeZone.getTimeZone("Asia/Dhaka")
    val now = Calendar.getInstance(tz)
    val todayClock = PrayerTimeCalculator.calculateForDate(
      city,
      now.get(Calendar.YEAR),
      now.get(Calendar.MONTH),
      now.get(Calendar.DAY_OF_MONTH),
    )

    val trigger = Calendar.getInstance(tz).apply {
      set(Calendar.HOUR_OF_DAY, todayClock.sehriHour)
      set(Calendar.MINUTE, todayClock.sehriMin)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
      add(Calendar.MINUTE, -minutesBefore)
    }

    if (trigger.timeInMillis <= System.currentTimeMillis()) {
      trigger.add(Calendar.DAY_OF_MONTH, 1)
      val nextClock = PrayerTimeCalculator.calculateForDate(
        city,
        trigger.get(Calendar.YEAR),
        trigger.get(Calendar.MONTH),
        trigger.get(Calendar.DAY_OF_MONTH),
      )
      trigger.set(Calendar.HOUR_OF_DAY, nextClock.sehriHour)
      trigger.set(Calendar.MINUTE, nextClock.sehriMin)
      trigger.add(Calendar.MINUTE, -minutesBefore)
    }

    val intent = Intent(context, AzanAlarmReceiver::class.java).apply {
      action = ACTION_SEHRI_ALARM
      putExtra(EXTRA_TITLE, "সাহারির সময় সতর্কতা (${city.nameBn})")
      putExtra(EXTRA_BODY, "সাহারির শেষ সময়ের $minutesBefore মিনিট বাকি। আযান শুনুন ও প্রস্তুতি নিন।")
    }
    val pi = PendingIntent.getBroadcast(
      context,
      REQ_SEHRI,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    setAlarmSafe(am, trigger.timeInMillis, pi)
  }

  fun scheduleIftarAlarm(context: Context, city: BangladeshCity) {
    val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val tz = TimeZone.getTimeZone("Asia/Dhaka")
    val now = Calendar.getInstance(tz)
    val todayClock = PrayerTimeCalculator.calculateForDate(
      city,
      now.get(Calendar.YEAR),
      now.get(Calendar.MONTH),
      now.get(Calendar.DAY_OF_MONTH),
    )

    val trigger = Calendar.getInstance(tz).apply {
      set(Calendar.HOUR_OF_DAY, todayClock.iftarHour)
      set(Calendar.MINUTE, todayClock.iftarMin)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }

    if (trigger.timeInMillis <= System.currentTimeMillis()) {
      trigger.add(Calendar.DAY_OF_MONTH, 1)
      val nextClock = PrayerTimeCalculator.calculateForDate(
        city,
        trigger.get(Calendar.YEAR),
        trigger.get(Calendar.MONTH),
        trigger.get(Calendar.DAY_OF_MONTH),
      )
      trigger.set(Calendar.HOUR_OF_DAY, nextClock.iftarHour)
      trigger.set(Calendar.MINUTE, nextClock.iftarMin)
    }

    val intent = Intent(context, AzanAlarmReceiver::class.java).apply {
      action = ACTION_IFTAR_ALARM
      putExtra(EXTRA_TITLE, "ইফতারের সময় হয়েছে (${city.nameBn})")
      putExtra(EXTRA_BODY, "বিসমিল্লাহ বলে ইফতার করুন। আলহামদুলিল্লাহ!")
    }
    val pi = PendingIntent.getBroadcast(
      context,
      REQ_IFTAR,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    setAlarmSafe(am, trigger.timeInMillis, pi)
  }

  fun cancelSehriAlarm(context: Context) {
    val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent = Intent(context, AzanAlarmReceiver::class.java).apply { action = ACTION_SEHRI_ALARM }
    val pi = PendingIntent.getBroadcast(
      context,
      REQ_SEHRI,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    am.cancel(pi)
  }

  fun cancelIftarAlarm(context: Context) {
    val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent = Intent(context, AzanAlarmReceiver::class.java).apply { action = ACTION_IFTAR_ALARM }
    val pi = PendingIntent.getBroadcast(
      context,
      REQ_IFTAR,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    am.cancel(pi)
  }

  private fun setAlarmSafe(am: AlarmManager, triggerAtMillis: Long, pi: PendingIntent) {
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (am.canScheduleExactAlarms()) {
          am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        } else {
          am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
      } else {
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
      }
    } catch (_: SecurityException) {
      am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
    }
  }
}
