package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AlarmOn
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.UserPrefs
import com.example.ramadan.AzanAlarmScheduler
import com.example.ramadan.AzanPlaybackService
import com.example.ramadan.PrayerTimeCalculator
import com.example.ramadan.RamadanDaySchedule
import com.example.ramadan.RamadanRepository
import com.example.ui.components.toBengaliDigits
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RamadanScreen(
  userPrefs: UserPrefs,
  onSelectCity: (String) -> Unit,
  onToggleSehriAlarm: (Boolean) -> Unit,
  onToggleIftarAlarm: (Boolean) -> Unit,
  onChangeSehriMinutes: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val city = remember(userPrefs.selectedCityId) { RamadanRepository.getCity(userPrefs.selectedCityId) }
  var todayTimes by remember(city) { mutableStateOf(PrayerTimeCalculator.getTodayTimes(city)) }
  var schedule by remember(city) { mutableStateOf(PrayerTimeCalculator.generateOfflineRamadanSchedule(city)) }
  var isAzanCached by remember { mutableStateOf(AzanAlarmScheduler.hasCachedAzan(context)) }
  var isCachingAzan by remember { mutableStateOf(false) }
  var isTestingAzan by remember { mutableStateOf(false) }
  var selectedAshra by remember { mutableStateOf("সব") }
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { /* User decides; alarms still schedule cleanly */ }

  LaunchedEffect(Unit) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      delay(1000L)
    }
  }

  // Silent background auto-sync for selected city (invisible to the user)
  LaunchedEffect(city) {
    coroutineScope {
      val todayDeferred = async { PrayerTimeCalculator.fetchTodayTimesFromApi(city) }
      val scheduleDeferred = async { PrayerTimeCalculator.fetchRamadanFromApi(city) }
      todayDeferred.await()?.let { syncedToday ->
        todayTimes = syncedToday
        if (userPrefs.sehriAlarmEnabled) {
          AzanAlarmScheduler.scheduleSehriAlarm(context, city, userPrefs.sehriMinutesBefore)
        }
        if (userPrefs.iftarAlarmEnabled) {
          AzanAlarmScheduler.scheduleIftarAlarm(context, city)
        }
      }
      scheduleDeferred.await()?.let { syncedSchedule ->
        if (syncedSchedule.isNotEmpty()) {
          schedule = syncedSchedule
        }
      }
    }
  }

  val (nextEventLabel, countdownBn) = remember(nowMillis, todayTimes) {
    val diffMs = when {
      nowMillis < todayTimes.sehriEpochMillis -> {
        Pair("সাহারির শেষ সময় হতে বাকি", todayTimes.sehriEpochMillis - nowMillis)
      }
      nowMillis < todayTimes.iftarEpochMillis -> {
        Pair("ইফতারের সময় হতে বাকি", todayTimes.iftarEpochMillis - nowMillis)
      }
      else -> {
        val tomorrowSehri = todayTimes.sehriEpochMillis + 86_400_000L
        Pair("আগামীকাল সাহারি হতে বাকি", tomorrowSehri - nowMillis)
      }
    }
    val totalSec = (diffMs.second / 1000L).coerceAtLeast(0L)
    val h = (totalSec / 3600L).toInt()
    val m = ((totalSec % 3600L) / 60L).toInt()
    val s = (totalSec % 60L).toInt()
    val fmt = "${h.toBengaliDigits().padStart(2, '০')}:${m.toBengaliDigits().padStart(2, '০')}:${s.toBengaliDigits().padStart(2, '০')}"
    diffMs.first to fmt
  }

  val visibleSchedule = remember(schedule, selectedAshra) {
    when (selectedAshra) {
      "রহমত" -> schedule.filter { it.ramadanDay in 1..10 }
      "মাগফিরাত" -> schedule.filter { it.ramadanDay in 11..20 }
      "নাজাত" -> schedule.filter { it.ramadanDay >= 21 }
      else -> schedule
    }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 700.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Hero Countdown Card
      item {
        Surface(
          shape = RoundedCornerShape(24.dp),
          shadowElevation = 4.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .background(
                Brush.linearGradient(
                  listOf(Color(0xFF0A4732), Color(0xFF0D5E46), Color(0xFF176F6A))
                )
              )
              .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Rounded.NightsStay,
                  contentDescription = null,
                  tint = Color(0xFFFDE6A7),
                  modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = "রমজান সাহারি ও ইফতার",
                  style = MaterialTheme.typography.titleMedium,
                  color = Color.White,
                )
              }
              Surface(
                color = Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(12.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = Color(0xFFFDE6A7),
                    modifier = Modifier.size(14.dp),
                  )
                  Spacer(Modifier.width(4.dp))
                  Text(
                    text = city.nameBn,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                  )
                }
              }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
              Text(
                text = nextEventLabel,
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFFFDE6A7),
              )
              Text(
                text = countdownBn,
                style = MaterialTheme.typography.displaySmall.copy(
                  fontWeight = FontWeight.Bold,
                  fontSize = 40.sp,
                ),
                color = Color.White,
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                color = Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f),
              ) {
                Column(
                  modifier = Modifier.padding(12.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = Color(0xFFFDE6A7), modifier = Modifier.size(18.dp))
                  Text("আজকের সাহারি শেষ", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                  Text(
                    text = todayTimes.sehriLastTimeBn,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                  )
                }
              }
              Surface(
                color = Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f),
              ) {
                Column(
                  modifier = Modifier.padding(12.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = Color(0xFFFDE6A7), modifier = Modifier.size(18.dp))
                  Text("আজকের ইফতার", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                  Text(
                    text = todayTimes.iftarTimeBn,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                  )
                }
              }
            }
          }
        }
      }

      // Division / City Picker
      item {
        Text(
          text = "আপনার বিভাগ নির্বাচন করুন",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(6.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(RamadanRepository.cities, key = { it.id }) { c ->
            FilterChip(
              selected = c.id == userPrefs.selectedCityId,
              onClick = { onSelectCity(c.id) },
              label = { Text(c.nameBn) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
              ),
              modifier = Modifier.testTag("city_chip_${c.id}"),
            )
          }
        }
      }

      // Azan Alarm Control Card
      item {
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                  .size(40.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primaryContainer),
              ) {
                Icon(
                  imageVector = if (userPrefs.sehriAlarmEnabled || userPrefs.iftarAlarmEnabled) Icons.Rounded.AlarmOn else Icons.Rounded.Alarm,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(22.dp),
                )
              }
              Spacer(Modifier.width(10.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "আযান অ্যালার্ম সেটিংস",
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = "নির্ধারিত সময়ে সুন্দর আযানের ধ্বনি বেজে উঠবে",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            // Sehri Alarm Switch
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("সাহারি অ্যালার্ম", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
                Text(
                  "শেষ সময়ের ${userPrefs.sehriMinutesBefore.toBengaliDigits()} মিনিট আগে আযান",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Switch(
                checked = userPrefs.sehriAlarmEnabled,
                onCheckedChange = { enable ->
                  if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  }
                  onToggleSehriAlarm(enable)
                  if (enable && !isAzanCached) {
                    scope.launch {
                      isCachingAzan = true
                      isAzanCached = AzanAlarmScheduler.cacheAzanAudio(context)
                      isCachingAzan = false
                    }
                  }
                },
                modifier = Modifier.testTag("sehri_alarm_switch"),
              )
            }

            // Minutes before selector — equal-width single-line buttons that never break vertically
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf(10, 15, 30).forEach { mins ->
                val isSelected = userPrefs.sehriMinutesBefore == mins
                Surface(
                  onClick = { onChangeSehriMinutes(mins) },
                  shape = RoundedCornerShape(12.dp),
                  color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                  border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
                  ),
                  modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("sehri_mins_$mins"),
                ) {
                  Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 4.dp, vertical = 10.dp),
                  ) {
                    Text(
                      text = "${mins.toBengaliDigits()} মিনিট আগে",
                      style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.sp,
                      ),
                      color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                      maxLines = 1,
                      softWrap = false,
                      overflow = TextOverflow.Ellipsis,
                      textAlign = TextAlign.Center,
                    )
                  }
                }
              }
            }

            // Iftar Alarm Switch
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("ইফতার আযান অ্যালার্ম", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
                Text(
                  "ঠিক ইফতারের সময় (${todayTimes.iftarTimeBn})",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
              Switch(
                checked = userPrefs.iftarAlarmEnabled,
                onCheckedChange = { enable ->
                  if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  }
                  onToggleIftarAlarm(enable)
                  if (enable && !isAzanCached) {
                    scope.launch {
                      isCachingAzan = true
                      isAzanCached = AzanAlarmScheduler.cacheAzanAudio(context)
                      isCachingAzan = false
                    }
                  }
                },
                modifier = Modifier.testTag("iftar_alarm_switch"),
              )
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Button(
                onClick = {
                  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                  }
                  if (isTestingAzan) {
                    AzanPlaybackService.stopAzan(context)
                    isTestingAzan = false
                  } else {
                    AzanPlaybackService.startAzan(
                      context = context,
                      title = "আযান পরীক্ষা (${city.nameBn})",
                      body = "সুন্দর আযান তেলাওয়াত চলছে…",
                    )
                    isTestingAzan = true
                  }
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = if (isTestingAzan) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                modifier = Modifier
                  .weight(1f)
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("test_azan_button"),
              ) {
                Icon(
                  imageVector = if (isTestingAzan) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                  text = if (isTestingAzan) "আযান বন্ধ" else "আযান শুনুন",
                  maxLines = 1,
                  softWrap = false,
                  overflow = TextOverflow.Ellipsis,
                )
              }

              OutlinedButton(
                onClick = {
                  scope.launch {
                    isCachingAzan = true
                    isAzanCached = AzanAlarmScheduler.cacheAzanAudio(context)
                    isCachingAzan = false
                  }
                },
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                enabled = !isCachingAzan,
                modifier = Modifier
                  .weight(1f)
                  .defaultMinSize(minHeight = 48.dp),
              ) {
                if (isCachingAzan) {
                  CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                } else {
                  Text(
                    text = if (isAzanCached) "অফলাইন সংরক্ষিত ✓" else "আযান সংরক্ষণ",
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }
          }
        }
      }

      // Authentic Ramadan Duas (Always Arabic + Sahih Bengali Pronunciation + Bengali Meaning)
      item {
        Text(
          text = "রোযার সহীহ দোয়া ও আয়াত",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          NamazArabicPhraseCard(phrase = RamadanRepository.quranFastingVerse)
          NamazArabicPhraseCard(phrase = RamadanRepository.sehriReminderPhrase)
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "নিয়ত প্রসঙ্গে: ${RamadanRepository.sehriNiyatNoteBn}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(12.dp),
            )
          }
          NamazArabicPhraseCard(phrase = RamadanRepository.iftarStartPhrase)
          NamazArabicPhraseCard(phrase = RamadanRepository.iftarEndPhrase)
        }
      }

      // 30-Day Ramadan Timetable Header & Ashra Filter (sync remains completely invisible)
      item {
        Text(
          text = "৩০ দিনের রমজান সময়সূচী (${city.nameBn})",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(listOf("সব", "রহমত", "মাগফিরাত", "নাজাত")) { ashra ->
            FilterChip(
              selected = selectedAshra == ashra,
              onClick = { selectedAshra = ashra },
              label = { Text(ashra) },
            )
          }
        }
      }

      // Timetable Column Headers
      item {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text("রমজান", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(0.9f))
            Text("তারিখ", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.1f))
            Text("সাহারি শেষ", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center, modifier = Modifier.weight(1.2f))
            Text("ইফতার", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.End, modifier = Modifier.weight(1.1f))
          }
        }
      }

      items(visibleSchedule, key = { it.ramadanDay }) { day ->
        RamadanDayRow(day = day)
      }

      item { Spacer(Modifier.height(16.dp)) }
    }
  }
}

@Composable
private fun RamadanDayRow(day: RamadanDaySchedule) {
  val bgColor = if (day.isToday) {
    MaterialTheme.colorScheme.secondaryContainer
  } else {
    MaterialTheme.colorScheme.surfaceContainerLow
  }
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = bgColor,
    border = BorderStroke(
      width = if (day.isToday) 1.5.dp else 1.dp,
      color = if (day.isToday) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant,
    ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(0.9f)) {
        Text(
          text = "${day.ramadanDay.toBengaliDigits()}ম",
          style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = day.ashraLabelBn,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Column(modifier = Modifier.weight(1.1f)) {
        Text(text = day.dateLabelBn, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
        Text(text = "${day.weekdayBn}বার", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Text(
        text = day.sehriLastTimeBn,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier.weight(1.2f),
      )
      Text(
        text = day.iftarTimeBn,
        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.primary,
        textAlign = TextAlign.End,
        modifier = Modifier.weight(1.1f),
      )
    }
  }
}
