package com.studytimer.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One completed study session (one Start -> Stop cycle).
 *
 * [dayEpoch] is the LocalDate.toEpochDay() of the moment the session started,
 * in the device's local time zone. It is stored explicitly so day grouping and
 * date-range queries are cheap and stable. A session that crosses midnight is
 * attributed entirely to the day it started on.
 */
@Entity(tableName = "study_sessions")
data class StudySession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTime: Long,        // epoch millis
    val endTime: Long,          // epoch millis
    val durationMillis: Long,   // endTime - startTime
    val dayEpoch: Long          // LocalDate.toEpochDay() of startTime
)

/** Aggregated total study time for a single day. */
data class DailyTotal(
    val dayEpoch: Long,
    val total: Long
)
