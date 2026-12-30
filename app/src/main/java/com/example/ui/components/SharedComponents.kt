package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LocalSemanticColors

fun Int.toBengaliDigits(): String {
  val map = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
  return this.toString().map { ch ->
    if (ch in '0'..'9') map[ch - '0'] else ch
  }.joinToString("")
}

@Composable
fun IslamicBadgeNumber(
  number: Int,
  modifier: Modifier = Modifier,
  highlighted: Boolean = false,
) {
  val semantic = LocalSemanticColors.current
  val bg = if (highlighted) semantic.goldAccent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer
  val fg = if (highlighted) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.primary
  Box(
    contentAlignment = Alignment.Center,
    modifier = modifier
      .size(40.dp)
      .clip(RoundedCornerShape(12.dp))
      .background(bg),
  ) {
    Text(
      text = number.toBengaliDigits(),
      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
      color = fg,
    )
  }
}

@Composable
fun AudioPlayIconButton(
  ayahKey: String,
  audioState: AudioPlaybackState,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  tint: Color = MaterialTheme.colorScheme.primary,
) {
  val isLoading = audioState is AudioPlaybackState.Loading && audioState.ayahKey == ayahKey
  val isPlaying = audioState is AudioPlaybackState.Playing && audioState.ayahKey == ayahKey

  IconButton(
    onClick = onClick,
    modifier = modifier,
  ) {
    when {
      isLoading -> CircularProgressIndicator(
        strokeWidth = 2.dp,
        color = tint,
        modifier = Modifier.size(20.dp),
      )
      isPlaying -> Icon(
        imageVector = Icons.Rounded.Stop,
        contentDescription = "তেলাওয়াত বন্ধ করুন",
        tint = MaterialTheme.colorScheme.error,
        modifier = Modifier.size(22.dp),
      )
      else -> Icon(
        imageVector = Icons.Rounded.PlayArrow,
        contentDescription = "ক্বারীর তেলাওয়াত শুনুন",
        tint = tint,
        modifier = Modifier.size(24.dp),
      )
    }
  }
}

@Composable
fun SahihVsWrongPillCard(
  arabicText: String,
  wrongBn: String,
  sahihBn: String,
  reasonBn: String,
  categoryBn: String? = null,
  meaningBn: String = "",
  modifier: Modifier = Modifier,
) {
  val semantic = LocalSemanticColors.current
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (!categoryBn.isNullOrBlank()) {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = categoryBn,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
          }
        }
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
          Text(
            text = arabicText,
            fontFamily = ArabicFontFamily,
            fontSize = 24.sp,
            lineHeight = 36.sp,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.End,
          )
          if (meaningBn.isNotBlank()) {
            Text(
              text = "অর্থ: $meaningBn",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.End,
            )
          }
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(
                text = "প্রচলিত ভুল",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
              )
            }
            Spacer(Modifier.padding(top = 2.dp))
            Text(
              text = wrongBn,
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
              color = MaterialTheme.colorScheme.onErrorContainer,
            )
          }
        }

        Surface(
          color = semantic.successContainer,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f),
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = semantic.success,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(4.dp))
              Text(
                text = "সহিহ উচ্চারণ",
                style = MaterialTheme.typography.labelSmall,
                color = semantic.onSuccessContainer,
              )
            }
            Spacer(Modifier.padding(top = 2.dp))
            Text(
              text = sahihBn,
              style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
              color = semantic.onSuccessContainer,
            )
          }
        }
      }

      if (reasonBn.isNotBlank()) {
        Row(
          verticalAlignment = Alignment.Top,
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
              .padding(top = 2.dp)
              .size(16.dp),
          )
          Spacer(Modifier.width(6.dp))
          Text(
            text = reasonBn,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
fun PlayingBannerChip(
  textBn: String,
  onStop: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.primary,
    shape = RoundedCornerShape(14.dp),
    shadowElevation = 4.dp,
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .background(
          Brush.horizontalGradient(
            listOf(
              MaterialTheme.colorScheme.primary,
              MaterialTheme.colorScheme.tertiary,
            )
          )
        )
        .padding(horizontal = 14.dp, vertical = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        Icon(
          imageVector = Icons.Rounded.GraphicEq,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = textBn,
          style = MaterialTheme.typography.labelLarge,
          color = Color.White,
        )
      }
      IconButton(onClick = onStop) {
        Icon(
          imageVector = Icons.Rounded.Stop,
          contentDescription = "বন্ধ করুন",
          tint = Color.White,
        )
      }
    }
  }
}

@Composable
fun BismillahHeader(modifier: Modifier = Modifier) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
      .padding(vertical = 12.dp, horizontal = 16.dp),
  ) {
    Text(
      text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
      fontFamily = ArabicFontFamily,
      fontSize = 26.sp,
      lineHeight = 40.sp,
      color = MaterialTheme.colorScheme.primary,
      textAlign = TextAlign.Center,
    )
    Text(
      text = "উচ্চারণ: বিস্মিল্লা-হির রহ্‌মা-নির রহী-ম",
      style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
      color = MaterialTheme.colorScheme.onPrimaryContainer,
      textAlign = TextAlign.Center,
    )
    Text(
      text = "অর্থ: পরম করুণাময়, অসীম দয়ালু আল্লাহর নামে",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
  }
}
