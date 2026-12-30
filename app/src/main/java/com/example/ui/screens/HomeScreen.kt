package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.audio.AudioPlaybackState
import com.example.data.QuranRepository
import com.example.data.UserPrefs
import com.example.ui.AppTab
import com.example.ui.components.AudioPlayIconButton
import com.example.ui.components.SahihVsWrongPillCard
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LocalSemanticColors

@Composable
fun HomeScreen(
  userPrefs: UserPrefs,
  learnedLettersCount: Int,
  bookmarksCount: Int,
  completedSurahsCount: Int,
  isDarkTheme: Boolean,
  audioState: AudioPlaybackState,
  onToggleTheme: () -> Unit,
  onOpenSurah: (Int) -> Unit,
  onNavigateTab: (AppTab, Int?, Int?) -> Unit,
  onPlayAyah: (Int, Int, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val lastSurah = QuranRepository.getSurah(userPrefs.lastSurahNumber)
  val featuredAyah = QuranRepository.getSurah(1).ayahs[1] // রব্বিল 'আ-লামী-ন!
  val semantic = LocalSemanticColors.current
  val totalLetters = QuranRepository.arabicLetters.size
  val totalSurahs = QuranRepository.allSurahs.size

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Hero Banner with custom artwork
      item {
        val previewPainter = if (LocalInspectionMode.current) {
          painterResource(R.drawable.img_hero_banner)
        } else {
          null
        }
        Surface(
          shape = RoundedCornerShape(24.dp),
          shadowElevation = 4.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(16f / 9f),
          ) {
            AsyncImage(
              model = R.drawable.img_hero_banner,
              contentDescription = "কোরআন শিখি ব্যানার",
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
                    colors = listOf(
                      Color(0xD9073B2D),
                      Color(0x88073B2D),
                      Color(0x11073B2D),
                    )
                  )
                ),
            )
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  color = Color.White.copy(alpha = 0.18f),
                  shape = RoundedCornerShape(14.dp),
                ) {
                  Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                  ) {
                    Text(
                      text = "بِسْمِ اللَّهِ",
                      fontFamily = ArabicFontFamily,
                      fontSize = 16.sp,
                      color = Color(0xFFFDE6A7),
                    )
                    Text(
                      text = "বিস্মিল্লা-হ্ • আল্লাহর নামে",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color.White.copy(alpha = 0.9f),
                    )
                  }
                }
                IconButton(
                  onClick = onToggleTheme,
                  modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .testTag("theme_toggle_button"),
                ) {
                  Icon(
                    imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = "থিম পরিবর্তন করুন",
                    tint = Color(0xFFFDE6A7),
                    modifier = Modifier.size(20.dp),
                  )
                }
              }

              Column(modifier = Modifier.fillMaxWidth(0.72f)) {
                Text(
                  text = "আসসালামু আলাইকুম",
                  style = MaterialTheme.typography.labelLarge,
                  color = Color(0xFFFDE6A7),
                )
                Text(
                  text = "কোরআন শিখি",
                  style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                  color = Color.White,
                )
                Text(
                  text = "শতভাগ সহিহ বাংলা উচ্চারণ, শব্দে শব্দে অর্থ ও সহজ মাখরাজ সহ",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.9f),
                )
              }
            }
          }
        }
      }

      // Progress Stats Strip
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          StatMiniCard(
            icon = Icons.Rounded.School,
            value = "${learnedLettersCount.toBengaliDigits()}/${totalLetters.toBengaliDigits()}",
            label = "শেখা হরফ",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
              .weight(1f)
              .clickable { onNavigateTab(AppTab.LEARN, 0, 0) },
          )
          StatMiniCard(
            icon = Icons.Rounded.EmojiEvents,
            value = "${completedSurahsCount.toBengaliDigits()}/${totalSurahs.toBengaliDigits()}",
            label = "পড়া সূরা",
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
              .weight(1f)
              .clickable { onNavigateTab(AppTab.QURAN, null, null) },
          )
          StatMiniCard(
            icon = Icons.Rounded.Bookmark,
            value = bookmarksCount.toBengaliDigits(),
            label = "বুকমার্ক",
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier
              .weight(1f)
              .clickable { onNavigateTab(AppTab.QURAN, null, null) },
          )
        }
      }

      // Continue Reading Card
      item {
        Surface(
          onClick = { onOpenSurah(lastSurah.number) },
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("continue_reading_card"),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "সর্বশেষ পড়া চালিয়ে যান",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
              Spacer(Modifier.height(2.dp))
              Text(
                text = lastSurah.nameBn,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Text(
                text = "${lastSurah.sahihNameBn} • ${lastSurah.totalAyahs.toBengaliDigits()} আয়াত",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
              )
              Spacer(Modifier.height(8.dp))
              LinearProgressIndicator(
                progress = { (completedSurahsCount.toFloat() / totalSurahs.coerceAtLeast(1)).coerceIn(0.08f, 1f) },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                modifier = Modifier
                  .fillMaxWidth(0.85f)
                  .height(6.dp)
                  .clip(RoundedCornerShape(3.dp)),
              )
            }
            Column(horizontalAlignment = Alignment.End) {
              Text(
                text = lastSurah.nameArabic,
                fontFamily = ArabicFontFamily,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = lastSurah.sahihNameBn,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Spacer(Modifier.height(6.dp))
              Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = CircleShape,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                  Text(
                    text = "পড়ুন",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                  )
                  Spacer(Modifier.width(4.dp))
                  Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }
        }
      }

      // 2x2 Quick Start Grid (Great for Beginners & Kids)
      item {
        Text(
          text = "সহজ শুরু (শূন্য থেকে কোরআন)",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            QuickActionTile(
              title = "সহীহ নামাজ শিক্ষা",
              subtitle = "ফরজ, বিতর, তাহাজ্জুদ ও জানাজা",
              icon = Icons.Rounded.Verified,
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
              onClick = { onNavigateTab(AppTab.NAMAZ, null, null) },
              modifier = Modifier
                .weight(1f)
                .testTag("home_namaz_card"),
            )
            QuickActionTile(
              title = "রমজান ও আযান",
              subtitle = "সাহারি-ইফতার অ্যালার্ম",
              icon = Icons.Rounded.NightsStay,
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
              onClick = { onNavigateTab(AppTab.RAMADAN, null, null) },
              modifier = Modifier
                .weight(1f)
                .testTag("home_ramadan_card"),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            QuickActionTile(
              title = "নূরানী কায়েদা",
              subtitle = "২৯টি হরফ ও মাখরাজ",
              icon = Icons.Rounded.RecordVoiceOver,
              containerColor = MaterialTheme.colorScheme.tertiaryContainer,
              contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
              onClick = { onNavigateTab(AppTab.LEARN, 0, 0) },
              modifier = Modifier
                .weight(1f)
                .testTag("home_qaida_card"),
            )
            QuickActionTile(
              title = "সহিহ বনাম ভুল",
              subtitle = "সাধারণ ভুল সংশোধন",
              icon = Icons.Rounded.Spellcheck,
              containerColor = semantic.successContainer,
              contentColor = semantic.onSuccessContainer,
              onClick = { onNavigateTab(AppTab.LEARN, 0, 2) },
              modifier = Modifier
                .weight(1f)
                .testTag("home_mistakes_card"),
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            QuickActionTile(
              title = "কোরআন ও আমপারা",
              subtitle = "আমপারার ৩০টি সূরাসহ",
              icon = Icons.AutoMirrored.Rounded.MenuBook,
              containerColor = MaterialTheme.colorScheme.surfaceVariant,
              contentColor = MaterialTheme.colorScheme.onSurface,
              onClick = { onNavigateTab(AppTab.QURAN, null, null) },
              modifier = Modifier
                .weight(1f)
                .testTag("home_surah_card"),
            )
            QuickActionTile(
              title = "তাজবীদ ও কুইজ",
              subtitle = "খেলে খেলে শিখুন",
              icon = Icons.Rounded.Quiz,
              containerColor = MaterialTheme.colorScheme.surfaceVariant,
              contentColor = MaterialTheme.colorScheme.onSurface,
              onClick = { onNavigateTab(AppTab.LEARN, 2, null) },
              modifier = Modifier
                .weight(1f)
                .testTag("home_quiz_card"),
            )
          }
        }
      }

      // Highlighted Sahih Pronunciation Tip (directly honors user's example!)
      item {
        Text(
          text = "আজকের সহিহ উচ্চারণ টিপস",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        SahihVsWrongPillCard(
          arabicText = "رَبِّ الْعَالَمِينَ",
          wrongBn = "রাব্বিল আলামিন",
          sahihBn = "রব্বিল 'আ-লামী-ন",
          meaningBn = "সকল জগতের প্রতিপালক",
          reasonBn = "'র' হরফে জবর থাকায় মোটা করে 'রব্বিল' বলতে হয়। আর 'আলামীন' শব্দের শুরুতে আইন (ع) থাকায় গলার মাঝখান একটু চেপে উচ্চারণ করুন।",
          categoryBn = "অত্যন্ত গুরুত্বপূর্ণ",
        )
      }

      // Featured Daily Ayah Card with Audio
      item {
        val ayahKey = "${featuredAyah.surahNumber}:${featuredAyah.ayahNumber}"
        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(18.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(10.dp),
              ) {
                Text(
                  text = "সূরা আল-ফাতিহা • আয়াত ২",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
              AudioPlayIconButton(
                ayahKey = ayahKey,
                audioState = audioState,
                onClick = { onPlayAyah(featuredAyah.surahNumber, featuredAyah.ayahNumber, featuredAyah.globalAyahNumber) },
              )
            }
            Spacer(Modifier.height(10.dp))
            Text(
              text = featuredAyah.arabicText,
              fontFamily = ArabicFontFamily,
              fontSize = 28.sp,
              lineHeight = 46.sp,
              color = MaterialTheme.colorScheme.onSurface,
              textAlign = TextAlign.End,
              modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            Text(
              text = "সহিহ উচ্চারণ: ${featuredAyah.sahihPronunciationBn}",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "অর্থ: ${featuredAyah.meaningBn}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun StatMiniCard(
  icon: ImageVector,
  value: String,
  label: String,
  tint: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(20.dp),
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun QuickActionTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  containerColor: Color,
  contentColor: Color,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    color = containerColor,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(40.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(contentColor.copy(alpha = 0.14f)),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = contentColor,
          modifier = Modifier.size(22.dp),
        )
      }
      Column {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
          color = contentColor,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = contentColor.copy(alpha = 0.82f),
        )
      }
    }
  }
}
