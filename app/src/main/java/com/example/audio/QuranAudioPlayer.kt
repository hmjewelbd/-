package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface AudioPlaybackState {
  data object Idle : AudioPlaybackState
  data class Loading(val ayahKey: String) : AudioPlaybackState
  data class Playing(val ayahKey: String) : AudioPlaybackState
  data class Error(val ayahKey: String, val messageBn: String) : AudioPlaybackState
}

/**
 * Streams authentic Qari recitation (Mishary Rashid Alafasy) from Islamic Network CDN
 * so beginners hear exact sahih Makhraj & Tajweed for each ayah.
 */
class QuranAudioPlayer(private val context: Context) {
  private var mediaPlayer: MediaPlayer? = null

  private val _state = MutableStateFlow<AudioPlaybackState>(AudioPlaybackState.Idle)
  val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

  private fun isNetworkAvailable(): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
      ?: return false
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
  }

  fun togglePlay(ayahKey: String, globalAyahNumber: Int, onCompleted: (() -> Unit)? = null) {
    val current = _state.value
    if (current is AudioPlaybackState.Playing && current.ayahKey == ayahKey) {
      stop()
      return
    }
    if (current is AudioPlaybackState.Loading && current.ayahKey == ayahKey) {
      stop()
      return
    }

    stop()

    if (!isNetworkAvailable()) {
      _state.value = AudioPlaybackState.Error(
        ayahKey = ayahKey,
        messageBn = "অডিও তেলাওয়াত শুনতে ইন্টারনেট সংযোগ চালু করুন।",
      )
      return
    }

    val url = "https://cdn.islamic.network/quran/audio/128/ar.alafasy/$globalAyahNumber.mp3"
    _state.value = AudioPlaybackState.Loading(ayahKey)

    try {
      mediaPlayer = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .build()
        )
        setDataSource(url)
        setOnPreparedListener { mp ->
          _state.value = AudioPlaybackState.Playing(ayahKey)
          mp.start()
        }
        setOnCompletionListener {
          _state.value = AudioPlaybackState.Idle
          onCompleted?.invoke()
        }
        setOnErrorListener { _, _, _ ->
          _state.value = AudioPlaybackState.Error(
            ayahKey = ayahKey,
            messageBn = "অডিও লোড করা যায়নি। পুনরায় চেষ্টা করুন।",
          )
          true
        }
        prepareAsync()
      }
    } catch (_: Exception) {
      _state.value = AudioPlaybackState.Error(
        ayahKey = ayahKey,
        messageBn = "অডিও চালু করতে সমস্যা হয়েছে।",
      )
    }
  }

  fun clearError() {
    if (_state.value is AudioPlaybackState.Error) {
      _state.value = AudioPlaybackState.Idle
    }
  }

  fun stop() {
    try {
      mediaPlayer?.let { mp ->
        if (mp.isPlaying) mp.stop()
        mp.reset()
        mp.release()
      }
    } catch (_: Exception) {
      // Safely ignore release errors
    } finally {
      mediaPlayer = null
      _state.value = AudioPlaybackState.Idle
    }
  }
}
