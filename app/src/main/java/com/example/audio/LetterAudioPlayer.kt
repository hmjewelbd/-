package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

sealed interface LetterAudioState {
  data object Idle : LetterAudioState
  data class Playing(val key: String) : LetterAudioState
  data class Error(val messageBn: String) : LetterAudioState
}

/**
 * Plays authentic offline pronunciation audio for all 29 Noorani Qaida Arabic letters
 * from bundled raw resources, with Arabic TextToSpeech support for harakat and example words.
 */
class LetterAudioPlayer(private val context: Context) {
  private var mediaPlayer: MediaPlayer? = null
  private var tts: TextToSpeech? = null
  private var isTtsReady = false
  private var isArabicTtsSupported = false

  private val _state = MutableStateFlow<LetterAudioState>(LetterAudioState.Idle)
  val state: StateFlow<LetterAudioState> = _state.asStateFlow()

  private val rawLetterResIds: Map<Int, Int> = mapOf(
    1 to R.raw.letter_01,
    2 to R.raw.letter_02,
    3 to R.raw.letter_03,
    4 to R.raw.letter_04,
    5 to R.raw.letter_05,
    6 to R.raw.letter_06,
    7 to R.raw.letter_07,
    8 to R.raw.letter_08,
    9 to R.raw.letter_09,
    10 to R.raw.letter_10,
    11 to R.raw.letter_11,
    12 to R.raw.letter_12,
    13 to R.raw.letter_13,
    14 to R.raw.letter_14,
    15 to R.raw.letter_15,
    16 to R.raw.letter_16,
    17 to R.raw.letter_17,
    18 to R.raw.letter_18,
    19 to R.raw.letter_19,
    20 to R.raw.letter_20,
    21 to R.raw.letter_21,
    22 to R.raw.letter_22,
    23 to R.raw.letter_23,
    24 to R.raw.letter_24,
    25 to R.raw.letter_25,
    26 to R.raw.letter_26,
    27 to R.raw.letter_27,
    28 to R.raw.letter_28,
    29 to R.raw.letter_29,
  )

  init {
    initTts()
  }

  private fun initTts() {
    try {
      tts = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
          isTtsReady = true
          val locales = listOf(Locale.forLanguageTag("ar-SA"), Locale("ar"))
          isArabicTtsSupported = locales.any { locale ->
            val result = tts?.setLanguage(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED
            result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
          }
          tts?.setSpeechRate(0.78f)
          tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
              if (utteranceId != null) {
                _state.value = LetterAudioState.Playing(utteranceId)
              }
            }

            override fun onDone(utteranceId: String?) {
              val cur = _state.value
              if (cur is LetterAudioState.Playing && cur.key == utteranceId) {
                _state.value = LetterAudioState.Idle
              }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
              _state.value = LetterAudioState.Error("আরবি উচ্চারণ চালু করতে সমস্যা হয়েছে।")
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
              _state.value = LetterAudioState.Error("আরবি উচ্চারণ চালু করতে সমস্যা হয়েছে।")
            }
          })
        }
      }
    } catch (_: Exception) {
      isTtsReady = false
      isArabicTtsSupported = false
    }
  }

  fun playLetter(letterId: Int, toggleIfSame: Boolean = false, onCompleted: (() -> Unit)? = null) {
    val key = letterKey(letterId)
    val current = _state.value
    if (toggleIfSame && current is LetterAudioState.Playing && current.key == key) {
      stop()
      return
    }

    stop()

    val resId = rawLetterResIds[letterId]
    if (resId == null) {
      _state.value = LetterAudioState.Error("এই হরফের অডিও পাওয়া যায়নি।")
      return
    }

    try {
      val afd = context.resources.openRawResourceFd(resId)
      mediaPlayer = MediaPlayer().apply {
        setAudioAttributes(
          AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .build()
        )
        setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
        afd.close()
        setOnCompletionListener {
          releaseMediaPlayerOnly()
          if ((_state.value as? LetterAudioState.Playing)?.key == key) {
            _state.value = LetterAudioState.Idle
          }
          onCompleted?.invoke()
        }
        setOnErrorListener { _, _, _ ->
          releaseMediaPlayerOnly()
          _state.value = LetterAudioState.Error("হরফের উচ্চারণ চালু করতে সমস্যা হয়েছে।")
          true
        }
        prepare()
        _state.value = LetterAudioState.Playing(key)
        start()
      }
    } catch (_: Exception) {
      releaseMediaPlayerOnly()
      _state.value = LetterAudioState.Error("হরফের উচ্চারণ চালু করতে সমস্যা হয়েছে।")
    }
  }

  fun toggleArabicSpeech(key: String, arabicText: String, fallbackLetterId: Int? = null) {
    val current = _state.value
    if (current is LetterAudioState.Playing && current.key == key) {
      stop()
      return
    }

    stop()

    if (!isTtsReady || !isArabicTtsSupported) {
      if (fallbackLetterId != null) {
        _state.value = LetterAudioState.Error(
          "হরকত ও শব্দের ভয়েসের জন্য ডিভাইসে আরবি TTS প্রয়োজন; মূল হরফের শুদ্ধ উচ্চারণ শুনুন।"
        )
      } else {
        _state.value = LetterAudioState.Error(
          "উচ্চারণ শুনতে ডিভাইসের সেটিংস থেকে আরবি ভয়েস (TTS) সক্রিয় করুন।"
        )
      }
      return
    }

    try {
      val params = Bundle()
      _state.value = LetterAudioState.Playing(key)
      val res = tts?.speak(arabicText, TextToSpeech.QUEUE_FLUSH, params, key)
      if (res != TextToSpeech.SUCCESS) {
        _state.value = LetterAudioState.Error("আরবি উচ্চারণ চালু করা যায়নি।")
      }
    } catch (_: Exception) {
      _state.value = LetterAudioState.Error("আরবি উচ্চারণ চালু করা যায়নি।")
    }
  }

  fun clearError() {
    if (_state.value is LetterAudioState.Error) {
      _state.value = LetterAudioState.Idle
    }
  }

  fun stop() {
    releaseMediaPlayerOnly()
    try {
      if (isTtsReady) {
        tts?.stop()
      }
    } catch (_: Exception) {
      // Ignore TTS stop error
    }
    _state.value = LetterAudioState.Idle
  }

  fun release() {
    stop()
    try {
      tts?.shutdown()
    } catch (_: Exception) {
      // Ignore TTS shutdown error
    } finally {
      tts = null
      isTtsReady = false
      isArabicTtsSupported = false
    }
  }

  private fun releaseMediaPlayerOnly() {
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
    }
  }

  companion object {
    fun letterKey(letterId: Int): String = "letter_$letterId"
    fun harakatKey(letterId: Int, harakatIndex: Int): String = "harakat_${letterId}_$harakatIndex"
    fun exampleKey(letterId: Int): String = "example_$letterId"
    fun lessonKey(lessonId: String): String = "lesson_$lessonId"
  }
}
