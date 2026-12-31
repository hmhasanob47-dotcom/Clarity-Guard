package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import com.example.data.ProtectionSettingEntity
import com.example.ui.ClarityGuardUiState
import com.example.ui.components.ClaritySecondaryTopBar
import com.example.ui.components.PinDialog
import com.example.ui.components.SystemProtectionStatusCard
import com.example.ui.theme.GuardBlue

@Composable
fun ProtectionSettingsScreen(
    uiState: ClarityGuardUiState,
    pinUnlockedForSession: Boolean,
    onToggleSetting: (String, Boolean) -> Unit,
    onVerifyPin: (String) -> Boolean,
    onOpenAccessibilitySettings: () -> Unit,
    onToggleVpn: () -> Unit,
    onToggleDeviceAdmin: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    BackHandler(onBack = onBack)

    var pendingPinAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var pinError by remember { mutableStateOf<String?>(null) }

    val requiresPin = uiState.preferences.isPinEnabled && !pinUnlockedForSession

    fun runIfUnlocked(action: () -> Unit) {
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
                title = stringResource(R.string.protection_title),
                subtitle = stringResource(R.string.protection_subtitle),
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    SystemProtectionStatusCard(
                        isAccessibilityEnabled = uiState.isAccessibilityEnabled,
                        isVpnRunning = uiState.isVpnRunning,
                        isDeviceAdminActive = uiState.isDeviceAdminActive,
                        blockedEventCount = uiState.blockedEventCount,
                        onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                        onToggleVpn = onToggleVpn,
                        onToggleDeviceAdmin = {
                            if (uiState.isDeviceAdminActive) {
                                runIfUnlocked(onToggleDeviceAdmin)
                            } else {
                                onToggleDeviceAdmin()
                            }
                        },
                    )
                }

                items(
                    items = uiState.protectionSettings,
                    key = { it.settingKey },
                ) { setting ->
                    ProtectionSettingCard(
                        setting = setting,
                        onToggle = { enabled ->
                            if (!enabled && setting.settingKey == "app_protection") {
                                runIfUnlocked { onToggleSetting(setting.settingKey, false) }
                            } else {
                                onToggleSetting(setting.settingKey, enabled)
                            }
                        },
                    )
                }
            }
        }
    }

    pendingPinAction?.let { action ->
        PinDialog(
            title = "সুরক্ষা PIN লিখুন",
            description = "App সুরক্ষা বা আনইনস্টল ব্লক বন্ধ করতে আপনার PIN যাচাই করুন।",
            confirmLabel = "নিশ্চিত করুন",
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
                    pinError = "ভুল PIN! আবার চেষ্টা করুন।"
                }
            },
        )
    }
}

@Composable
private fun ProtectionSettingCard(
    setting: ProtectionSettingEntity,
    onToggle: (Boolean) -> Unit,
) {
    val isCircular = setting.iconKey != "lock" && setting.iconKey != "chat"
    val badgeShape = if (isCircular) CircleShape else RoundedCornerShape(14.dp)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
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
                    .size(48.dp)
                    .clip(badgeShape)
                    .background(Color(setting.iconBgHex)),
                contentAlignment = Alignment.Center,
            ) {
                when (setting.iconKey) {
                    "shield" -> Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = Color(setting.iconTintHex),
                        modifier = Modifier.size(25.dp),
                    )
                    "globe" -> Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = Color(setting.iconTintHex),
                        modifier = Modifier.size(25.dp),
                    )
                    "lock" -> Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = Color(setting.iconTintHex),
                        modifier = Modifier.size(24.dp),
                    )
                    "chat" -> Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = Color(setting.iconTintHex),
                        modifier = Modifier.size(24.dp),
                    )
                    "facebook" -> Text(
                        text = "f",
                        color = Color(setting.iconTintHex),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                    )
                    "instagram" -> Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = Color(setting.iconTintHex),
                        modifier = Modifier.size(24.dp),
                    )
                    "youtube" -> Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color(setting.iconTintHex),
                        modifier = Modifier.size(28.dp),
                    )
                    else -> Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = Color(setting.iconTintHex),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = setting.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = setting.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Switch(
                checked = setting.isEnabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = GuardBlue,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = MaterialTheme.colorScheme.outline,
                    uncheckedBorderColor = Color.Transparent,
                ),
                modifier = Modifier.testTag("protection_switch_${setting.settingKey}"),
            )
        }
    }
}
