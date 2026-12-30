package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.ArabicPhrase
import com.example.data.NamazRepository
import com.example.data.NamazStep
import com.example.data.RakatRow
import com.example.ui.components.IslamicBadgeNumber
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LocalSemanticColors

@Composable
fun NamazScreen(modifier: Modifier = Modifier) {
  var selectedTab by remember { mutableIntStateOf(0) }
  val tabs = listOf("নামাজ", "ওযূ", "যিকির", "রাকাত")

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 700.dp),
    ) {
      // Source Attribution Banner
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.Rounded.Verified,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
          Spacer(Modifier.width(8.dp))
          Column {
            Text(
              text = "সহীহ নামাজ শিক্ষা (ছালাতুর রাসূল ছাঃ)",
              style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
              text = "ড. মুহাম্মাদ আসাদুল্লাহ আল-গালিব অনুসৃত • কেবল কোরআন, সহীহ বুখারী ও মুসলিম",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
            )
          }
        }
      }

      PrimaryTabRow(
        selectedTabIndex = selectedTab,
        containerColor = MaterialTheme.colorScheme.surface,
      ) {
        tabs.forEachIndexed { index, title ->
          Tab(
            selected = selectedTab == index,
            onClick = { selectedTab = index },
            text = { Text(text = title, style = MaterialTheme.typography.labelLarge, maxLines = 1) },
            modifier = Modifier.testTag("namaz_tab_$index"),
          )
        }
      }

      when (selectedTab) {
        0 -> NamazStepsList(
          headerTitle = "ধাপে ধাপে সহীহ ছালাত আদায়ের পদ্ধতি",
          headerSubtitle = "তাকবীরে তাহরীমা থেকে সালাম ফিরানো পর্যন্ত প্রতিটি দোয়ার সহিহ বাংলা উচ্চারণ, অর্থ ও হাদিসের রেফারেন্স:",
          steps = NamazRepository.salahSteps,
        )
        1 -> NamazStepsList(
          headerTitle = "সহীহ ওযূ করার পূর্ণাঙ্গ পদ্ধতি",
          headerSubtitle = "কোরআন ও সহীহ বুখারী-মুসলিম অনুযায়ী পবিত্রতা অর্জনের সহজ ধাপ:",
          steps = NamazRepository.wuduSteps,
        )
        2 -> NamazStepsList(
          headerTitle = "নামাজ পরবর্তী সহীহ যিকির ও দোয়া",
          headerSubtitle = "সালাম ফিরানোর পর নবী (ছাঃ) যেসব যিকির ও তাসবীহ নিয়মিত পড়তেন:",
          steps = NamazRepository.postSalahAdhkar,
        )
        else -> RakatAndRulesTab()
      }
    }
  }
}

@Composable
private fun NamazStepsList(
  headerTitle: String,
  headerSubtitle: String,
  steps: List<NamazStep>,
) {
  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Column {
        Text(
          text = headerTitle,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
          text = headerSubtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }

    items(steps, key = { "${it.category.name}_${it.stepNumber}" }) { step ->
      NamazStepCard(step = step)
    }

    item { Spacer(Modifier.height(12.dp)) }
  }
}

@Composable
private fun NamazStepCard(step: NamazStep) {
  var expanded by remember { mutableStateOf(step.stepNumber <= 2) }
  val semantic = LocalSemanticColors.current

  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Surface(
        onClick = { expanded = !expanded },
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("namaz_step_${step.category.name.lowercase()}_${step.stepNumber}"),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IslamicBadgeNumber(number = step.stepNumber)
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = step.titleBn,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = step.subtitleBn,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          Icon(
            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = if (expanded) "সংক্ষিপ্ত করুন" else "বিস্তারিত দেখুন",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Spacer(Modifier.height(10.dp))

      // Quick Summary always visible
      Text(
        text = step.actionSummaryBn,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      // Arabic phrases ALWAYS show pronunciation + Bengali meaning right underneath
      if (step.phrases.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          step.phrases.forEach { phrase ->
            NamazArabicPhraseCard(phrase = phrase)
          }
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier.padding(top = 12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Text(
            text = "দলিল ও বিস্তারিত বিবরণ",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
          )
          Text(
            text = step.detailedRuleBn,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Surface(
            color = semantic.successContainer.copy(alpha = 0.7f),
            shape = RoundedCornerShape(10.dp),
          ) {
            Text(
              text = "সূত্র: ${step.hadithReferenceBn}",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = semantic.onSuccessContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }

          if (step.importantNoteBn.isNotBlank()) {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Icon(
                  imageVector = Icons.Rounded.AutoAwesome,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.secondary,
                  modifier = Modifier
                    .padding(top = 1.dp)
                    .size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                  text = step.importantNoteBn,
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

@Composable
fun NamazArabicPhraseCard(phrase: ArabicPhrase, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
      .padding(12.dp),
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    if (phrase.repeatNoteBn.isNotBlank()) {
      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(8.dp),
      ) {
        Text(
          text = phrase.repeatNoteBn,
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.onSecondaryContainer,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
      }
    }
    Text(
      text = phrase.arabic,
      fontFamily = ArabicFontFamily,
      fontSize = 24.sp,
      lineHeight = 42.sp,
      color = MaterialTheme.colorScheme.primary,
      textAlign = TextAlign.End,
      modifier = Modifier.fillMaxWidth(),
    )
    Text(
      text = "উচ্চারণ: ${phrase.sahihPronunciationBn}",
      style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = "অর্থ: ${phrase.meaningBn}",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (phrase.reference.isNotBlank()) {
      Text(
        text = "রেফারেন্স: ${phrase.reference}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@Composable
private fun RakatAndRulesTab() {
  LazyColumn(
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Text(
        text = "পাঁচ ওয়াক্ত ও বিতর নামাজের রাকাত ছক",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
      )
      Text(
        text = "সহীহ বুখারী ও মুসলিমের হাদিস অনুসারে সুন্নাতে মুয়াক্কাদা ও ফরজ রাকাত:",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    items(NamazRepository.rakatTable, key = { it.prayerNameBn }) { row ->
      RakatCard(row)
    }

    item {
      Spacer(Modifier.height(4.dp))
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Rounded.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = "নারী ও পুরুষের নামাজের বিধান",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }
          NamazArabicPhraseCard(phrase = NamazRepository.menWomenGuideline)
          Text(
            text = NamazRepository.menWomenNoteBn,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
      Spacer(Modifier.height(14.dp))
    }
  }
}

@Composable
private fun RakatCard(row: RakatRow) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = row.prayerNameBn,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = MaterialTheme.colorScheme.primary,
        )
        Surface(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(8.dp),
        ) {
          Text(
            text = row.totalNoteBn,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
      }
      Text(
        text = "ফরজের আগে: ${row.beforeSunnahBn}",
        style = MaterialTheme.typography.bodySmall,
      )
      Text(
        text = "ফরজ: ${row.fardBn}",
        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = "ফরজের পরে: ${row.afterSunnahBn}",
        style = MaterialTheme.typography.bodySmall,
      )
      Text(
        text = "সূত্র: ${row.referenceBn}",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
      )
    }
  }
}
