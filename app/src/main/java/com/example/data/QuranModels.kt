package com.example.data

enum class SurahCategory(val labelBn: String) {
  ALL("সব সূরা"),
  AMPARA("আমপারা (৩০ পারা)"),
  NAMAZ("নামাজের সূরা"),
  PROTECTION("সুরক্ষা ও দোয়া"),
  BOOKMARKED("বুকমার্ক"),
}

data class WordBreakdown(
  val arabic: String,
  val sahihBn: String,
  val meaningBn: String,
  val tipBn: String = "",
)

data class Ayah(
  val surahNumber: Int,
  val ayahNumber: Int,
  val globalAyahNumber: Int,
  val arabicText: String,
  val sahihPronunciationBn: String,
  val meaningBn: String,
  val pronunciationTipBn: String = "",
  val commonMistakeBn: String = "",
  val words: List<WordBreakdown> = emptyList(),
)

data class Surah(
  val number: Int,
  val nameArabic: String,
  val nameBn: String,
  val sahihNameBn: String,
  val meaningBn: String,
  val revelationPlaceBn: String,
  val totalAyahs: Int,
  val showBismillah: Boolean = true,
  val isNamazEssential: Boolean = true,
  val isProtection: Boolean = false,
  val introTipBn: String = "",
  val ayahs: List<Ayah>,
)

data class ArabicLetter(
  val id: Int,
  val symbol: String,
  val nameBn: String,
  val sahihSoundBn: String,
  val makhrajTitleBn: String,
  val makhrajDetailBn: String,
  val mistakeWarningBn: String = "",
  val zabarSound: String,
  val zerSound: String,
  val peshSound: String,
  val exampleWordAr: String,
  val exampleWordBn: String,
  val exampleMeaningBn: String,
  val isHeavy: Boolean = false,
  val isThroat: Boolean = false,
  val isTipOfTongue: Boolean = false,
  val isQalqalah: Boolean = false,
)

data class HarakatLesson(
  val id: String,
  val symbol: String,
  val titleBn: String,
  val shortRuleBn: String,
  val exampleAr: String,
  val exampleSahihBn: String,
  val exampleMeaningBn: String,
  val wrongReadBn: String,
  val explanationBn: String,
)

data class PronunciationMistake(
  val id: String,
  val categoryBn: String,
  val arabicText: String,
  val wrongBn: String,
  val sahihBn: String,
  val meaningBn: String,
  val reasonBn: String,
)

data class TajweedRule(
  val id: String,
  val titleBn: String,
  val arabicTitle: String,
  val arabicTitleMeaningBn: String,
  val subtitleBn: String,
  val lettersPreview: String,
  val lettersPreviewBn: String,
  val explanationBn: String,
  val examples: List<TajweedExample>,
  val tagBn: String,
)

data class TajweedExample(
  val arabic: String,
  val sahihBn: String,
  val meaningBn: String,
  val noteBn: String,
)

enum class QuizCategory(val labelBn: String) {
  PRONUNCIATION("সহিহ উচ্চারণ"),
  LETTERS("আরবি হরফ"),
  TAJWEED("তাজবীদ ও হরকত"),
}

data class QuizQuestion(
  val id: String,
  val category: QuizCategory,
  val promptBn: String,
  val displayArabic: String,
  val displayPronunciationBn: String,
  val displayMeaningBn: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanationBn: String,
)

data class PronunciationLegendItem(
  val marker: String,
  val meaningBn: String,
  val exampleBn: String,
)
