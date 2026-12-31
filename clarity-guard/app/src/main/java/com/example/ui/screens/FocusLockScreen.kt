package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FocusSessionEntity
import com.example.data.formatDurationBengali
import com.example.ui.ClarityGuardUiState
import com.example.ui.components.ClaritySecondaryTopBar
import com.example.ui.theme.GuardAmber
import com.example.ui.theme.GuardAmberSoft
import com.example.ui.theme.GuardBlue
import com.example.ui.theme.GuardBlueSoft
import com.example.ui.theme.GuardCyan
import com.example.ui.theme.GuardGreen
import com.example.ui.theme.GuardGreenSoft
import com.example.ui.theme.GuardRed
import java.util.Locale

@Composable
fun FocusLockScreen(
    uiState: ClarityGuardUiState,
    onSelectDuration: (Int) -> Unit,
    onLabelChange: (String) -> Unit,
    onToggleStrictMode: (Boolean) -> Unit,
    onStartTimer: () -> Unit,
    onStopTimer: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    BackHandler(onBack = onBack)

    val timer = uiState.focusTimer
    val totalSeconds = (timer.selectedMinutes * 60).coerceAtLeast(1)
    val sweepFraction = timer.remainingSeconds.toFloat() / totalSeconds.toFloat()
    val minutesPart = timer.remainingSeconds / 60
    val secondsPart = timer.remainingSeconds % 60
    val clockText = String.format(Locale.US, "%02d:%02d", minutesPart, secondsPart)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(top = contentPadding.calculateTopPadding()),
        ) {
            ClaritySecondaryTopBar(
                title = "Focus Lock",
                subtitle = "গভীর মনোযোগের জন্য ডিস্ট্রাকশন বন্ধ রাখুন",
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 6.dp,
                    bottom = contentPadding.calculateBottomPadding() + 28.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Circular timer card
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 26.dp, horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            Box(
                                modifier = Modifier.size(220.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val strokeWidth = 16.dp.toPx()
                                    drawArc(
                                        color = trackColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                    )
                                    drawArc(
                                        brush = Brush.sweepGradient(
                                            colors = listOf(GuardBlue, GuardCyan, GuardBlue),
                                        ),
                                        startAngle = -90f,
                                        sweepAngle = 360f * sweepFraction,
                                        useCenter = false,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(GuardAmberSoft),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lock,
                                            contentDescription = null,
                                            tint = GuardAmber,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = clockText,
                                        style = MaterialTheme.typography.displayLarge.copy(
                                            fontSize = 44.sp,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = if (timer.isRunning) "ফোকাস চলছে..." else timer.label.ifBlank { "প্রস্তুত" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (timer.isRunning) GuardGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }

                            // Preset chips
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf(15, 25, 45, 60).forEach { mins ->
                                    val selected = timer.selectedMinutes == mins
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = !timer.isRunning) {
                                                onSelectDuration(mins)
                                            }
                                            .testTag("focus_duration_$mins"),
                                        color = if (selected) GuardBlue else GuardBlueSoft,
                                        shape = RoundedCornerShape(14.dp),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(vertical = 10.dp),
                                        ) {
                                            Text(
                                                text = "$mins মি",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                color = if (selected) Color.White else GuardBlue,
                                            )
                                        }
                                    }
                                }
                            }

                            // Session label
                            OutlinedTextField(
                                value = timer.label,
                                onValueChange = onLabelChange,
                                enabled = !timer.isRunning,
                                label = { Text("সেশনের নাম") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GuardBlue,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                ),
                                modifier = Modifier.fillMaxWidth(),
                            )

                            // Strict mode switch
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "কঠোর ফোকাস মোড",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = "চলমান অবস্থায় সকল ব্লক করা অ্যাপ লক থাকবে",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(
                                    checked = timer.strictMode,
                                    onCheckedChange = onToggleStrictMode,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = GuardBlue,
                                    ),
                                )
                            }

                            // Action button
                            Button(
                                onClick = { if (timer.isRunning) onStopTimer() else onStartTimer() },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (timer.isRunning) GuardRed else GuardBlue,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(vertical = 14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("focus_start_stop_button"),
                            ) {
                                Icon(
                                    imageVector = if (timer.isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (timer.isRunning) "সেশন বন্ধ করুন" else "Focus Lock শুরু করুন",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }

                // Recent focus sessions
                if (uiState.focusSessions.isNotEmpty()) {
                    item {
                        Text(
                            text = "সাম্প্রতিক ফোকাস সেশন",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    items(
                        items = uiState.focusSessions.take(8),
                        key = { it.id },
                    ) { session ->
                        FocusSessionRow(session)
                    }
                }
            }
        }
    }
}

@Composable
private fun FocusSessionRow(session: FocusSessionEntity) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (session.wasCompleted) GuardGreenSoft else GuardBlueSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (session.wasCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.Timer,
                    contentDescription = null,
                    tint = if (session.wasCompleted) GuardGreen else GuardBlue,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (session.wasCompleted) "সম্পন্ন" else "শুরু হয়েছিল",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (session.wasCompleted) GuardGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = formatDurationBengali(session.durationMinutes),
                style = MaterialTheme.typography.labelLarge,
                color = GuardBlue,
            )
        }
    }
}
