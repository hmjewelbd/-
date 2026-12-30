package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.data.Ayah
import com.example.data.Surah
import com.example.data.UserPrefs
import com.example.data.WordBreakdown
import com.example.ui.components.AudioPlayIconButton
import com.example.ui.components.BismillahHeader
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LocalSemanticColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
  surah: Surah,
  userPrefs: UserPrefs,
  bookmarks: Set<String>,
  isSurahCompleted: Boolean,
  audioState: AudioPlaybackState,
  onBack: () -> Unit,
  onToggleBookmark: (Int, Int) -> Unit,
  onToggleCompleted: () -> Unit,
  onPlayAyah: (Int, Int, Int) -> Unit,
  onFontScaleChange: (Float) -> Unit,
  onToggleMistakeTips: (Boolean) -> Unit,
  onToggleWordByWord: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onBack)

  var showFontSheet by remember { mutableStateOf(false) }
  var selectedWord by remember { mutableStateOf<WordBreakdown?>(null) }
  val semantic = LocalSemanticColors.current

  Column(modifier = modifier.fillMaxSize()) {
    // Reader Top App Bar
    Surface(
      color = MaterialTheme.colorScheme.surface,
      shadowElevation = 2.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier.testTag("reader_back_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = "ফিরে যান",
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = surah.nameBn,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "${surah.sahihNameBn} • ${surah.meaningBn}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
        IconButton(
          onClick = { showFontSheet = true },
          modifier = Modifier.testTag("font_size_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.FormatSize,
            contentDescription = "অক্ষরের আকার",
            tint = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }

    // Reader Toggle Controls
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      FilterChip(
        selected = userPrefs.showWordByWord,
        onClick = { onToggleWordByWord(!userPrefs.showWordByWord) },
        label = { Text("শব্দে শব্দে") },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.MenuBook,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        },
        modifier = Modifier.testTag("toggle_word_by_word"),
      )
      FilterChip(
        selected = userPrefs.showMistakeTips,
        onClick = { onToggleMistakeTips(!userPrefs.showMistakeTips) },
        label = { Text("উচ্চারণ টিপস") },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Lightbulb,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        },
        modifier = Modifier.testTag("toggle_mistake_tips"),
      )
    }

    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        if (surah.introTipBn.isNotBlank()) {
          item {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Icon(
                  imageVector = Icons.Rounded.RecordVoiceOver,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSecondaryContainer,
                  modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                  text = surah.introTipBn,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }
          }
        }

        if (surah.showBismillah) {
          item { BismillahHeader() }
        }

        items(surah.ayahs, key = { "${it.surahNumber}:${it.ayahNumber}" }) { ayah ->
          val key = "${ayah.surahNumber}:${ayah.ayahNumber}"
          AyahCard(
            ayah = ayah,
            arabicFontScale = userPrefs.arabicFontScale,
            showMistakeTips = userPrefs.showMistakeTips,
            showWordByWord = userPrefs.showWordByWord,
            isBookmarked = key in bookmarks,
            audioState = audioState,
            onToggleBookmark = { onToggleBookmark(ayah.surahNumber, ayah.ayahNumber) },
            onPlay = { onPlayAyah(ayah.surahNumber, ayah.ayahNumber, ayah.globalAyahNumber) },
            onWordClick = { selectedWord = it },
          )
        }

        item {
          Spacer(Modifier.height(4.dp))
          Button(
            onClick = onToggleCompleted,
            colors = ButtonDefaults.buttonColors(
              containerColor = if (isSurahCompleted) semantic.success else MaterialTheme.colorScheme.primary,
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("mark_surah_complete_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = if (isSurahCompleted) "সূরা পড়া সম্পন্ন হয়েছে ✓" else "পড়া সম্পন্ন হিসেবে চিহ্নিত করুন",
              style = MaterialTheme.typography.labelLarge,
            )
          }
          Spacer(Modifier.height(20.dp))
        }
      }
    }
  }

  if (showFontSheet) {
    ModalBottomSheet(onDismissRequest = { showFontSheet = false }) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = "আরবি অক্ষরের আকার পরিবর্তন করুন",
          style = MaterialTheme.typography.titleLarge,
        )
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
            .padding(12.dp),
        ) {
          Text(
            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            fontFamily = ArabicFontFamily,
            fontSize = (26 * userPrefs.arabicFontScale).sp,
            lineHeight = (44 * userPrefs.arabicFontScale).sp,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "উচ্চারণ: বিস্মিল্লা-হির রহ্‌মা-নির রহী-ম",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
          )
          Text(
            text = "অর্থ: পরম করুণাময়, অসীম দয়ালু আল্লাহর নামে",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
        Slider(
          value = userPrefs.arabicFontScale,
          onValueChange = onFontScaleChange,
          valueRange = 0.85f..1.5f,
          modifier = Modifier.testTag("arabic_font_slider"),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text("ছোট", style = MaterialTheme.typography.labelSmall)
          Text("মাঝারি", style = MaterialTheme.typography.labelSmall)
          Text("বড় (শিশু ও প্রবীণদের জন্য)", style = MaterialTheme.typography.labelSmall)
        }
      }
    }
  }

  selectedWord?.let { word ->
    ModalBottomSheet(onDismissRequest = { selectedWord = null }) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp)
          .padding(bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = word.arabic,
          fontFamily = ArabicFontFamily,
          fontSize = 44.sp,
          lineHeight = 64.sp,
          color = MaterialTheme.colorScheme.primary,
        )
        Text(
          text = "সহিহ উচ্চারণ: ${word.sahihBn}",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "অর্থ: ${word.meaningBn}",
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (word.tipBn.isNotBlank()) {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "তাজবীদ টিপস: ${word.tipBn}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              textAlign = TextAlign.Center,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AyahCard(
  ayah: Ayah,
  arabicFontScale: Float,
  showMistakeTips: Boolean,
  showWordByWord: Boolean,
  isBookmarked: Boolean,
  audioState: AudioPlaybackState,
  onToggleBookmark: () -> Unit,
  onPlay: () -> Unit,
  onWordClick: (WordBreakdown) -> Unit,
) {
  val ayahKey = "${ayah.surahNumber}:${ayah.ayahNumber}"
  val isPlaying = audioState is AudioPlaybackState.Playing && audioState.ayahKey == ayahKey
  val semantic = LocalSemanticColors.current

  Surface(
    shape = RoundedCornerShape(22.dp),
    color = if (isPlaying) {
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
    } else {
      MaterialTheme.colorScheme.surfaceContainerLow
    },
    border = BorderStroke(
      width = if (isPlaying) 1.5.dp else 1.dp,
      color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
    ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Top row: Ayah number + audio + bookmark
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text = "আয়াত ${ayah.ayahNumber.toBengaliDigits()}",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          AudioPlayIconButton(
            ayahKey = ayahKey,
            audioState = audioState,
            onClick = onPlay,
            modifier = Modifier.testTag("play_ayah_${ayah.surahNumber}_${ayah.ayahNumber}"),
          )
          IconButton(
            onClick = onToggleBookmark,
            modifier = Modifier.testTag("bookmark_ayah_${ayah.surahNumber}_${ayah.ayahNumber}"),
          ) {
            Icon(
              imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
              contentDescription = if (isBookmarked) "বুকমার্ক সরান" else "বুকমার্ক করুন",
              tint = if (isBookmarked) semantic.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      // Arabic Text (Amiri Quranic Naskh)
      Text(
        text = ayah.arabicText,
        fontFamily = ArabicFontFamily,
        fontSize = (28 * arabicFontScale).sp,
        lineHeight = (50 * arabicFontScale).sp,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.End,
        modifier = Modifier.fillMaxWidth(),
      )

      // Word by word chips
      AnimatedVisibility(visible = showWordByWord && ayah.words.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = "শব্দে শব্দে শিখুন (যেকোনো শব্দে ট্যাপ করুন):",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            ayah.words.forEach { word ->
              Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.clickable { onWordClick(word) },
              ) {
                Column(
                  horizontalAlignment = Alignment.CenterHorizontally,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                  Text(
                    text = word.arabic,
                    fontFamily = ArabicFontFamily,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary,
                  )
                  Text(
                    text = word.sahihBn,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = word.meaningBn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))

      // Sahih Bengali Pronunciation
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
          .padding(horizontal = 12.dp, vertical = 10.dp),
      ) {
        Text(
          text = "সহিহ বাংলা উচ্চারণ",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.height(2.dp))
        Text(
          text = ayah.sahihPronunciationBn,
          style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      // Bengali Meaning
      Column(modifier = Modifier.padding(horizontal = 4.dp)) {
        Text(
          text = "বাংলা অর্থ",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = ayah.meaningBn,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      // Mistake Warning & Pronunciation Tip
      AnimatedVisibility(visible = showMistakeTips && (ayah.commonMistakeBn.isNotBlank() || ayah.pronunciationTipBn.isNotBlank())) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          if (ayah.commonMistakeBn.isNotBlank()) {
            Surface(
              color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.75f),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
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
                  text = ayah.commonMistakeBn,
                  style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                  color = MaterialTheme.colorScheme.onErrorContainer,
                )
              }
            }
          }
          if (ayah.pronunciationTipBn.isNotBlank()) {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Lightbulb,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier
                    .padding(top = 1.dp)
                    .size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  text = ayah.pronunciationTipBn,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
              }
            }
          }
        }
      }
    }
  }
}
