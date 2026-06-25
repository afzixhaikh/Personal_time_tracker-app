package com.studytimer.app.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** "1h 05m" / "5m 03s" / "42s" — compact, for totals and lists. */
fun formatDuration(millis: Long): String {
    val totalSec = millis / 1000
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return when {
        h > 0 -> String.format(Locale.US, "%dh %02dm", h, m)
        m > 0 -> String.format(Locale.US, "%dm %02ds", m, s)
        else -> String.format(Locale.US, "%ds", s)
    }
}

/** Short form for calendar cells: "1.5h" / "20m". */
fun formatCompact(millis: Long): String {
    val totalMin = millis / 60000
    return if (totalMin >= 60) {
        val hours = totalMin / 60.0
        String.format(Locale.US, "%.1fh", hours)
    } else {
        "${totalMin}m"
    }
}

/** "00:25:13" — live, ticking timer display. */
fun formatTimer(millis: Long): String {
    val totalSec = millis / 1000
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}

private val clockFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("h:mm a", Locale.US)

/** epoch millis -> "3:45 PM" in the device time zone. */
fun formatClock(epochMillis: Long): String =
    Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalTime()
        .format(clockFormatter)

/** The LocalDate.toEpochDay() for a given epoch-millis instant, device time zone. */
fun epochDayOf(epochMillis: Long): Long =
    Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .toEpochDay()

fun today(): LocalDate = LocalDate.now()
