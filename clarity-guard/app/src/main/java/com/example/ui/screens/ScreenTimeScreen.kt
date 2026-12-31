package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ManagedAppEntity
import com.example.data.formatDurationBengali
import com.example.data.formatDurationFullBengali
import com.example.ui.ClarityGuardUiState
import com.example.ui.components.AppIconBadge
import com.example.ui.components.ClaritySecondaryTopBar
import com.example.ui.components.PinDialog
import com.example.ui.theme.GuardAmber
import com.example.ui.theme.GuardAmberSoft
import com.example.ui.theme.GuardBlue
import com.example.ui.theme.GuardBlueSoft
import com.example.ui.theme.GuardRed
import com.example.ui.theme.GuardRedSoft
import com.example.ui.theme.GuardTrackDark
import kotlin.math.roundToInt

@Composable
fun ScreenTimeScreen(
    uiState: ClarityGuardUiState,
    pinUnlockedForSession: Boolean,
    onSearchChange: (String) -> Unit,
    onToggleLimit: (String, String, Boolean) -> Unit,
    onUpdateLimit: (String, String, Int) -> Unit,
    onVerifyPin: (String) -> Boolean,
    onOpenPremiumForPin: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var editingApp by remember { mutableStateOf<ManagedAppEntity?>(null) }
    var pendingPinAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pinError by remember { mutableStateOf<String?>(null) }

    val filteredApps = remember(uiState.apps, uiState.searchQuery) {
        val q = uiState.searchQuery.trim()
        if (q.isEmpty()) uiState.apps
        else uiState.apps.filter {
            it.appName.contains(q, ignoreCase = true) ||
                it.packageName.contains(q, ignoreCase = true)
        }
    }

    val requiresPin = uiState.preferences.isPinEnabled && !pinUnlockedForSession

    fun runProtected(action: () -> Unit) {
        if (requiresPin) {
            pinError = null
            pendingPinAction = action
        } else {
            action()
        }
    }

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
                title = stringResource(R.string.screen_time_title),
                subtitle = stringResource(R.string.screen_time_subtitle),
                onBack = onBack,
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = contentPadding.calculateBottomPadding() + 28.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Search bar matching Screenshot 4
                item {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text(stringResource(R.string.screen_time_search_hint)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GuardBlue,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("screen_time_search_input"),
                    )
                }

                // PIN Notice Banner matching Screenshot 4
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                if (!uiState.preferences.isPinEnabled) {
                                    onOpenPremiumForPin()
                                } else {
                                    runProtected {}
                                }
                            }
                            .testTag("screen_time_pin_banner"),
                        shape = RoundedCornerShape(14.dp),
                        color = GuardAmberSoft.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, GuardAmber.copy(alpha = 0.28f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = GuardAmber,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (uiState.preferences.isPinEnabled) {
                                    if (pinUnlockedForSession) "PIN যাচাইকৃত – এখন সীমা পরিবর্তন করতে পারবেন"
                                    else stringResource(R.string.screen_time_pin_banner)
                                } else {
                                    "পেইড ইউজার – সময় পরিবর্তন বা বন্ধ করতে PIN সেট করুন"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = GuardRed,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Weekly summary card + UsageStats shortcut
                item {
                    TodayUsageSummaryCard(
                        totalMinutes = uiState.totalUsedMinutesToday,
                        topApps = uiState.apps.sortedByDescending { it.usedMinutesToday }.take(5),
                        hasUsagePermission = uiState.hasUsagePermission,
                        onOpenUsageSettings = {
                            runCatching {
                                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                            }
                        },
                    )
                }

                // App limit cards matching Screenshot 4
                items(
                    items = filteredApps,
                    key = { it.packageName },
                ) { app ->
                    AppTimeLimitCard(
                        app = app,
                        onToggle = { enabled ->
                            runProtected { onToggleLimit(app.packageName, app.appName, enabled) }
                        },
                        onEditLimit = {
                            runProtected { editingApp = app }
                        },
                    )
                }
            }
        }
    }

    editingApp?.let { app ->
        var sliderMinutes by remember(app.packageName) {
            mutableFloatStateOf(app.dailyLimitMinutes.toFloat())
        }
        AlertDialog(
            onDismissRequest = { editingApp = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "${app.appName} এর দৈনিক সীমা",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = formatDurationFullBengali(sliderMinutes.roundToInt()),
                        style = MaterialTheme.typography.headlineSmall,
                        color = GuardBlue,
                    )
                    Slider(
                        value = sliderMinutes,
                        onValueChange = { sliderMinutes = it },
                        valueRange = 5f..240f,
                        steps = 46,
                        colors = SliderDefaults.colors(
                            thumbColor = GuardBlue,
                            activeTrackColor = GuardBlue,
                        ),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(30, 45, 60, 120).forEach { preset ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { sliderMinutes = preset.toFloat() },
                                color = if (sliderMinutes.roundToInt() == preset) GuardBlue else GuardBlueSoft,
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text(
                                    text = formatDurationBengali(preset),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (sliderMinutes.roundToInt() == preset) Color.White else GuardBlue,
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateLimit(app.packageName, app.appName, sliderMinutes.roundToInt())
                        editingApp = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GuardBlue),
                ) {
                    Text("সংরক্ষণ")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingApp = null }) {
                    Text("বাতিল")
                }
            },
        )
    }

    pendingPinAction?.let { action ->
        PinDialog(
            title = "সুরক্ষা PIN লিখুন",
            description = "স্ক্রিন টাইম সীমা পরিবর্তন বা বন্ধ করতে আপনার PIN যাচাই করুন।",
            confirmLabel = "আনলক করুন",
            errorMessage = pinError,
            onDismiss = {
                pendingPinAction = null
                pinError = null
            },
            onConfirm = { entered ->
                if (onVerifyPin(entered)) {
                    pendingPinAction = null
                    pinError = null
                    action()
                } else {
                    pinError = "ভুল PIN! অনুগ্রহ করে আবার চেষ্টা করুন।"
                }
            },
        )
    }
}

@Composable
private fun TodayUsageSummaryCard(
    totalMinutes: Int,
    topApps: List<ManagedAppEntity>,
    hasUsagePermission: Boolean,
    onOpenUsageSettings: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "আজকের মোট ব্যবহার",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatDurationFullBengali(totalMinutes),
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                if (!hasUsagePermission) {
                    TextButton(
                        onClick = onOpenUsageSettings,
                        modifier = Modifier.testTag("grant_usage_access_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Usage Access")
                    }
                }
            }

            // Clean mini Canvas bar chart of top apps usage
            val maxMinutes = (topApps.maxOfOrNull { it.usedMinutesToday } ?: 1).coerceAtLeast(1)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
            ) {
                if (topApps.isEmpty()) return@Canvas
                val slotWidth = size.width / topApps.size
                val barWidth = slotWidth * 0.56f
                topApps.forEachIndexed { idx, app ->
                    val fraction = (app.usedMinutesToday.toFloat() / maxMinutes.toFloat()).coerceIn(0.08f, 1f)
                    val barHeight = size.height * fraction
                    val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                    val top = size.height - barHeight
                    drawRoundRect(
                        color = if (app.usedMinutesToday >= app.dailyLimitMinutes && app.isLimitEnabled) {
                            GuardRed
                        } else {
                            GuardBlue
                        },
                        topLeft = Offset(left, top),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(10f, 10f),
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
            ) {
                topApps.forEach { app ->
                    Text(
                        text = app.appName.take(7),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun AppTimeLimitCard(
    app: ManagedAppEntity,
    onToggle: (Boolean) -> Unit,
    onEditLimit: () -> Unit,
) {
    val limitReached = app.isLimitEnabled && app.usedMinutesToday >= app.dailyLimitMinutes
    val progress = (app.usedMinutesToday.toFloat() / app.dailyLimitMinutes.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (limitReached) GuardRed.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AppIconBadge(
                    iconKey = app.iconKey,
                    accentHex = app.accentHex,
                    size = 46.dp,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${formatDurationBengali(app.usedMinutesToday)} / ${formatDurationFullBengali(app.dailyLimitMinutes)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (limitReached) GuardRed else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (limitReached) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = GuardRedSoft,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RemoveCircleOutline,
                                contentDescription = null,
                                tint = GuardRed,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = stringResource(R.string.screen_time_limit_reached),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = GuardRed,
                            )
                        }
                    }
                }

                Switch(
                    checked = app.isLimitEnabled,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = GuardBlue,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = MaterialTheme.colorScheme.outline,
                        uncheckedBorderColor = Color.Transparent,
                    ),
                    modifier = Modifier.testTag("limit_switch_${app.packageName}"),
                )
            }

            // Progress bar matching Screenshot 4
            if (app.isLimitEnabled) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(GuardTrackDark),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(GuardRed),
                    )
                }

                // Editable limit pill matching Screenshot 4
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onEditLimit)
                        .testTag("limit_pill_${app.packageName}"),
                    shape = RoundedCornerShape(50),
                    color = GuardBlueSoft,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = GuardBlue,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = formatDurationFullBengali(app.dailyLimitMinutes),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = GuardBlue,
                        )
                    }
                }
            }
        }
    }
}
