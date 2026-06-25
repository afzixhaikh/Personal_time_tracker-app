package com.studytimer.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {

    @Insert
    suspend fun insert(session: StudySession): Long

    @Delete
    suspend fun delete(session: StudySession)

    /** Total study time per day, across all history. */
    @Query("SELECT dayEpoch, SUM(durationMillis) AS total FROM study_sessions GROUP BY dayEpoch")
    fun getDailyTotals(): Flow<List<DailyTotal>>

    /** All sessions recorded for a given day, newest first. */
    @Query("SELECT * FROM study_sessions WHERE dayEpoch = :day ORDER BY startTime DESC")
    fun getSessionsForDay(day: Long): Flow<List<StudySession>>

    /** Sum of study time over an inclusive day range. Returns 0 when empty. */
    @Query(
        "SELECT COALESCE(SUM(durationMillis), 0) FROM study_sessions " +
            "WHERE dayEpoch BETWEEN :startDay AND :endDay"
    )
    fun getTotalBetween(startDay: Long, endDay: Long): Flow<Long>
}
