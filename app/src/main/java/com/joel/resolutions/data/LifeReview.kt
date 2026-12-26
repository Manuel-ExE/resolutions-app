package com.joel.resolutions.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

/** Life areas the person rates from 1 to 10, matching the paper yearly-recap layout. */
object LifeAreas {
    const val HEALTH = "health"
    const val FAMILY = "family"
    const val SPIRITUALITY = "spirituality"
    const val FINANCE = "finance"
    const val EDUCATION = "education"
    const val FRIENDS = "friends"
    const val FUN = "fun"

    /** Stable order used everywhere the areas are shown. */
    val ALL = listOf(HEALTH, FAMILY, SPIRITUALITY, FINANCE, EDUCATION, FRIENDS, FUN)

    fun localizationKey(areaKey: String): String = when (areaKey) {
        HEALTH -> "area_health"
        FAMILY -> "area_family"
        SPIRITUALITY -> "area_spirituality"
        FINANCE -> "area_finance"
        EDUCATION -> "area_education"
        FRIENDS -> "area_friends"
        FUN -> "area_fun"
        else -> "area_health"
    }
}

/** Kinds of free-form notes on the review sheet. */
object ReviewNoteKind {
    const val STOP_DOING = "stop_doing"
    const val OPEN_LOOP = "open_loop"
    const val RULE = "rule"
}

@Entity(tableName = "life_area_ratings")
data class LifeAreaRating(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val areaKey: String,
    val score: Int,
    val ratedAt: String
)

@Entity(tableName = "review_notes")
data class ReviewNote(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String,
    val text: String,
    val done: Boolean = false,
    val createdAt: String
)

/** Average score of one area inside one half of a year, for the yearly recap. */
data class AreaRecap(val areaKey: String, val firstHalf: Double?, val secondHalf: Double?)

object LifeReviewEngine {
    /** Latest score per area: ratings ordered by date then id, later entries win. */
    fun latestScores(all: List<LifeAreaRating>): Map<String, Int> =
        all.sortedWith(compareBy({ it.ratedAt }, { it.id })).associate { it.areaKey to it.score }

    /** Yearly recap like the paper: average score per area for each half of the year. */
    fun yearlyRecap(all: List<LifeAreaRating>, year: String): List<AreaRecap> {
        val inYear = all.filter { it.ratedAt.startsWith(year) }
        return LifeAreas.ALL.map { area ->
            val scores = inYear.filter { it.areaKey == area }
            val h1 = scores.filter { it.ratedAt.substring(5, 7).toIntOrNull() ?: 1 <= 6 }
                .map { it.score }
            val h2 = scores.filter { (it.ratedAt.substring(5, 7).toIntOrNull() ?: 1) > 6 }
                .map { it.score }
            AreaRecap(
                areaKey = area,
                firstHalf = if (h1.isEmpty()) null else h1.average(),
                secondHalf = if (h2.isEmpty()) null else h2.average()
            )
        }
    }
}

@Dao
interface LifeReviewDao {
    @Query("SELECT * FROM life_area_ratings ORDER BY ratedAt ASC, id ASC")
    suspend fun getAllRatings(): List<LifeAreaRating>

    @Insert
    suspend fun addRatings(ratings: List<LifeAreaRating>)

    @Query("DELETE FROM life_area_ratings WHERE ratedAt = :day")
    suspend fun deleteRatingsForDay(day: String)

    @Query("DELETE FROM life_area_ratings")
    suspend fun clearRatings()

    @Query("SELECT * FROM review_notes ORDER BY id ASC")
    suspend fun getAllNotes(): List<ReviewNote>

    @Insert
    suspend fun addNote(note: ReviewNote): Long

    @Update
    suspend fun updateNote(note: ReviewNote)

    @Query("DELETE FROM review_notes WHERE id = :id")
    suspend fun deleteNote(id: Long)

    @Query("DELETE FROM review_notes")
    suspend fun clearNotes()

    @Insert
    suspend fun addNotes(notes: List<ReviewNote>)

    @Transaction
    suspend fun restoreLifeReview(ratings: List<LifeAreaRating>, notes: List<ReviewNote>) {
        clearRatings()
        clearNotes()
        if (ratings.isNotEmpty()) addRatings(ratings)
        if (notes.isNotEmpty()) addNotes(notes)
    }
}
