package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RemoveCircle
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ManagedAppEntity
import com.example.data.formatTime12Hour
import com.example.ui.ClarityGuardUiState
import com.example.ui.components.AppIconBadge
import com.example.ui.components.ClaritySecondaryTopBar
import com.example.ui.theme.GuardBlue
import com.example.ui.theme.GuardBlueDark
import com.example.ui.theme.GuardBlueSoft
import com.example.ui.theme.GuardGreen
import com.example.ui.theme.GuardGreenSoft
import com.example.ui.theme.GuardRed
import com.example.ui.theme.GuardRedSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleBlockScreen(
    uiState: ClarityGuardUiState,
    onUpdateTimes: (Int, Int, Int, Int) -> Unit,
    onToggleAppScheduled: (String, String, Boolean) -> Unit,
    onBlockNow: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    BackHandler(onBack = onBack)

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var showAppPickerDialog by remember { mutableStateOf(false) }

    val schedule = uiState.schedule
    val startLabel = formatTime12Hour(schedule.startHour, schedule.startMinute)
    val endLabel = formatTime12Hour(schedule.endHour, schedule.endMinute)
    val scheduledApps = uiState.scheduledApps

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
                title = stringResource(R.string.schedule_title),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = GuardBlue,
                        modifier = Modifier.size(26.dp),
                    )
                },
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    SectionLabel(stringResource(R.string.schedule_block_window))
                }

                // Start Time card
                item {
                    ScheduleTimeCard(
                        label = stringResource(R.string.schedule_start_time),
                        timeText = startLabel,
                        isStart = true,
                        testTag = "schedule_start_time_card",
                        onClick = { showStartPicker = true },
                    )
                }

                // End Time card
                item {
                    ScheduleTimeCard(
                        label = stringResource(R.string.schedule_end_time),
                        timeText = endLabel,
                        isStart = false,
                        testTag = "schedule_end_time_card",
                        onClick = { showEndPicker = true },
                    )
                }

                // Window summary card matching Screenshot 2
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(GuardRedSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Alarm,
                                    contentDescription = null,
                                    tint = GuardRed,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TimeStatusChip(dotColor = GuardGreen, text = startLabel)
                                    TimeStatusChip(dotColor = GuardRed, text = endLabel)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    TimeSummaryInline(dotColor = GuardGreen, label = "Start: $startLabel")
                                    TimeSummaryInline(dotColor = GuardRed, label = "End: $endLabel")
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    SectionLabel(stringResource(R.string.schedule_app_selection))
                }

                // Two action cards side-by-side matching Screenshot 2
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(GuardBlueSoft),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Smartphone,
                                        contentDescription = null,
                                        tint = GuardBlueDark,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.schedule_choose_apps),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Button(
                                    onClick = { showAppPickerDialog = true },
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = GuardBlue),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("schedule_select_apps_button"),
                                ) {
                                    Text(
                                        text = stringResource(R.string.schedule_select_apps),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(GuardRedSoft),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Block,
                                        contentDescription = null,
                                        tint = GuardRed,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.schedule_block_now),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp,
                                    ),
                                    color = GuardRed,
                                )
                                Button(
                                    onClick = onBlockNow,
                                    shape = RoundedCornerShape(50),
                                    colors = ButtonDefaults.buttonColors(containerColor = GuardRed),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("schedule_block_now_button"),
                                ) {
                                    Text(
                                        text = stringResource(R.string.schedule_block_apps),
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    SectionLabel("${stringResource(R.string.schedule_blocked_apps)} (${scheduledApps.size})")
                }

                if (scheduledApps.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Smartphone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(34.dp),
                                )
                                Text(
                                    text = "কোনো অ্যাপ নির্বাচিত নেই",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "উপরের Select Apps বাটনে ট্যাপ করে অ্যাপ যোগ করুন।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = scheduledApps,
                        key = { it.packageName },
                    ) { app ->
                        ScheduledAppRow(
                            app = app,
                            onRemove = { onToggleAppScheduled(app.packageName, app.appName, false) },
                        )
                    }
                }
            }
        }
    }

    if (showStartPicker) {
        val state = rememberTimePickerState(
            initialHour = schedule.startHour,
            initialMinute = schedule.startMinute,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showStartPicker = false },
            title = { Text("Start Time নির্বাচন করুন") },
            text = { TimePicker(state = state) },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateTimes(state.hour, state.minute, schedule.endHour, schedule.endMinute)
                        showStartPicker = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GuardBlue),
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartPicker = false }) { Text("বাতিল") }
            },
        )
    }

    if (showEndPicker) {
        val state = rememberTimePickerState(
            initialHour = schedule.endHour,
            initialMinute = schedule.endMinute,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showEndPicker = false },
            title = { Text("End Time নির্বাচন করুন") },
            text = { TimePicker(state = state) },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateTimes(schedule.startHour, schedule.startMinute, state.hour, state.minute)
                        showEndPicker = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GuardBlue),
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndPicker = false }) { Text("বাতিল") }
            },
        )
    }

    if (showAppPickerDialog) {
        AlertDialog(
            onDismissRequest = { showAppPickerDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "সময়সূচির জন্য অ্যাপ নির্বাচন",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(uiState.apps, key = { it.packageName }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onToggleAppScheduled(app.packageName, app.appName, !app.isScheduled)
                                }
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            AppIconBadge(
                                iconKey = app.iconKey,
                                accentHex = app.accentHex,
                                size = 36.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.appName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = app.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Checkbox(
                                checked = app.isScheduled,
                                onCheckedChange = { checked ->
                                    onToggleAppScheduled(app.packageName, app.appName, checked)
                                },
                                colors = CheckboxDefaults.colors(checkedColor = GuardBlue),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAppPickerDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = GuardBlue),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("সম্পন্ন")
                }
            },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.1.sp,
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun ScheduleTimeCard(
    label: String,
    timeText: String,
    isStart: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isStart) GuardBlueSoft else GuardRedSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isStart) Icons.Rounded.PlayArrow else Icons.Rounded.Stop,
                    contentDescription = null,
                    tint = if (isStart) GuardBlue else GuardRed,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp,
                    ),
                    color = if (isStart) GuardBlue else GuardRed,
                )
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                contentDescription = null,
                tint = if (isStart) GuardBlue else GuardRed,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun TimeStatusChip(dotColor: Color, text: String) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun TimeSummaryInline(dotColor: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun ScheduledAppRow(
    app: ManagedAppEntity,
    onRemove: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.75f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppIconBadge(
                iconKey = app.iconKey,
                accentHex = app.accentHex,
                size = 42.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (app.isBlocked) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = GuardGreenSoft,
                        modifier = Modifier.padding(top = 2.dp),
                    ) {
                        Text(
                            text = "ব্লকড",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = GuardGreen,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.testTag("schedule_remove_${app.packageName}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.RemoveCircle,
                    contentDescription = stringResource(R.string.cd_remove_app),
                    tint = GuardRed,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}
