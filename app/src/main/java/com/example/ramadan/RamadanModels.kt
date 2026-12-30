package com.example.ramadan

import com.example.data.ArabicPhrase

data class BangladeshCity(
  val id: String,
  val nameBn: String,
  val apiCityName: String,
  val latitude: Double,
  val longitude: Double,
)

data class RamadanDaySchedule(
  val ramadanDay: Int,
  val dateLabelBn: String,
  val weekdayBn: String,
  val ashraLabelBn: String,
  val sehriLastTimeBn: String,
  val fajrTimeBn: String,
  val iftarTimeBn: String,
  val sehriHour: Int,
  val sehriMinute: Int,
  val iftarHour: Int,
  val iftarMinute: Int,
  val isoDate: String,
  val isToday: Boolean = false,
)

data class TodayFastTimes(
  val sehriLastTimeBn: String,
  val fajrTimeBn: String,
  val iftarTimeBn: String,
  val sehriEpochMillis: Long,
  val iftarEpochMillis: Long,
  val sourceNoteBn: String,
)

object RamadanRepository {
  val cities: List<BangladeshCity> = listOf(
    BangladeshCity("dhaka", "ঢাকা", "Dhaka", 23.8103, 90.4125),
    BangladeshCity("chittagong", "চট্টগ্রাম", "Chittagong", 22.3569, 91.7832),
    BangladeshCity("rajshahi", "রাজশাহী", "Rajshahi", 24.3745, 88.6042),
    BangladeshCity("khulna", "খুলনা", "Khulna", 22.8456, 89.5403),
    BangladeshCity("sylhet", "সিলেট", "Sylhet", 24.8949, 91.8687),
    BangladeshCity("barisal", "বরিশাল", "Barisal", 22.7010, 90.3535),
    BangladeshCity("rangpur", "রংপুর", "Rangpur", 25.7439, 89.2752),
    BangladeshCity("mymensingh", "ময়মনসিংহ", "Mymensingh", 24.7471, 90.4203),
  )

  fun getCity(id: String): BangladeshCity = cities.firstOrNull { it.id == id } ?: cities.first()

  // Verified authentic Duas for Ramadan with Sahih Bengali pronunciation & meaning
  val iftarStartPhrase = ArabicPhrase(
    arabic = "بِسْمِ اللَّهِ",
    sahihPronunciationBn = "বিস্মিল্লা-হ্",
    meaningBn = "আল্লাহর নামে (ইফতার শুরু করছি)।",
    reference = "সহীহ বুখারী ৫৩৭৬ • সহীহ মুসলিম ২০২২",
  )

  val iftarCompleteDua = ArabicPhrase(
    arabic = "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوقُ وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ",
    sahihPronunciationBn = "যাহাবায্‌ জ্বামা-উ ওয়াব্‌তাল্লাতিল ‘উরূ-ক্বু ওয়া ছাবাতাল আজ্‌রু ইন শা~~~আল্লা-হ্",
    meaningBn = "পিপাসা দূর হলো, শিরা-উপশিরা সিক্ত হলো এবং ইনশাআল্লাহ প্রতিদান নিশ্চিত হলো।",
    reference = "আবু দাঊদ ২৩৫৭ (হাসান সহীহ) — ইফতার করার পর পড়ুন",
  )

  val sehriReminderPhrase = ArabicPhrase(
    arabic = "تَسَحَّرُوا فَإِنَّ فِي السَّحُورِ بَرَكَةً",
    sahihPronunciationBn = "তাসাহ্‌হারূ- ফাইন্না ফিস্‌ সাহূ-রি বারাকাহ্",
    meaningBn = "তোমরা সাহারি খাও, কারণ সাহারির মধ্যে বরকত রয়েছে।",
    reference = "সহীহ বুখারী ১৯২৩ • সহীহ মুসলিম ১০৯৫",
  )

  val quranFastingVerse = ArabicPhrase(
    arabic = "يَا أَيُّهَا الَّذِينَ آمَنُوا كُتِبَ عَلَيْكُمُ الصِّيَامُ",
    sahihPronunciationBn = "ইয়া~~~ আইয়্যুহাল্লাযী-না আ-মানূ- কুতিবা ‘আলাইকুমুস্ব্‌-স্বিয়া-ম",
    meaningBn = "হে ঈমানদারগণ! তোমাদের উপর রোযা ফরজ করা হয়েছে।",
    reference = "সূরা আল-বাকারাহ ২:১৮৩",
  )

  const val sehriNiyatNoteBn =
    "রোযার নিয়ত অন্তরের সংকল্প—কোনো নির্দিষ্ট আরবি বাক্য মুখে পড়া বাধ্যতামূলক নয়। সাহারির জন্য জেগে ওঠা বা মনে মনে আগামীকাল রোযা রাখার ইচ্ছা করাই যথেষ্ট (সহীহ বুখারী ১)।"

  const val AZAN_AUDIO_URL = "https://cdn.aladhan.com/audio/adhans/a1.mp3"
}
