package com.example.ramadan

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AzanPlaybackService : Service() {
  private var mediaPlayer: MediaPlayer? = null

  companion object {
    const val CHANNEL_ID = "quran_shikhi_azan_channel"
    const val NOTIFICATION_ID = 2027
    const val ACTION_START = "com.example.ramadan.AZAN_START"
    const val ACTION_STOP = "com.example.ramadan.AZAN_STOP"

    fun startAzan(context: Context, title: String, body: String) {
      val intent = Intent(context, AzanPlaybackService::class.java).apply {
        action = ACTION_START
        putExtra(AzanAlarmScheduler.EXTRA_TITLE, title)
        putExtra(AzanAlarmScheduler.EXTRA_BODY, body)
      }
      ContextCompat.startForegroundService(context, intent)
    }

    fun stopAzan(context: Context) {
      context.stopService(Intent(context, AzanPlaybackService::class.java))
    }
  }

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (intent?.action == ACTION_STOP) {
      stopSelf()
      return START_NOT_STICKY
    }

    val title = intent?.getStringExtra(AzanAlarmScheduler.EXTRA_TITLE) ?: "আযানের সময় হয়েছে"
    val body = intent?.getStringExtra(AzanAlarmScheduler.EXTRA_BODY) ?: "আল্লা-হু আক্‌বার — আযান চলছে…"

    createNotificationChannel()
    startForeground(NOTIFICATION_ID, buildNotification(title, body))
    playAzanAudio()
    return START_NOT_STICKY
  }

  private fun playAzanAudio() {
    releasePlayer()
    val cached = AzanAlarmScheduler.getCachedAzanFile(this)
    val isOnline = isNetworkAvailable()

    try {
      mediaPlayer = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        )
        setOnPreparedListener { mp -> mp.start() }
        setOnCompletionListener { stopSelf() }
        setOnErrorListener { _, _, _ ->
          playFallbackAlarmTone()
          true
        }

        when {
          cached.exists() && cached.length() > 10_000L -> {
            setDataSource(cached.absolutePath)
            prepareAsync()
          }
          isOnline -> {
            setDataSource(RamadanRepository.AZAN_AUDIO_URL)
            prepareAsync()
          }
          else -> playFallbackAlarmTone()
        }
      }
    } catch (_: Exception) {
      playFallbackAlarmTone()
    }
  }

  private fun playFallbackAlarmTone() {
    releasePlayer()
    try {
      val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
      mediaPlayer = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        )
        setDataSource(this@AzanPlaybackService, alarmUri)
        isLooping = false
        setOnPreparedListener { it.start() }
        setOnCompletionListener { stopSelf() }
        prepareAsync()
      }
    } catch (_: Exception) {
      stopSelf()
    }
  }

  private fun isNetworkAvailable(): Boolean {
    val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val net = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(net) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        CHANNEL_ID,
        "সাহারি ও ইফতার আযান অ্যালার্ম",
        NotificationManager.IMPORTANCE_HIGH,
      ).apply {
        description = "সাহারি এবং ইফতারের সময় সুন্দর আযান ও নোটিফিকেশন"
        setSound(null, null) // Audio handled by AzanPlaybackService MediaPlayer
        enableVibration(true)
      }
      val nm = getSystemService(NotificationManager::class.java)
      nm?.createNotificationChannel(channel)
    }
  }

  private fun buildNotification(title: String, body: String): Notification {
    val openIntent = Intent(this, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val openPi = PendingIntent.getActivity(
      this,
      1,
      openIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val stopIntent = Intent(this, AzanStopReceiver::class.java)
    val stopPi = PendingIntent.getBroadcast(
      this,
      2,
      stopIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentTitle(title)
      .setContentText(body)
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setCategory(NotificationCompat.CATEGORY_ALARM)
      .setContentIntent(openPi)
      .addAction(android.R.drawable.ic_media_pause, "আযান বন্ধ করুন", stopPi)
      .setOngoing(true)
      .build()
  }

  private fun releasePlayer() {
    try {
      mediaPlayer?.let { mp ->
        if (mp.isPlaying) mp.stop()
        mp.reset()
        mp.release()
      }
    } catch (_: Exception) {
    } finally {
      mediaPlayer = null
    }
  }

  override fun onDestroy() {
    releasePlayer()
    super.onDestroy()
  }
}

class AzanAlarmReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val title = intent.getStringExtra(AzanAlarmScheduler.EXTRA_TITLE) ?: "আযানের সময় হয়েছে"
    val body = intent.getStringExtra(AzanAlarmScheduler.EXTRA_BODY) ?: "আল্লা-হু আক্‌বার — আযান চলছে…"
    AzanPlaybackService.startAzan(context, title, body)

    // Reschedule automatically for tomorrow
    CoroutineScope(Dispatchers.IO).launch {
      val prefs = PreferencesRepository(context).userPrefs.first()
      val city = RamadanRepository.getCity(prefs.selectedCityId)
      if (intent.action == AzanAlarmScheduler.ACTION_SEHRI_ALARM && prefs.sehriAlarmEnabled) {
        AzanAlarmScheduler.scheduleSehriAlarm(context, city, prefs.sehriMinutesBefore)
      } else if (intent.action == AzanAlarmScheduler.ACTION_IFTAR_ALARM && prefs.iftarAlarmEnabled) {
        AzanAlarmScheduler.scheduleIftarAlarm(context, city)
      }
    }
  }
}

class AzanStopReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    AzanPlaybackService.stopAzan(context)
  }
}

class BootAlarmReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
      CoroutineScope(Dispatchers.IO).launch {
        val prefs = PreferencesRepository(context).userPrefs.first()
        val city = RamadanRepository.getCity(prefs.selectedCityId)
        if (prefs.sehriAlarmEnabled) {
          AzanAlarmScheduler.scheduleSehriAlarm(context, city, prefs.sehriMinutesBefore)
        }
        if (prefs.iftarAlarmEnabled) {
          AzanAlarmScheduler.scheduleIftarAlarm(context, city)
        }
      }
    }
  }
}
