package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.VpnLock
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GuardAmber
import com.example.ui.theme.GuardAmberSoft
import com.example.ui.theme.GuardBlue
import com.example.ui.theme.GuardGreen
import com.example.ui.theme.GuardGreenSoft
import com.example.ui.theme.GuardRed

@Composable
fun SystemProtectionStatusCard(
    isAccessibilityEnabled: Boolean,
    isVpnRunning: Boolean,
    isDeviceAdminActive: Boolean,
    blockedEventCount: Int,
    onOpenAccessibilitySettings: () -> Unit,
    onToggleVpn: () -> Unit,
    onToggleDeviceAdmin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val allActive = isAccessibilityEnabled && isVpnRunning && isDeviceAdminActive
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = if (allActive) GuardGreenSoft.copy(alpha = 0.7f) else GuardAmberSoft.copy(alpha = 0.55f),
        border = BorderStroke(
            1.dp,
            if (allActive) GuardGreen.copy(alpha = 0.35f) else GuardAmber.copy(alpha = 0.4f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (allActive) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = if (allActive) GuardGreen else GuardAmber,
                    modifier = Modifier.size(20.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (allActive) {
                            "পূর্ণ সুরক্ষা ও আনইনস্টল ব্লক সক্রিয়"
                        } else {
                            "ব্লকিং ও আনইনস্টল প্রটেকশন চালু করুন"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (allActive) GuardGreen else MaterialTheme.colorScheme.onSurface,
                    )
                    if (blockedEventCount > 0) {
                        Text(
                            text = "এই সেশনে $blockedEventCount বার ব্লক করা হয়েছে",
                            style = MaterialTheme.typography.bodySmall,
                            color = GuardGreen,
                        )
                    }
                }
            }

            ServicePermissionRow(
                icon = Icons.Rounded.AdminPanelSettings,
                title = "আনইনস্টল ব্লক (Device Admin)",
                subtitle = if (isDeviceAdminActive) "চালু আছে – এই অ্যাপটি আনইনস্টল করা যাবে না" else "বন্ধ আছে – চালু করলে কেউ আনইনস্টল করতে পারবে না",
                enabled = isDeviceAdminActive,
                buttonLabel = if (isDeviceAdminActive) "লকড" else "চালু করুন",
                testTag = "toggle_device_admin_button",
                onClick = onToggleDeviceAdmin,
            )

            ServicePermissionRow(
                icon = Icons.Rounded.AccessibilityNew,
                title = "অ্যাপ ও URL ব্লকার (Accessibility)",
                subtitle = if (isAccessibilityEnabled) "চালু আছে – অ্যাপ, Reels ও আনইনস্টল স্ক্রিন ব্লক হবে" else "বন্ধ আছে – চালু না করলে অ্যাপ ব্লক হবে না",
                enabled = isAccessibilityEnabled,
                buttonLabel = if (isAccessibilityEnabled) "চালু" else "চালু করুন",
                testTag = "enable_accessibility_button",
                onClick = onOpenAccessibilitySettings,
            )

            ServicePermissionRow(
                icon = Icons.Rounded.VpnLock,
                title = "ওয়েবসাইট DNS শিল্ড (Local VPN)",
                subtitle = if (isVpnRunning) "চালু আছে – ক্ষতিকর ওয়েবসাইট ব্লক হবে" else "বন্ধ আছে – চালু না করলে ওয়েবসাইট ব্লক হবে না",
                enabled = isVpnRunning,
                buttonLabel = if (isVpnRunning) "বন্ধ করুন" else "চালু করুন",
                testTag = "toggle_vpn_shield_button",
                onClick = onToggleVpn,
            )
        }
    }
}

@Composable
private fun ServicePermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    enabled: Boolean,
    buttonLabel: String,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (enabled) GuardGreenSoft else GuardRed.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) GuardGreen else GuardRed,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (enabled) GuardGreen else GuardBlue,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag(testTag),
            ) {
                Text(
                    text = buttonLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
            }
        }
    }
}
