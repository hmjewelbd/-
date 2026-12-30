package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioPlaybackState
import com.example.audio.LetterAudioPlayer
import com.example.audio.LetterAudioState
import com.example.audio.QuranAudioPlayer
import com.example.data.BookmarkEntity
import com.example.data.CompletedSurahEntity
import com.example.data.LearnedLetterEntity
import com.example.data.PreferencesRepository
import com.example.data.QuizCategory
import com.example.data.QuizScoreEntity
import com.example.data.QuranDatabase
import com.example.data.QuranRepository
import com.example.data.Surah
import com.example.data.SurahCategory
import com.example.data.UserPrefs
import com.example.ramadan.AzanAlarmScheduler
import com.example.ramadan.RamadanRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val labelBn: String) {
  HOME("হোম"),
  QURAN("কোরআন"),
  NAMAZ("নামাজ"),
  RAMADAN("রমজান"),
  LEARN("শিখুন"),
}

class MainViewModel(private val app: Application) : AndroidViewModel(app) {
  private val dao = QuranDatabase.getInstance(app).progressDao()
  private val prefsRepo = PreferencesRepository(app)
  val audioPlayer = QuranAudioPlayer(app)
  val letterAudioPlayer = LetterAudioPlayer(app)
  private var sequenceJob: Job? = null

  private val _currentTab = MutableStateFlow(AppTab.HOME)
  val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

  private val _activeSurahNumber = MutableStateFlow<Int?>(null)
  val activeSurahNumber: StateFlow<Int?> = _activeSurahNumber.asStateFlow()

  private val _learnInitialSection = MutableStateFlow(0)
  val learnInitialSection: StateFlow<Int> = _learnInitialSection.asStateFlow()

  private val _qaidaInitialSubTab = MutableStateFlow(0)
  val qaidaInitialSubTab: StateFlow<Int> = _qaidaInitialSubTab.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _selectedCategory = MutableStateFlow(SurahCategory.ALL)
  val selectedCategory: StateFlow<SurahCategory> = _selectedCategory.asStateFlow()

  private val _isPlayingAllLetters = MutableStateFlow(false)
  val isPlayingAllLetters: StateFlow<Boolean> = _isPlayingAllLetters.asStateFlow()

  val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state
  val letterAudioState: StateFlow<LetterAudioState> = letterAudioPlayer.state

  val userPrefs: StateFlow<UserPrefs> = prefsRepo.userPrefs.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = UserPrefs(),
  )

  val bookmarkKeys: StateFlow<Set<String>> = dao.observeBookmarkKeys()
    .combine(MutableStateFlow(Unit)) { list, _ -> list.toSet() }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

  val learnedLetterIds: StateFlow<Set<Int>> = dao.observeLearnedLetterIds()
    .combine(MutableStateFlow(Unit)) { list, _ -> list.toSet() }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

  val completedSurahs: StateFlow<Set<Int>> = dao.observeCompletedSurahs()
    .combine(MutableStateFlow(Unit)) { list, _ -> list.toSet() }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

  val quizScores: StateFlow<Map<String, QuizScoreEntity>> = dao.observeQuizScores()
    .combine(MutableStateFlow(Unit)) { list, _ -> list.associateBy { it.categoryName } }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

  val filteredSurahs: StateFlow<List<Surah>> = combine(
    _searchQuery,
    _selectedCategory,
    bookmarkKeys,
  ) { query, category, bookmarks ->
    val q = query.trim().lowercase()
    QuranRepository.allSurahs.filter { surah ->
      val matchesCat = when (category) {
        SurahCategory.ALL -> true
        SurahCategory.AMPARA -> surah.number >= 78
        SurahCategory.NAMAZ -> surah.isNamazEssential
        SurahCategory.PROTECTION -> surah.isProtection
        SurahCategory.BOOKMARKED -> surah.ayahs.any { "${it.surahNumber}:${it.ayahNumber}" in bookmarks }
      }
      val matchesQuery = q.isEmpty() ||
        surah.nameBn.lowercase().contains(q) ||
        surah.sahihNameBn.lowercase().contains(q) ||
        surah.meaningBn.lowercase().contains(q) ||
        surah.nameArabic.contains(q) ||
        surah.number.toString() == q
      matchesCat && matchesQuery
    }
  }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), QuranRepository.allSurahs)

  fun navigateTo(tab: AppTab, learnSection: Int? = null, qaidaSubTab: Int? = null) {
    if (tab != AppTab.LEARN) {
      stopLetterAudio()
    }
    _activeSurahNumber.value = null
    if (learnSection != null) _learnInitialSection.value = learnSection
    if (qaidaSubTab != null) _qaidaInitialSubTab.value = qaidaSubTab
    _currentTab.value = tab
  }

  fun openSurah(surahNumber: Int) {
    _activeSurahNumber.value = surahNumber
    viewModelScope.launch { prefsRepo.saveLastRead(surahNumber, 1) }
  }

  fun closeSurah() {
    audioPlayer.stop()
    _activeSurahNumber.value = null
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun selectSurahCategory(category: SurahCategory) {
    _selectedCategory.value = category
  }

  fun toggleBookmark(surahNumber: Int, ayahNumber: Int) {
    val key = "$surahNumber:$ayahNumber"
    viewModelScope.launch {
      if (key in bookmarkKeys.value) {
        dao.deleteBookmark(key)
      } else {
        dao.insertBookmark(BookmarkEntity(ayahKey = key, surahNumber = surahNumber, ayahNumber = ayahNumber))
        prefsRepo.saveLastRead(surahNumber, ayahNumber)
      }
    }
  }

  fun toggleLetterLearned(letterId: Int) {
    viewModelScope.launch {
      if (letterId in learnedLetterIds.value) {
        dao.deleteLearnedLetter(letterId)
      } else {
        dao.insertLearnedLetter(LearnedLetterEntity(letterId = letterId))
      }
    }
  }

  fun toggleSurahCompleted(surahNumber: Int) {
    viewModelScope.launch {
      if (surahNumber in completedSurahs.value) {
        dao.deleteCompletedSurah(surahNumber)
      } else {
        dao.insertCompletedSurah(CompletedSurahEntity(surahNumber = surahNumber))
      }
    }
  }

  fun saveQuizScore(category: QuizCategory, score: Int, total: Int) {
    viewModelScope.launch {
      val prev = quizScores.value[category.name]?.bestScore ?: 0
      if (score >= prev) {
        dao.upsertQuizScore(
          QuizScoreEntity(
            categoryName = category.name,
            bestScore = score,
            totalQuestions = total,
          )
        )
      }
    }
  }

  fun setArabicFontScale(scale: Float) {
    viewModelScope.launch { prefsRepo.setArabicFontScale(scale) }
  }

  fun setShowMistakeTips(show: Boolean) {
    viewModelScope.launch { prefsRepo.setShowMistakeTips(show) }
  }

  fun setShowWordByWord(show: Boolean) {
    viewModelScope.launch { prefsRepo.setShowWordByWord(show) }
  }

  fun toggleDarkMode(currentlyDark: Boolean) {
    viewModelScope.launch { prefsRepo.setThemeMode(useSystem = false, darkMode = !currentlyDark) }
  }

  fun selectCity(cityId: String) {
    val city = RamadanRepository.getCity(cityId)
    viewModelScope.launch {
      prefsRepo.setSelectedCity(cityId)
      val cur = userPrefs.value
      if (cur.sehriAlarmEnabled) {
        AzanAlarmScheduler.scheduleSehriAlarm(app, city, cur.sehriMinutesBefore)
      }
      if (cur.iftarAlarmEnabled) {
        AzanAlarmScheduler.scheduleIftarAlarm(app, city)
      }
    }
  }

  fun toggleSehriAlarm(enabled: Boolean) {
    val cur = userPrefs.value
    val city = RamadanRepository.getCity(cur.selectedCityId)
    viewModelScope.launch {
      prefsRepo.setSehriAlarm(enabled)
      if (enabled) {
        AzanAlarmScheduler.scheduleSehriAlarm(app, city, cur.sehriMinutesBefore)
      } else {
        AzanAlarmScheduler.cancelSehriAlarm(app)
      }
    }
  }

  fun toggleIftarAlarm(enabled: Boolean) {
    val cur = userPrefs.value
    val city = RamadanRepository.getCity(cur.selectedCityId)
    viewModelScope.launch {
      prefsRepo.setIftarAlarm(enabled)
      if (enabled) {
        AzanAlarmScheduler.scheduleIftarAlarm(app, city)
      } else {
        AzanAlarmScheduler.cancelIftarAlarm(app)
      }
    }
  }

  fun setSehriMinutesBefore(minutes: Int) {
    val cur = userPrefs.value
    val city = RamadanRepository.getCity(cur.selectedCityId)
    viewModelScope.launch {
      prefsRepo.setSehriMinutesBefore(minutes)
      if (cur.sehriAlarmEnabled) {
        AzanAlarmScheduler.scheduleSehriAlarm(app, city, minutes)
      }
    }
  }

  fun togglePlayAyah(surahNumber: Int, ayahNumber: Int, globalAyahNumber: Int) {
    stopLetterAudio()
    val key = "$surahNumber:$ayahNumber"
    audioPlayer.togglePlay(key, globalAyahNumber)
    viewModelScope.launch { prefsRepo.saveLastRead(surahNumber, ayahNumber) }
  }

  fun playLetterPronunciation(letterId: Int, toggleIfSame: Boolean = false) {
    audioPlayer.stop()
    cancelLetterSequence()
    letterAudioPlayer.playLetter(letterId = letterId, toggleIfSame = toggleIfSame)
  }

  fun togglePlayAllLetters() {
    if (_isPlayingAllLetters.value) {
      stopLetterAudio()
      return
    }
    audioPlayer.stop()
    cancelLetterSequence()
    _isPlayingAllLetters.value = true
    sequenceJob = viewModelScope.launch {
      try {
        for (letter in QuranRepository.arabicLetters) {
          if (!_isPlayingAllLetters.value) break
          letterAudioPlayer.playLetter(letter.id, toggleIfSame = false)
          letterAudioPlayer.state.first { it !is LetterAudioState.Playing }
          if (!_isPlayingAllLetters.value) break
          delay(380L)
        }
      } finally {
        _isPlayingAllLetters.value = false
      }
    }
  }

  fun playHarakatPronunciation(letterId: Int, harakatIndex: Int, arabicWithHarakat: String) {
    audioPlayer.stop()
    cancelLetterSequence()
    letterAudioPlayer.toggleArabicSpeech(
      key = LetterAudioPlayer.harakatKey(letterId, harakatIndex),
      arabicText = arabicWithHarakat,
      fallbackLetterId = letterId,
    )
  }

  fun playArabicExampleSpeech(key: String, arabicText: String, fallbackLetterId: Int? = null) {
    audioPlayer.stop()
    cancelLetterSequence()
    letterAudioPlayer.toggleArabicSpeech(
      key = key,
      arabicText = arabicText,
      fallbackLetterId = fallbackLetterId,
    )
  }

  fun stopLetterAudio() {
    cancelLetterSequence()
    letterAudioPlayer.stop()
  }

  private fun cancelLetterSequence() {
    _isPlayingAllLetters.value = false
    sequenceJob?.cancel()
    sequenceJob = null
  }

  fun clearAudioError() {
    audioPlayer.clearError()
  }

  fun clearLetterAudioError() {
    letterAudioPlayer.clearError()
  }

  override fun onCleared() {
    super.onCleared()
    audioPlayer.stop()
    cancelLetterSequence()
    letterAudioPlayer.release()
  }
}
