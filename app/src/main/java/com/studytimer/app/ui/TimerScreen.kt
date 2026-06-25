package com.studytimer.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.studytimer.app.StudyViewModel
import com.studytimer.app.util.epochDayOf
import com.studytimer.app.util.formatDuration
import com.studytimer.app.util.formatTimer
import com.studytimer.app.util.today

@Composable
fun TimerScreen(vm: StudyViewModel, modifier: Modifier = Modifier) {
    val start by vm.runningStart.collectAsState()
    val now by vm.now.collectAsState()
    val dailyTotals by vm.dailyTotals.collectAsState()

    val running = start > 0
    val elapsed = if (running) (now - start).coerceAtLeast(0) else 0L

    val todayEpoch = today().toEpochDay()
    val storedToday = dailyTotals[todayEpoch] ?: 0L
    val liveToday = if (running && epochDayOf(start) == todayEpoch) elapsed else 0L
    val todayTotal = storedToday + liveToday

    val buttonColor by animateColorAsState(
        targetValue = if (running) Color(0xFFDC2626) else MaterialTheme.colorScheme.primary,
        label = "buttonColor"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (running) "Studying…" else "Ready to study",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = formatTimer(elapsed),
            fontSize = 64.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(Modifier.height(40.dp))

        Button(
            onClick = { vm.toggle() },
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
            modifier = Modifier.size(160.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = if (running) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    contentDescription = if (running) "Stop" else "Start",
                    modifier = Modifier.size(48.dp),
                    tint = Color.White
                )
                Text(
                    text = if (running) "STOP" else "START",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }

        if (running) {
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { vm.cancelRunning() }) {
                Text("Discard this session", color = MaterialTheme.colorScheme.error)
            }
        }

        Spacer(Modifier.height(48.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                Modifier.padding(horizontal = 32.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Studied today",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
                Box(Modifier.height(4.dp))
                Text(
                    text = if (todayTotal > 0) formatDuration(todayTotal) else "0m",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}
