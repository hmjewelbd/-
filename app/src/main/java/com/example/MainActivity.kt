package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.AudioPlaybackState
import com.example.audio.LetterAudioState
import com.example.data.QuranRepository
import com.example.ui.AppTab
import com.example.ui.MainViewModel
import com.example.ui.components.PlayingBannerChip
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnHubScreen
import com.example.ui.screens.NamazScreen
import com.example.ui.screens.RamadanScreen
import com.example.ui.screens.SurahListScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.theme.QuranShikhiTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val vm: MainViewModel = viewModel()
      val userPrefs by vm.userPrefs.collectAsStateWithLifecycle()
      val systemDark = isSystemInDarkTheme()
      val useDark = if (userPrefs.useSystemTheme) systemDark else userPrefs.isDarkMode

      QuranShikhiTheme(darkTheme = useDark) {
        QuranShikhiApp(
          vm = vm,
          isDarkTheme = useDark,
        )
      }
    }
  }
}

private data class NavDestinationItem(
  val tab: AppTab,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val navItems = listOf(
  NavDestinationItem(AppTab.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
  NavDestinationItem(AppTab.QURAN, Icons.AutoMirrored.Rounded.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
  NavDestinationItem(AppTab.NAMAZ, Icons.Rounded.Mosque, Icons.Outlined.Mosque),
  NavDestinationItem(AppTab.RAMADAN, Icons.Rounded.NightsStay, Icons.Outlined.NightsStay),
  NavDestinationItem(AppTab.LEARN, Icons.Rounded.School, Icons.Outlined.School),
)

@Composable
fun QuranShikhiApp(
  vm: MainViewModel,
  isDarkTheme: Boolean,
) {
  val currentTab by vm.currentTab.collectAsStateWithLifecycle()
  val activeSurahNumber by vm.activeSurahNumber.collectAsStateWithLifecycle()
  val learnInitialSection by vm.learnInitialSection.collectAsStateWithLifecycle()
  val qaidaInitialSubTab by vm.qaidaInitialSubTab.collectAsStateWithLifecycle()
  val filteredSurahs by vm.filteredSurahs.collectAsStateWithLifecycle()
  val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
  val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
  val userPrefs by vm.userPrefs.collectAsStateWithLifecycle()
  val bookmarks by vm.bookmarkKeys.collectAsStateWithLifecycle()
  val learnedLetters by vm.learnedLetterIds.collectAsStateWithLifecycle()
  val completedSurahs by vm.completedSurahs.collectAsStateWithLifecycle()
  val quizScores by vm.quizScores.collectAsStateWithLifecycle()
  val audioState by vm.audioState.collectAsStateWithLifecycle()
  val letterAudioState by vm.letterAudioState.collectAsStateWithLifecycle()
  val isPlayingAllLetters by vm.isPlayingAllLetters.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(audioState) {
    val err = audioState as? AudioPlaybackState.Error
    if (err != null) {
      snackbarHostState.showSnackbar(err.messageBn)
      vm.clearAudioError()
    }
  }

  LaunchedEffect(letterAudioState) {
    val err = letterAudioState as? LetterAudioState.Error
    if (err != null) {
      snackbarHostState.showSnackbar(err.messageBn)
      vm.clearLetterAudioError()
    }
  }

  val isPlayingBannerVisible = audioState is AudioPlaybackState.Playing

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(snackbarHostState) },
      bottomBar = {
        if (!useRail && activeSurahNumber == null) {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
          ) {
            navItems.forEach { item ->
              val selected = currentTab == item.tab
              NavigationBarItem(
                selected = selected,
                onClick = { vm.navigateTo(item.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.tab.labelBn,
                  )
                },
                label = {
                  Text(
                    text = item.tab.labelBn,
                    maxLines = 1,
                  )
                },
                colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = MaterialTheme.colorScheme.primary,
                  selectedTextColor = MaterialTheme.colorScheme.primary,
                  indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
                modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}"),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        if (useRail && activeSurahNumber == null) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
          ) {
            navItems.forEach { item ->
              val selected = currentTab == item.tab
              NavigationRailItem(
                selected = selected,
                onClick = { vm.navigateTo(item.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                    contentDescription = item.tab.labelBn,
                  )
                },
                label = { Text(item.tab.labelBn) },
                modifier = Modifier.testTag("rail_${item.tab.name.lowercase()}"),
              )
            }
          }
        }

        Column(modifier = Modifier.weight(1f).fillMaxSize()) {
          AnimatedVisibility(visible = isPlayingBannerVisible) {
            val playing = audioState as? AudioPlaybackState.Playing
            val text = if (playing != null) {
              val parts = playing.ayahKey.split(":")
              val sName = parts.getOrNull(0)?.toIntOrNull()?.let { QuranRepository.getSurah(it).nameBn } ?: "তেলাওয়াত"
              "ক্বারী মিশারী আলাফাসী • $sName"
            } else {
              "তেলাওয়াত চলছে…"
            }
            PlayingBannerChip(
              textBn = text,
              onStop = { vm.audioPlayer.stop() },
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
          }

          Box(modifier = Modifier.weight(1f).fillMaxSize()) {
            val surahId = activeSurahNumber
            if (surahId != null) {
              val surah = QuranRepository.getSurah(surahId)
              SurahReaderScreen(
                surah = surah,
                userPrefs = userPrefs,
                bookmarks = bookmarks,
                isSurahCompleted = surah.number in completedSurahs,
                audioState = audioState,
                onBack = { vm.closeSurah() },
                onToggleBookmark = vm::toggleBookmark,
                onToggleCompleted = { vm.toggleSurahCompleted(surah.number) },
                onPlayAyah = vm::togglePlayAyah,
                onFontScaleChange = vm::setArabicFontScale,
                onToggleMistakeTips = vm::setShowMistakeTips,
                onToggleWordByWord = vm::setShowWordByWord,
              )
            } else {
              when (currentTab) {
                AppTab.HOME -> HomeScreen(
                  userPrefs = userPrefs,
                  learnedLettersCount = learnedLetters.size,
                  bookmarksCount = bookmarks.size,
                  completedSurahsCount = completedSurahs.size,
                  isDarkTheme = isDarkTheme,
                  audioState = audioState,
                  onToggleTheme = { vm.toggleDarkMode(isDarkTheme) },
                  onOpenSurah = vm::openSurah,
                  onNavigateTab = vm::navigateTo,
                  onPlayAyah = vm::togglePlayAyah,
                )
                AppTab.QURAN -> SurahListScreen(
                  surahs = filteredSurahs,
                  searchQuery = searchQuery,
                  selectedCategory = selectedCategory,
                  completedSurahs = completedSurahs,
                  onSearchChange = vm::updateSearchQuery,
                  onSelectCategory = vm::selectSurahCategory,
                  onOpenSurah = vm::openSurah,
                )
                AppTab.NAMAZ -> NamazScreen()
                AppTab.RAMADAN -> RamadanScreen(
                  userPrefs = userPrefs,
                  onSelectCity = vm::selectCity,
                  onToggleSehriAlarm = vm::toggleSehriAlarm,
                  onToggleIftarAlarm = vm::toggleIftarAlarm,
                  onChangeSehriMinutes = vm::setSehriMinutesBefore,
                )
                AppTab.LEARN -> LearnHubScreen(
                  initialSection = learnInitialSection,
                  qaidaSubTab = qaidaInitialSubTab,
                  learnedLetterIds = learnedLetters,
                  quizScores = quizScores,
                  letterAudioState = letterAudioState,
                  isPlayingAllLetters = isPlayingAllLetters,
                  onToggleLetterLearned = vm::toggleLetterLearned,
                  onSaveQuizScore = vm::saveQuizScore,
                  onPlayLetter = vm::playLetterPronunciation,
                  onTogglePlayAllLetters = vm::togglePlayAllLetters,
                  onPlayHarakat = vm::playHarakatPronunciation,
                  onPlayExampleSpeech = vm::playArabicExampleSpeech,
                )
              }
            }
          }
        }
      }
    }
  }
}
