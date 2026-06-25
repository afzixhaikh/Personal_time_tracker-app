package com.studytimer.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studytimer.app.StudyViewModel
import com.studytimer.app.util.formatClock
import com.studytimer.app.util.formatCompact
import com.studytimer.app.util.formatDuration
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val monthHeaderFmt = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.US)
private val dayHeaderFmt = DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.US)
private val rangeFmt = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.US)

@Composable
fun CalendarScreen(vm: StudyViewModel, modifier: Modifier = Modifier) {
    val dailyTotals by vm.dailyTotals.collectAsState()
    var visibleMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDay by remember { mutableStateOf<LocalDate?>(LocalDate.now()) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        MonthHeader(
            month = visibleMonth,
            onPrev = { visibleMonth = visibleMonth.minusMonths(1) },
            onNext = { visibleMonth = visibleMonth.plusMonths(1) }
        )
        Spacer(Modifier.height(8.dp))
        WeekdayHeader()
        Spacer(Modifier.height(4.dp))
        MonthGrid(
            month = visibleMonth,
            dailyTotals = dailyTotals,
            selectedDay = selectedDay,
            onSelectDay = { selectedDay = it }
        )

        Spacer(Modifier.height(20.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))

        DayDetail(vm = vm, day = selectedDay, dailyTotals = dailyTotals)

        Spacer(Modifier.height(20.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))

        RangeSummary(vm = vm)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MonthHeader(month: YearMonth, onPrev: () -> Unit, onNext: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrev) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
        }
        Text(
            text = month.atDay(1).format(monthHeaderFmt),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
        }
    }
}

@Composable
private fun WeekdayHeader() {
    // Monday-first week.
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    Row(Modifier.fillMaxWidth()) {
        days.forEach { d ->
            Text(
                text = d,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    dailyTotals: Map<Long, Long>,
    selectedDay: LocalDate?,
    onSelectDay: (LocalDate) -> Unit
) {
    val firstOfMonth = month.atDay(1)
    // ISO: Monday = 1 ... Sunday = 7. Leading blanks before day 1.
    val leadingBlanks = firstOfMonth.dayOfWeek.value - 1
    val daysInMonth = month.lengthOfMonth()
    val totalCells = leadingBlanks + daysInMonth
    val rows = (totalCells + 6) / 7
    val today = LocalDate.now()

    Column {
        for (row in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (col in 0 until 7) {
                    val cellIndex = row * 7 + col
                    val dayNum = cellIndex - leadingBlanks + 1
                    if (dayNum in 1..daysInMonth) {
                        val date = month.atDay(dayNum)
                        val millis = dailyTotals[date.toEpochDay()] ?: 0L
                        DayCell(
                            modifier = Modifier.weight(1f),
                            date = date,
                            studyMillis = millis,
                            isToday = date == today,
                            isSelected = date == selectedDay,
                            onClick = { onSelectDay(date) }
                        )
                    } else {
                        Box(Modifier.weight(1f).aspectRatio(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    modifier: Modifier,
    date: LocalDate,
    studyMillis: Long,
    isToday: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val minutes = studyMillis / 60000
    val intensity = when {
        minutes <= 0L -> 0f
        minutes < 30 -> 0.18f
        minutes < 60 -> 0.34f
        minutes < 120 -> 0.55f
        minutes < 240 -> 0.78f
        else -> 1f
    }
    val bg = if (intensity == 0f) Color.Transparent else primary.copy(alpha = intensity)
    val textColor = if (intensity >= 0.55f) Color.White else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .then(
                if (isSelected)
                    Modifier.border(2.dp, primary, RoundedCornerShape(8.dp))
                else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = date.dayOfMonth.toString(),
                fontSize = 13.sp,
                fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Normal,
                color = textColor,
                textAlign = TextAlign.Center
            )
            if (studyMillis > 0) {
                Text(
                    text = formatCompact(studyMillis),
                    fontSize = 9.sp,
                    color = textColor.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun DayDetail(vm: StudyViewModel, day: LocalDate?, dailyTotals: Map<Long, Long>) {
    if (day == null) {
        Text("Tap a day to see its sessions.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
        return
    }
    val sessions by remember(day) {
        vm.sessionsForDay(day.toEpochDay())
    }.collectAsState(initial = emptyList())

    val dayTotal = dailyTotals[day.toEpochDay()] ?: 0L

    Column {
        Text(
            text = day.format(dayHeaderFmt),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (dayTotal > 0) "Total: ${formatDuration(dayTotal)}" else "No study recorded.",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(8.dp))
        sessions.forEach { s ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = formatDuration(s.durationMillis),
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${formatClock(s.startTime)} – ${formatClock(s.endTime)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                IconButton(onClick = { vm.deleteSession(s) }) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Delete session",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RangeSummary(vm: StudyViewModel) {
    var rangeStart by remember { mutableStateOf(LocalDate.now().withDayOfMonth(1)) }
    var rangeEnd by remember { mutableStateOf(LocalDate.now()) }
    var showStart by remember { mutableStateOf(false) }
    var showEnd by remember { mutableStateOf(false) }

    // Keep the range ordered.
    val lo = if (rangeStart <= rangeEnd) rangeStart else rangeEnd
    val hi = if (rangeStart <= rangeEnd) rangeEnd else rangeStart

    val total by remember(lo, hi) {
        vm.totalBetween(lo.toEpochDay(), hi.toEpochDay())
    }.collectAsState(initial = 0L)

    val days = (hi.toEpochDay() - lo.toEpochDay() + 1).coerceAtLeast(1)
    val avgPerDay = total / days

    Text(
        text = "Total over a period",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(onClick = { showStart = true }, modifier = Modifier.weight(1f)) {
            Text("From: ${lo.format(rangeFmt)}", fontSize = 12.sp)
        }
        OutlinedButton(onClick = { showEnd = true }, modifier = Modifier.weight(1f)) {
            Text("To: ${hi.format(rangeFmt)}", fontSize = 12.sp)
        }
    }
    Spacer(Modifier.height(12.dp))
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f)
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = formatDuration(total),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "across $days day${if (days == 1L) "" else "s"} · avg ${formatDuration(avgPerDay)}/day",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }

    if (showStart) {
        DateDialog(
            initial = lo,
            onPick = { rangeStart = it; showStart = false },
            onDismiss = { showStart = false }
        )
    }
    if (showEnd) {
        DateDialog(
            initial = hi,
            onPick = { rangeEnd = it; showEnd = false },
            onDismiss = { showEnd = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateDialog(
    initial: LocalDate,
    onPick: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { millis ->
                    val picked = Instant.ofEpochMilli(millis)
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate()
                    onPick(picked)
                } ?: onDismiss()
            }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) {
        DatePicker(state = state)
    }
}
