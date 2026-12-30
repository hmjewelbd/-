package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import com.example.data.QuizCategory
import com.example.data.QuizScoreEntity
import com.example.data.QuranRepository
import com.example.ui.components.toBengaliDigits
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LocalSemanticColors

@Composable
fun QuizScreen(
  quizScores: Map<String, QuizScoreEntity>,
  onSaveScore: (QuizCategory, Int, Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var activeCategory by remember { mutableStateOf<QuizCategory?>(null) }

  if (activeCategory == null) {
    QuizHomeView(
      quizScores = quizScores,
      onStartCategory = { activeCategory = it },
      modifier = modifier,
    )
  } else {
    ActiveQuizView(
      category = activeCategory!!,
      onFinish = { score, total -> onSaveScore(activeCategory!!, score, total) },
      onExit = { activeCategory = null },
      modifier = modifier,
    )
  }
}

@Composable
private fun QuizHomeView(
  quizScores: Map<String, QuizScoreEntity>,
  onStartCategory: (QuizCategory) -> Unit,
  modifier: Modifier = Modifier,
) {
  val semantic = LocalSemanticColors.current
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 680.dp),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item {
        val previewPainter = if (LocalInspectionMode.current) {
          painterResource(R.drawable.img_quiz_banner)
        } else {
          null
        }
        Surface(
          shape = RoundedCornerShape(22.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(16f / 8f),
          ) {
            AsyncImage(
              model = R.drawable.img_quiz_banner,
              contentDescription = "কুইজ ব্যানার",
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
                    listOf(Color(0xDA063029), Color(0x88063029), Color(0x11063029))
                  )
                ),
            )
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
              verticalArrangement = Arrangement.Center,
            ) {
              Text(
                text = "মজার কুইজ চ্যালেঞ্জ",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = "খেলে খেলে যাচাই করুন আপনার সহিহ উচ্চারণ,\nহরফ চেনা ও তাজবীদ জ্ঞান!",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.fillMaxWidth(0.75f),
              )
            }
          }
        }
      }

      items(QuizCategory.entries) { category ->
        val questionsCount = QuranRepository.quizQuestions.count { it.category == category }
        val saved = quizScores[category.name]
        val icon = when (category) {
          QuizCategory.PRONUNCIATION -> Icons.Rounded.RecordVoiceOver
          QuizCategory.LETTERS -> Icons.Rounded.School
          QuizCategory.TAJWEED -> Icons.Rounded.Quiz
        }
        val desc = when (category) {
          QuizCategory.PRONUNCIATION -> "‘রব্বিল 'আ-লামী-ন’ বনাম ভুল উচ্চারণ ধরার দারুণ টেস্ট"
          QuizCategory.LETTERS -> "আরবি হরফ ও তাদের আসল মাখরাজ চেনার কুইজ"
          QuizCategory.TAJWEED -> "গুন্নাহ, কলকালা, মোটা হরফ ও মাদ্দ নিয়ম যাচাই"
        }

        Surface(
          onClick = { onStartCategory(category) },
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_category_${category.name.lowercase()}"),
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            ) {
              Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp),
              )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = category.labelBn,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(Modifier.height(6.dp))
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Surface(
                  color = MaterialTheme.colorScheme.secondaryContainer,
                  shape = RoundedCornerShape(8.dp),
                ) {
                  Text(
                    text = "${questionsCount.toBengaliDigits()} টি প্রশ্ন",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
                if (saved != null) {
                  Surface(
                    color = semantic.successContainer,
                    shape = RoundedCornerShape(8.dp),
                  ) {
                    Text(
                      text = "সেরা স্কোর: ${saved.bestScore.toBengaliDigits()}/${saved.totalQuestions.toBengaliDigits()}",
                      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                      color = semantic.onSuccessContainer,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ActiveQuizView(
  category: QuizCategory,
  onFinish: (Int, Int) -> Unit,
  onExit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BackHandler(onBack = onExit)

  val questions = remember(category) {
    QuranRepository.quizQuestions.filter { it.category == category }
  }
  var currentIndex by remember { mutableIntStateOf(0) }
  var selectedOption by remember { mutableStateOf<Int?>(null) }
  var score by remember { mutableIntStateOf(0) }
  var finished by remember { mutableStateOf(false) }
  val semantic = LocalSemanticColors.current

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    // Top bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 680.dp)
        .padding(vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onExit) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ফিরে যান")
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(text = category.labelBn, style = MaterialTheme.typography.titleMedium)
        if (!finished) {
          Text(
            text = "প্রশ্ন ${(currentIndex + 1).toBengaliDigits()} / ${questions.size.toBengaliDigits()}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
      Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = CircleShape,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.Star,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(16.dp),
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = score.toBengaliDigits(),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSecondaryContainer,
          )
        }
      }
    }

    if (finished) {
      val percent = (score * 100) / questions.size.coerceAtLeast(1)
      val message = when {
        percent >= 80 -> "মাশাআল্লাহ! অসাধারণ হয়েছে!"
        percent >= 50 -> "ভালো চেষ্টা! আরেকটু চর্চায় দারুণ হবে।"
        else -> "হতাশ হবেন না! কায়েদা দেখে আবার চেষ্টা করুন।"
      }
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 520.dp)
          .padding(top = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(96.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer),
        ) {
          Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(52.dp),
          )
        }
        Text(
          text = message,
          style = MaterialTheme.typography.headlineSmall,
          textAlign = TextAlign.Center,
        )
        Text(
          text = "আপনার স্কোর: ${score.toBengaliDigits()} / ${questions.size.toBengaliDigits()}",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.primary,
        )
        Button(
          onClick = {
            currentIndex = 0
            selectedOption = null
            score = 0
            finished = false
          },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("quiz_retry_button"),
        ) {
          Icon(Icons.Rounded.Refresh, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("আবার খেলুন")
        }
        OutlinedButton(
          onClick = onExit,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
        ) {
          Text("অন্য কুইজ বেছে নিন")
        }
      }
    } else {
      val q = questions[currentIndex]
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 680.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        LinearProgressIndicator(
          progress = { (currentIndex + 1).toFloat() / questions.size },
          color = MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp)),
        )

        Surface(
          shape = RoundedCornerShape(22.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = q.promptBn,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              textAlign = TextAlign.Center,
            )
            Text(
              text = q.displayArabic,
              fontFamily = ArabicFontFamily,
              fontSize = 34.sp,
              lineHeight = 52.sp,
              color = MaterialTheme.colorScheme.primary,
              textAlign = TextAlign.Center,
            )
            if (selectedOption != null || q.category == QuizCategory.PRONUNCIATION) {
              if (selectedOption != null) {
                Text(
                  text = "উচ্চারণ: ${q.displayPronunciationBn}",
                  style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                  textAlign = TextAlign.Center,
                )
              }
              Text(
                text = "অর্থ: ${q.displayMeaningBn}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
              )
            }
          }
        }

        q.options.forEachIndexed { idx, option ->
          val answered = selectedOption != null
          val isCorrect = idx == q.correctIndex
          val isPicked = idx == selectedOption

          val bgColor = when {
            answered && isCorrect -> semantic.successContainer
            answered && isPicked && !isCorrect -> MaterialTheme.colorScheme.errorContainer
            else -> MaterialTheme.colorScheme.surfaceContainerLow
          }
          val borderColor = when {
            answered && isCorrect -> semantic.success
            answered && isPicked && !isCorrect -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.outlineVariant
          }

          Surface(
            onClick = {
              if (selectedOption == null) {
                selectedOption = idx
                if (idx == q.correctIndex) score++
              }
            },
            shape = RoundedCornerShape(16.dp),
            color = bgColor,
            border = BorderStroke(if (answered && (isCorrect || isPicked)) 1.5.dp else 1.dp, borderColor),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("quiz_option_$idx"),
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Text(
                text = option,
                style = MaterialTheme.typography.bodyLarge.copy(
                  fontWeight = if (answered && isCorrect) FontWeight.Bold else FontWeight.Medium,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
              )
              if (answered && isCorrect) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "সঠিক", tint = semantic.success)
              } else if (answered && isPicked) {
                Icon(Icons.Rounded.Cancel, contentDescription = "ভুল", tint = MaterialTheme.colorScheme.error)
              }
            }
          }
        }

        AnimatedVisibility(visible = selectedOption != null) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "ব্যাখ্যা: ${q.explanationBn}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(14.dp),
              )
            }
            Button(
              onClick = {
                if (currentIndex + 1 < questions.size) {
                  currentIndex++
                  selectedOption = null
                } else {
                  onFinish(score, questions.size)
                  finished = true
                }
              },
              colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("quiz_next_button"),
            ) {
              Text(if (currentIndex + 1 < questions.size) "পরবর্তী প্রশ্ন" else "ফলাফল দেখুন")
            }
          }
        }

        Spacer(Modifier.height(20.dp))
      }
    }
  }
}
