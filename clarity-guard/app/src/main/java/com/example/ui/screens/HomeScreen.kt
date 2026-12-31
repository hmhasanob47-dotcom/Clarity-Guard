package com.example.ui.screens

import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.formatDurationBengali
import com.example.ui.ClarityGuardUiState
import com.example.ui.GuardDestination
import com.example.ui.components.ClarityBrandShield
import com.example.ui.components.SystemProtectionStatusCard
import com.example.ui.theme.GuardAmber
import com.example.ui.theme.GuardAmberSoft
import com.example.ui.theme.GuardBlue
import com.example.ui.theme.GuardBlueBright
import com.example.ui.theme.GuardBlueSoft
import com.example.ui.theme.GuardGreen
import com.example.ui.theme.GuardGreenSoft
import com.example.ui.theme.GuardOrange
import com.example.ui.theme.GuardOrangeEnd
import com.example.ui.theme.GuardRed
import com.example.ui.theme.GuardRedSoft

@Composable
fun HomeScreen(
    uiState: ClarityGuardUiState,
    onNavigate: (GuardDestination) -> Unit,
    onRefreshBlocklist: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onToggleVpn: () -> Unit,
    onToggleDeviceAdmin: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    var showCommunityDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 6.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Brand Header matching Screenshot 5
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ClarityBrandShield(size = 42.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    IconButton(
                        onClick = { onNavigate(GuardDestination.ProtectionSettings) },
                        modifier = Modifier
                            .testTag("home_settings_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.cd_settings),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            // Hero Status Card matching Screenshot 5
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = GuardBlue.copy(alpha = 0.1f),
                            spotColor = GuardBlue.copy(alpha = 0.14f),
                        )
                        .animateContentSize(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        // Top tagline + LIVE badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = stringResource(R.string.home_live_tagline),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(GuardGreen),
                                )
                                Text(
                                    text = stringResource(R.string.home_live_badge),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp,
                                    ),
                                    color = GuardGreen,
                                )
                            }
                        }

                        // Headline with dynamic blocked site count
                        val headline = buildAnnotatedString {
                            append("আপনার ব্রাউজিং এখন আরও নিরাপদ – ")
                            withStyle(
                                SpanStyle(
                                    color = GuardBlue,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            ) {
                                append("${uiState.preferences.blockedSitesCount}")
                            }
                            append(" টি ক্ষতিকর সাইট ব্লক করা হয়েছে")
                        }
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                modifier = Modifier
                                    .padding(top = 3.dp)
                                    .size(20.dp),
                            )
                            Text(
                                text = headline,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 18.sp,
                                    lineHeight = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        // Action buttons row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Button(
                                onClick = { showCommunityDialog = true },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GuardBlue,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1.25f)
                                    .testTag("home_join_group_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.home_join_group),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(GuardOrange, GuardOrangeEnd)
                                        )
                                    )
                                    .clickable(enabled = !uiState.isRefreshingList) {
                                        onRefreshBlocklist()
                                    }
                                    .testTag("home_update_button")
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (uiState.isRefreshingList) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(16.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFFDCFCE7),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Text(
                                        text = if (uiState.isRefreshingList) "Updating" else stringResource(R.string.home_updated),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Real App & Website Blocking Service Status Card
            item {
                SystemProtectionStatusCard(
                    isAccessibilityEnabled = uiState.isAccessibilityEnabled,
                    isVpnRunning = uiState.isVpnRunning,
                    isDeviceAdminActive = uiState.isDeviceAdminActive,
                    blockedEventCount = uiState.blockedEventCount,
                    onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                    onToggleVpn = onToggleVpn,
                    onToggleDeviceAdmin = onToggleDeviceAdmin,
                )
            }

            // Section Title: ফ্রি ফিচারসমূহ
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(22.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(GuardBlueBright),
                    )
                    Text(
                        text = stringResource(R.string.home_free_features),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    HorizontalDivider(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 6.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.8f),
                    )
                }
            }

            // 2x2 Feature Card Grid matching Screenshot 5
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        HomeFeatureCard(
                            title = stringResource(R.string.feature_one_time_title),
                            subtitle = stringResource(R.string.feature_one_time_sub),
                            badgeColor = GuardRedSoft,
                            icon = Icons.Rounded.Block,
                            iconTint = GuardRed,
                            testTag = "feature_one_time_block",
                            onClick = { onNavigate(GuardDestination.AppBlock) },
                            modifier = Modifier.weight(1f),
                        )
                        HomeFeatureCard(
                            title = stringResource(R.string.feature_schedule_title),
                            subtitle = stringResource(R.string.feature_schedule_sub),
                            badgeColor = GuardRedSoft,
                            icon = Icons.Rounded.Alarm,
                            iconTint = GuardRed,
                            testTag = "feature_schedule_block",
                            onClick = { onNavigate(GuardDestination.ScheduleBlock) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        HomeFeatureCard(
                            title = stringResource(R.string.feature_activity_title),
                            subtitle = stringResource(R.string.feature_activity_sub),
                            badgeColor = GuardGreenSoft,
                            icon = Icons.Rounded.Assessment,
                            iconTint = GuardGreen,
                            testTag = "feature_activity_dashboard",
                            onClick = { onNavigate(GuardDestination.ScreenTime) },
                            modifier = Modifier.weight(1f),
                        )
                        HomeFeatureCard(
                            title = stringResource(R.string.feature_focus_title),
                            subtitle = stringResource(R.string.feature_focus_sub),
                            badgeColor = GuardAmberSoft,
                            icon = Icons.Rounded.Lock,
                            iconTint = GuardAmber,
                            subtitleColor = GuardRed,
                            testTag = "feature_focus_lock",
                            onClick = { onNavigate(GuardDestination.FocusLock) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Quick Protection Summary Card linking straight to Protection Settings
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onNavigate(GuardDestination.ProtectionSettings) }
                        .testTag("home_protection_banner"),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(GuardBlue),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "স্মার্ট সুরক্ষা সেটিংস",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = "${uiState.activeProtectionCount} টি সুরক্ষা চালু • ${uiState.blockedAppsCount} টি অ্যাপ ব্লকড • আজ ${formatDurationBengali(uiState.totalUsedMinutesToday)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                            contentDescription = null,
                            tint = GuardBlue,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }

    if (showCommunityDialog) {
        AlertDialog(
            onDismissRequest = { showCommunityDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(GuardBlueSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Groups,
                        contentDescription = null,
                        tint = GuardBlue,
                    )
                }
            },
            title = {
                Text(
                    text = "Clarity Guard কমিউনিটি",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "প্রতিদিন ফোকাসড থাকার টিপস, ডিজিটাল ডিটক্স চ্যালেঞ্জ এবং নিরাপদ ইন্টারনেট ব্যবহারের গাইডলাইন পেতে আমাদের কমিউনিটির সাথে যুক্ত থাকুন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GuardGreenSoft,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                tint = GuardGreen,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "সর্বশেষ আপডেট: ${uiState.preferences.blockedSitesCount}+ ক্ষতিকর সাইট ফিল্টার",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = GuardGreen,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showCommunityDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = GuardBlue),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text("ঠিক আছে")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showCommunityDialog = false
                        onNavigate(GuardDestination.Support)
                    },
                ) {
                    Text("Live Support")
                }
            },
        )
    }
}

@Composable
private fun HomeFeatureCard(
    title: String,
    subtitle: String,
    badgeColor: Color,
    icon: ImageVector,
    iconTint: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Surface(
        modifier = modifier
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = Color.Black.copy(alpha = 0.05f),
                spotColor = Color.Black.copy(alpha = 0.06f),
            )
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(26.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(badgeColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(26.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                    ),
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
