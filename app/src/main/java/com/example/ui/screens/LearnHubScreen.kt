package com.example.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.audio.LetterAudioState
import com.example.data.QuizCategory
import com.example.data.QuizScoreEntity

/**
 * Combined Learning Hub housing Noorani Qaida, Tajweed Rules, and Interactive Quiz
 * so the bottom navigation stays clean at 5 top-level tabs while every feature stays one tap away.
 */
@Composable
fun LearnHubScreen(
  initialSection: Int,
  qaidaSubTab: Int,
  learnedLetterIds: Set<Int>,
  quizScores: Map<String, QuizScoreEntity>,
  letterAudioState: LetterAudioState,
  isPlayingAllLetters: Boolean,
  onToggleLetterLearned: (Int) -> Unit,
  onSaveQuizScore: (QuizCategory, Int, Int) -> Unit,
  onPlayLetter: (Int, Boolean) -> Unit,
  onTogglePlayAllLetters: () -> Unit,
  onPlayHarakat: (Int, Int, String) -> Unit,
  onPlayExampleSpeech: (String, String, Int?) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedSection by remember { mutableIntStateOf(initialSection) }
  val sections = listOf("নূরানী কায়েদা", "তাজবীদ", "কুইজ")

  LaunchedEffect(initialSection) {
    selectedSection = initialSection
  }

  Column(modifier = modifier.fillMaxSize()) {
    PrimaryTabRow(
      selectedTabIndex = selectedSection,
      containerColor = MaterialTheme.colorScheme.surface,
    ) {
      sections.forEachIndexed { idx, title ->
        Tab(
          selected = selectedSection == idx,
          onClick = { selectedSection = idx },
          text = { Text(text = title, style = MaterialTheme.typography.labelLarge, maxLines = 1) },
          modifier = Modifier.testTag("learn_section_tab_$idx"),
        )
      }
    }

    when (selectedSection) {
      0 -> QaidaScreen(
        initialSubTab = qaidaSubTab,
        learnedLetterIds = learnedLetterIds,
        letterAudioState = letterAudioState,
        isPlayingAllLetters = isPlayingAllLetters,
        onToggleLetterLearned = onToggleLetterLearned,
        onPlayLetter = onPlayLetter,
        onTogglePlayAllLetters = onTogglePlayAllLetters,
        onPlayHarakat = onPlayHarakat,
        onPlayExampleSpeech = onPlayExampleSpeech,
        modifier = Modifier.weight(1f),
      )
      1 -> TajweedScreen(modifier = Modifier.weight(1f))
      else -> QuizScreen(
        quizScores = quizScores,
        onSaveScore = onSaveQuizScore,
        modifier = Modifier.weight(1f),
      )
    }
  }
}
