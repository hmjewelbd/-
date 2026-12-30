package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
  @PrimaryKey val ayahKey: String,
  val surahNumber: Int,
  val ayahNumber: Int,
  val savedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "learned_letters")
data class LearnedLetterEntity(
  @PrimaryKey val letterId: Int,
  val learnedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "completed_surahs")
data class CompletedSurahEntity(
  @PrimaryKey val surahNumber: Int,
  val completedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "quiz_scores")
data class QuizScoreEntity(
  @PrimaryKey val categoryName: String,
  val bestScore: Int,
  val totalQuestions: Int,
  val updatedAt: Long = System.currentTimeMillis(),
)

@Dao
interface ProgressDao {
  @Query("SELECT ayahKey FROM bookmarks")
  fun observeBookmarkKeys(): Flow<List<String>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertBookmark(bookmark: BookmarkEntity)

  @Query("DELETE FROM bookmarks WHERE ayahKey = :key")
  suspend fun deleteBookmark(key: String)

  @Query("SELECT letterId FROM learned_letters")
  fun observeLearnedLetterIds(): Flow<List<Int>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLearnedLetter(letter: LearnedLetterEntity)

  @Query("DELETE FROM learned_letters WHERE letterId = :letterId")
  suspend fun deleteLearnedLetter(letterId: Int)

  @Query("SELECT surahNumber FROM completed_surahs")
  fun observeCompletedSurahs(): Flow<List<Int>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertCompletedSurah(surah: CompletedSurahEntity)

  @Query("DELETE FROM completed_surahs WHERE surahNumber = :surahNumber")
  suspend fun deleteCompletedSurah(surahNumber: Int)

  @Query("SELECT * FROM quiz_scores")
  fun observeQuizScores(): Flow<List<QuizScoreEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertQuizScore(score: QuizScoreEntity)
}

@Database(
  entities = [
    BookmarkEntity::class,
    LearnedLetterEntity::class,
    CompletedSurahEntity::class,
    QuizScoreEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class QuranDatabase : RoomDatabase() {
  abstract fun progressDao(): ProgressDao

  companion object {
    @Volatile
    private var INSTANCE: QuranDatabase? = null

    fun getInstance(context: Context): QuranDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          QuranDatabase::class.java,
          "quran_shikhi_progress.db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
