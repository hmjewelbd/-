package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.LetterAudioPlayer
import com.example.audio.LetterAudioState
import com.example.data.ArabicLetter
import com.example.data.HarakatLesson
import com.example.data.QuranRepository
import com.example.ui.components.SahihVsWrongPillCard
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LocalSemanticColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QaidaScreen(
  initialSubTab: Int,
  learnedLetterIds: Set<Int>,
  letterAudioState: LetterAudioState,
  isPlayingAllLetters: Boolean,
  onToggleLetterLearned: (Int) -> Unit,
  onPlayLetter: (Int, Boolean) -> Unit,
  onTogglePlayAllLetters: () -> Unit,
  onPlayHarakat: (Int, Int, String) -> Unit,
  onPlayExampleSpeech: (String, String, Int?) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedSubTab by remember { mutableIntStateOf(initialSubTab) }
  var activeLetter by remember { mutableStateOf<ArabicLetter?>(null) }
  val subTabs = listOf("২৯ হরফ", "হরকত ও চিহ্ন", "সহিহ বনাম ভুল")

  LaunchedEffect(initialSubTab) {
    selectedSubTab = initialSubTab
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 700.dp),
    ) {
      // Sub-tab bar
      PrimaryTabRow(
        selectedTabIndex = selectedSubTab,
        containerColor = MaterialTheme.colorScheme.surface,
      ) {
        subTabs.forEachIndexed { index, title ->
          Tab(
            selected = selectedSubTab == index,
            onClick = { selectedSubTab = index },
            text = {
              Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
              )
            },
            modifier = Modifier.testTag("qaida_tab_$index"),
          )
        }
      }

      when (selectedSubTab) {
        0 -> LettersGridTab(
          learnedIds = learnedLetterIds,
          letterAudioState = letterAudioState,
          isPlayingAllLetters = isPlayingAllLetters,
          onTogglePlayAllLetters = onTogglePlayAllLetters,
          onSelectLetter = { letter ->
            onPlayLetter(letter.id, false)
            activeLetter = letter
          },
        )
        1 -> HarakatTab(
          letterAudioState = letterAudioState,
          onPlayExampleSpeech = onPlayExampleSpeech,
        )
        else -> MistakesComparisonTab()
      }
    }
  }

  activeLetter?.let { letter ->
    LetterDetailSheet(
      letter = letter,
      isLearned = letter.id in learnedLetterIds,
      letterAudioState = letterAudioState,
      onToggleLearned = { onToggleLetterLearned(letter.id) },
      onPlayLetter = { onPlayLetter(letter.id, true) },
      onPlayHarakat = { harakatIndex, arabicText ->
        onPlayHarakat(letter.id, harakatIndex, arabicText)
      },
      onPlayExampleWord = {
        onPlayExampleSpeech(LetterAudioPlayer.exampleKey(letter.id), letter.exampleWordAr, letter.id)
      },
      onDismiss = { activeLetter = null },
    )
  }
}

@Composable
private fun LettersGridTab(
  learnedIds: Set<Int>,
  letterAudioState: LetterAudioState,
  isPlayingAllLetters: Boolean,
  onTogglePlayAllLetters: () -> Unit,
  onSelectLetter: (ArabicLetter) -> Unit,
) {
  val letters = QuranRepository.arabicLetters
  val semantic = LocalSemanticColors.current
  val playingKey = (letterAudioState as? LetterAudioState.Playing)?.key

  LazyVerticalGrid(
    columns = GridCells.Adaptive(minSize = 86.dp),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    // Banner + Progress Header
    item(span = { GridItemSpan(maxLineSpan) }) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        val previewPainter = if (LocalInspectionMode.current) {
          painterResource(R.drawable.img_qaida_banner)
        } else {
          null
        }
        Surface(
          shape = RoundedCornerShape(20.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(16f / 7.5f),
          ) {
            AsyncImage(
              model = R.drawable.img_qaida_banner,
              contentDescription = "নূরানী কায়েদা",
              placeholder = previewPainter,
              error = previewPainter,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.horizontalGradient(
                    listOf(Color(0xE8FAF6EE), Color(0x99FAF6EE), Color(0x11FAF6EE))
                  )
                ),
            )
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
              verticalArrangement = Arrangement.Center,
            ) {
              Text(
                text = "নূরানী কায়েদা ও মাখরাজ",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF0C5C41),
              )
              Text(
                text = "শিশু ও একদম নতুনদের জন্য!\nযেকোনো হরফে ট্যাপ করে আসল উচ্চারণ শিখুন।",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF182420),
                modifier = Modifier.fillMaxWidth(0.75f),
              )
            }
          }
        }

        // Progress card
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = "আপনার হরফ শেখার অগ্রগতি",
                style = MaterialTheme.typography.labelLarge,
              )
              Text(
                text = "${learnedIds.size.toBengaliDigits()} / ${letters.size.toBengaliDigits()}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
              )
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
              progress = { learnedIds.size.toFloat() / letters.size.coerceAtLeast(1) },
              color = semantic.success,
              trackColor = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            )
          }
        }

        // Color Legend Pills + Play All Letters Button
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          LegendDot("মোটা হরফ", MaterialTheme.colorScheme.secondary)
          LegendDot("গলার হরফ", MaterialTheme.colorScheme.tertiary)
          LegendDot("শেখা শেষ", semantic.success)
        }

        FilledTonalButton(
          onClick = onTogglePlayAllLetters,
          colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = if (isPlayingAllLetters) {
              MaterialTheme.colorScheme.errorContainer
            } else {
              MaterialTheme.colorScheme.primaryContainer
            },
            contentColor = if (isPlayingAllLetters) {
              MaterialTheme.colorScheme.onErrorContainer
            } else {
              MaterialTheme.colorScheme.onPrimaryContainer
            },
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag("play_all_letters_button"),
        ) {
          Icon(
            imageVector = if (isPlayingAllLetters) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = if (isPlayingAllLetters) {
              "সব হরফ শোনা বন্ধ করুন"
            } else {
              "সবগুলো হরফের শুদ্ধ উচ্চারণ ধারাবাহিকভাবে শুনুন"
            },
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
          )
        }
      }
    }

    items(letters, key = { it.id }) { letter ->
      val isLearned = letter.id in learnedIds
      val isThisPlaying = playingKey == LetterAudioPlayer.letterKey(letter.id)
      val borderColor = when {
        isThisPlaying -> MaterialTheme.colorScheme.primary
        isLearned -> semantic.success
        letter.isHeavy -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
        letter.isThroat -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.outlineVariant
      }
      val bgColor = when {
        isThisPlaying -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
        isLearned -> semantic.successContainer.copy(alpha = 0.5f)
        letter.isHeavy -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        letter.isThroat -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.surfaceContainerLow
      }

      Surface(
        onClick = { onSelectLetter(letter) },
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(if (isThisPlaying) 2.dp else if (isLearned) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
          .aspectRatio(0.92f)
          .testTag("letter_card_${letter.id}"),
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          Icon(
            imageVector = if (isThisPlaying) Icons.Rounded.GraphicEq else Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = null,
            tint = if (isThisPlaying) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
            },
            modifier = Modifier
              .align(Alignment.TopStart)
              .padding(6.dp)
              .size(15.dp),
          )
          if (isLearned) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = "শেখা শেষ",
              tint = semantic.success,
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(16.dp),
            )
          }
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Text(
              text = letter.symbol,
              fontFamily = ArabicFontFamily,
              fontSize = 34.sp,
              lineHeight = 42.sp,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = letter.nameBn,
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.primary,
              textAlign = TextAlign.Center,
              maxLines = 1,
            )
            Text(
              text = letter.sahihSoundBn,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              maxLines = 1,
            )
          }
        }
      }
    }

    item(span = { GridItemSpan(maxLineSpan) }) {
      Spacer(Modifier.height(12.dp))
    }
  }
}

@Composable
private fun LegendDot(label: String, color: Color) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Box(
      modifier = Modifier
        .size(10.dp)
        .clip(CircleShape)
        .background(color),
    )
    Spacer(Modifier.width(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LetterDetailSheet(
  letter: ArabicLetter,
  isLearned: Boolean,
  letterAudioState: LetterAudioState,
  onToggleLearned: () -> Unit,
  onPlayLetter: () -> Unit,
  onPlayHarakat: (Int, String) -> Unit,
  onPlayExampleWord: () -> Unit,
  onDismiss: () -> Unit,
) {
  var selectedHarakat by remember { mutableIntStateOf(0) } // 0 = zabar, 1 = zer, 2 = pesh
  val semantic = LocalSemanticColors.current
  val playingKey = (letterAudioState as? LetterAudioState.Playing)?.key
  val isLetterPlaying = playingKey == LetterAudioPlayer.letterKey(letter.id)
  val isHarakatPlaying = playingKey == LetterAudioPlayer.harakatKey(letter.id, selectedHarakat)
  val isExamplePlaying = playingKey == LetterAudioPlayer.exampleKey(letter.id)

  val displayArabicWithHarakat = when (selectedHarakat) {
    0 -> "${letter.symbol}َ"
    1 -> "${letter.symbol}ِ"
    else -> "${letter.symbol}ُ"
  }
  val displaySound = when (selectedHarakat) {
    0 -> letter.zabarSound
    1 -> letter.zerSound
    else -> letter.peshSound
  }

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
        .padding(bottom = 28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Big Letter Display with interactive Harakat & Sound
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
        ) {
          Text(
            text = displayArabicWithHarakat,
            fontFamily = ArabicFontFamily,
            fontSize = 68.sp,
            lineHeight = 82.sp,
            color = MaterialTheme.colorScheme.primary,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Text(
              text = "${letter.nameBn}  →  “$displaySound”",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.width(4.dp))
            IconButton(
              onClick = { onPlayHarakat(selectedHarakat, displayArabicWithHarakat) },
              colors = IconButtonDefaults.iconButtonColors(
                contentColor = if (isHarakatPlaying) {
                  MaterialTheme.colorScheme.error
                } else {
                  MaterialTheme.colorScheme.primary
                },
              ),
              modifier = Modifier.testTag("play_harakat_sound_button"),
            ) {
              Icon(
                imageVector = if (isHarakatPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "হরকতসহ উচ্চারণ শুনুন",
              )
            }
          }
          Spacer(Modifier.height(6.dp))
          Button(
            onClick = onPlayLetter,
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isLetterPlaying) {
                MaterialTheme.colorScheme.error
              } else {
                MaterialTheme.colorScheme.primary
              },
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("play_letter_sound_button"),
          ) {
            Icon(
              imageVector = if (isLetterPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = if (isLetterPlaying) {
                "উচ্চারণ বন্ধ করুন"
              } else {
                "হরফের শুদ্ধ উচ্চারণ শুনুন"
              },
              maxLines = 1,
            )
          }
          Spacer(Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
              selected = selectedHarakat == 0,
              onClick = { selectedHarakat = 0 },
              label = { Text("জবর (ـَ)") },
            )
            FilterChip(
              selected = selectedHarakat == 1,
              onClick = { selectedHarakat = 1 },
              label = { Text("যের (ـِ)") },
            )
            FilterChip(
              selected = selectedHarakat == 2,
              onClick = { selectedHarakat = 2 },
              label = { Text("পেশ (ـُ)") },
            )
          }
        }
      }

      // Tags
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (letter.isHeavy) TagPill("মোটা হরফ", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
        if (letter.isThroat) TagPill("গলার হরফ", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
        if (letter.isQalqalah) TagPill("কলকালা হরফ", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
        if (letter.isTipOfTongue) TagPill("জিহ্বার আগা ও দাঁত", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
      }

      // Makhraj Explanation
      Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.Top,
        ) {
          Icon(
            imageVector = Icons.Rounded.RecordVoiceOver,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
          )
          Spacer(Modifier.width(10.dp))
          Column {
            Text(
              text = "মাখরাজ: ${letter.makhrajTitleBn}",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = letter.makhrajDetailBn,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }

      if (letter.mistakeWarningBn.isNotBlank()) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Rounded.WarningAmber,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.error,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = letter.mistakeWarningBn,
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
          }
        }
      }

      // Example Word from Quran
      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Text("কোরআনের উদাহরণ", style = MaterialTheme.typography.labelSmall)
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
          ) {
            Text(
              text = letter.exampleWordAr,
              fontFamily = ArabicFontFamily,
              fontSize = 28.sp,
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(4.dp))
            IconButton(
              onClick = onPlayExampleWord,
              colors = IconButtonDefaults.iconButtonColors(
                contentColor = if (isExamplePlaying) {
                  MaterialTheme.colorScheme.error
                } else {
                  MaterialTheme.colorScheme.primary
                },
              ),
              modifier = Modifier.testTag("play_example_word_button"),
            ) {
              Icon(
                imageVector = if (isExamplePlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "কোরআনের উদাহরণ শুনুন",
              )
            }
          }
          Text(
            text = "উচ্চারণ: ${letter.exampleWordBn} • অর্থ: ${letter.exampleMeaningBn}",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
          )
        }
      }

      Button(
        onClick = onToggleLearned,
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isLearned) semantic.success else MaterialTheme.colorScheme.primary,
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp)
          .testTag("toggle_letter_learned_button"),
      ) {
        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(if (isLearned) "শেখা শেষ হয়েছে ✓" else "আমি এই হরফটি শিখে ফেলেছি")
      }
    }
  }
}

@Composable
private fun TagPill(text: String, bg: Color, fg: Color) {
  Surface(color = bg, shape = RoundedCornerShape(10.dp)) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = fg,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
private fun HarakatTab(
  letterAudioState: LetterAudioState,
  onPlayExampleSpeech: (String, String, Int?) -> Unit,
) {
  val playingKey = (letterAudioState as? LetterAudioState.Playing)?.key
  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Text(
        text = "হরকত, জযম, তাশদীদ ও মাদ্দ",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = "হরফের সাথে এই চিহ্নগুলো বসলে কীভাবে সঠিক উচ্চারণ করবেন:",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    items(QuranRepository.harakatLessons, key = { it.id }) { lesson ->
      val lessonKey = LetterAudioPlayer.lessonKey(lesson.id)
      HarakatCard(
        lesson = lesson,
        isPlaying = playingKey == lessonKey,
        onPlayExample = { onPlayExampleSpeech(lessonKey, lesson.exampleAr, null) },
      )
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}

@Composable
private fun HarakatCard(
  lesson: HarakatLesson,
  isPlaying: Boolean,
  onPlayExample: () -> Unit,
) {
  val semantic = LocalSemanticColors.current
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        ) {
          Text(
            text = lesson.symbol,
            fontFamily = ArabicFontFamily,
            fontSize = 26.sp,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = lesson.titleBn,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = lesson.shortRuleBn,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }

      Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            IconButton(
              onClick = onPlayExample,
              colors = IconButtonDefaults.iconButtonColors(
                contentColor = if (isPlaying) {
                  MaterialTheme.colorScheme.error
                } else {
                  MaterialTheme.colorScheme.primary
                },
              ),
              modifier = Modifier.testTag("play_harakat_lesson_${lesson.id}"),
            ) {
              Icon(
                imageVector = if (isPlaying) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "উদাহরণের উচ্চারণ শুনুন",
              )
            }
            Text(
              text = lesson.exampleAr,
              fontFamily = ArabicFontFamily,
              fontSize = 26.sp,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.End,
              modifier = Modifier.weight(1f),
            )
          }
          Text(
            text = "✅ সহিহ উচ্চারণ: ${lesson.exampleSahihBn}",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = semantic.success,
          )
          Text(
            text = "অর্থ: ${lesson.exampleMeaningBn}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Text(
            text = "❌ ভুল: ${lesson.wrongReadBn}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
          )
        }
      }

      Text(
        text = lesson.explanationBn,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun MistakesComparisonTab() {
  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Text(
        text = "সহিহ বনাম প্রচলিত ভুল",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = "বাংলাভাষীরা সবচেয়ে বেশি যে ১৪টি ভুল করেন—সহজ সংশোধনসহ:",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    items(QuranRepository.commonMistakes, key = { it.id }) { mistake ->
      SahihVsWrongPillCard(
        arabicText = mistake.arabicText,
        wrongBn = mistake.wrongBn,
        sahihBn = mistake.sahihBn,
        reasonBn = mistake.reasonBn,
        categoryBn = mistake.categoryBn,
        meaningBn = mistake.meaningBn,
      )
    }
    item { Spacer(Modifier.height(12.dp)) }
  }
}
