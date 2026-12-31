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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.blocking.BlockRuleEngine
import com.example.data.BlockedDomainEntity
import com.example.data.ManagedAppEntity
import com.example.ui.ClarityGuardUiState
import com.example.ui.components.AppIconBadge
import com.example.ui.components.ClaritySecondaryTopBar
import com.example.ui.components.SystemProtectionStatusCard
import com.example.ui.theme.GuardAmber
import com.example.ui.theme.GuardBlue
import com.example.ui.theme.GuardBlueSoft
import com.example.ui.theme.GuardGreen
import com.example.ui.theme.GuardGreenSoft
import com.example.ui.theme.GuardRed
import com.example.ui.theme.GuardRedSoft

@Composable
fun AppBlockScreen(
    uiState: ClarityGuardUiState,
    onToggleBlocked: (String, String, Boolean) -> Unit,
    onAddCustomPackage: (String, () -> Unit) -> Unit,
    onDeleteCustomApp: (String, String) -> Unit,
    onAddBlockedDomain: (String, () -> Unit) -> Unit,
    onToggleDomainEnabled: (String, Boolean) -> Unit,
    onDeleteDomain: (String) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onToggleVpn: () -> Unit,
    onToggleDeviceAdmin: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = App Block, 1 = Website Block
    var packageInput by remember { mutableStateOf("") }
    var domainInput by remember { mutableStateOf("") }
    var showGuideDialog by remember { mutableStateOf(false) }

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
                title = if (selectedTab == 0) stringResource(R.string.app_block_title) else "Website Block",
                subtitle = if (selectedTab == 0) stringResource(R.string.app_block_subtitle) else "নির্বাচিত ওয়েবসাইট ও ডোমেইন সব ব্রাউজারে ব্লক থাকবে",
                titleColor = GuardRed,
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Live Protection Services Card (Accessibility + Local VPN DNS)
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

                // Segmented Tab Switch: App Block | Website Block
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            BlockTabButton(
                                label = stringResource(R.string.app_block_tab),
                                selected = selectedTab == 0,
                                testTag = "tab_app_block",
                                onClick = { selectedTab = 0 },
                                modifier = Modifier.weight(1f),
                            )
                            BlockTabButton(
                                label = stringResource(R.string.website_block_tab),
                                selected = selectedTab == 1,
                                testTag = "tab_website_block",
                                onClick = { selectedTab = 1 },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                if (selectedTab == 0) {
                    // APP BLOCK TAB
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = GuardAmber,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.app_block_custom_heading),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = stringResource(R.string.app_block_guide_prompt),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Medium,
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(
                                        onClick = { showGuideDialog = true },
                                        modifier = Modifier.testTag("app_block_guide_button"),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(GuardBlueSoft),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PlayArrow,
                                                contentDescription = stringResource(R.string.cd_watch_guide),
                                                tint = GuardBlue,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                    }
                                }

                                OutlinedTextField(
                                    value = packageInput,
                                    onValueChange = { packageInput = it },
                                    placeholder = {
                                        Text(
                                            text = stringResource(R.string.app_block_package_hint),
                                            style = MaterialTheme.typography.bodyMedium,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Inventory2,
                                            contentDescription = null,
                                            tint = Color(0xFFB45309),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = GuardBlue,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("custom_package_input"),
                                )

                                Button(
                                    onClick = {
                                        onAddCustomPackage(packageInput) {
                                            packageInput = ""
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GuardRed,
                                        contentColor = Color.White,
                                    ),
                                    contentPadding = PaddingValues(vertical = 14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("add_custom_package_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = Color(0xFFFDE047),
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.app_block_add_button),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = GuardAmber,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.app_block_known_heading),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GuardRed,
                            )
                        }
                    }

                    items(
                        items = uiState.apps,
                        key = { it.packageName },
                    ) { app ->
                        AppBlockRow(
                            app = app,
                            onToggle = { blocked -> onToggleBlocked(app.packageName, app.appName, blocked) },
                            onDelete = if (app.isCustom) {
                                { onDeleteCustomApp(app.packageName, app.appName) }
                            } else {
                                null
                            },
                        )
                    }
                } else {
                    // WEBSITE BLOCK TAB
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = "কাস্টম ওয়েবসাইট ব্লক করুন",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                )
                                Text(
                                    text = "যেকোনো ওয়েবসাইট ডোমেইন লিখুন (যেমন: facebook.com, example.com)। DNS শিল্ড ও ব্রাউজার URL ব্লকার উভয়ই এটি সাথে সাথে ব্লক করবে।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                OutlinedTextField(
                                    value = domainInput,
                                    onValueChange = { domainInput = it },
                                    placeholder = { Text("উদাহরণ: example.com বা youtube.com") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Language,
                                            contentDescription = null,
                                            tint = GuardBlue,
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = GuardBlue,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("custom_domain_input"),
                                )
                                Button(
                                    onClick = {
                                        onAddBlockedDomain(domainInput) {
                                            domainInput = ""
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = GuardRed,
                                        contentColor = Color.White,
                                    ),
                                    contentPadding = PaddingValues(vertical = 14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("add_custom_domain_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "ওয়েবসাইট ব্লকলিস্টে যোগ করুন",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    )
                                }
                            }
                        }
                    }

                    // Built-in harmful site protection banner
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = GuardGreenSoft.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, GuardGreen.copy(alpha = 0.3f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(GuardGreen),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "বিল্ট-ইন ক্ষতিকর সাইট ফিল্টার",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = GuardGreen,
                                    )
                                    Text(
                                        text = "${BlockRuleEngine.builtInAdultDomains.size} টি প্রধান অ্যাডাল্ট/জুয়া ডোমেইন ও ${BlockRuleEngine.builtInBlockedKeywords.size} টি কিওয়ার্ড স্বয়ংক্রিয়ভাবে ব্লকড",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.blockedDomains.isEmpty()) {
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
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(34.dp),
                                    )
                                    Text(
                                        text = "এখনো কোনো কাস্টম ওয়েবসাইট যোগ করা হয়নি",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                    Text(
                                        text = "উপরের বক্সে example.com বা facebook.com লিখে ব্লক করুন।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    } else {
                        items(
                            items = uiState.blockedDomains,
                            key = { it.domain },
                        ) { entry ->
                            BlockedDomainRow(
                                entry = entry,
                                onToggle = { enabled -> onToggleDomainEnabled(entry.domain, enabled) },
                                onDelete = { onDeleteDomain(entry.domain) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGuideDialog) {
        AlertDialog(
            onDismissRequest = { showGuideDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "প্যাকেজ নাম খোঁজার নিয়ম",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "১. Google Play Store এ গিয়ে যে অ্যাপটি ব্লক করতে চান সেটি খুলুন।",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "২. Share থেকে লিংক কপি করুন (যেমন: ...details?id=com.example.app)।",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "৩. id= এর পরের অংশটুকু (com.example.app) কপি করে উপরের বক্সে বসিয়ে ব্লকলিস্টে যোগ করুন।",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "৪. মনে রাখবেন, ব্লকিং কার্যকর করতে অবশ্যই উপরে থাকা Accessibility ও Local VPN সেবা চালু করতে হবে।",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = GuardBlue,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showGuideDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = GuardBlue),
                ) {
                    Text("বুঝেছি")
                }
            },
        )
    }
}

@Composable
private fun BlockTabButton(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp,
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) GuardRed else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BlockedDomainRow(
    entry: BlockedDomainEntity,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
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
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GuardRedSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Public,
                    contentDescription = null,
                    tint = GuardRed,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.domain,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (entry.isEnabled) "DNS ও ব্রাউজার ব্লক চালু" else "সাময়িক বন্ধ",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (entry.isEnabled) GuardRed else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "ডোমেইন সরান",
                    tint = GuardRed,
                )
            }
            Switch(
                checked = entry.isEnabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = GuardRed,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                    uncheckedBorderColor = Color.Transparent,
                ),
            )
        }
    }
}

@Composable
private fun AppBlockRow(
    app: ManagedAppEntity,
    onToggle: (Boolean) -> Unit,
    onDelete: (() -> Unit)?,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(54.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Smartphone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = app.category,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            AppIconBadge(
                iconKey = app.iconKey,
                accentHex = app.accentHex,
                size = 44.dp,
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (onDelete != null) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_custom_${app.packageName}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_remove_app),
                        tint = GuardRed,
                    )
                }
            }

            Switch(
                checked = app.isBlocked,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = GuardRed,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                    uncheckedBorderColor = Color.Transparent,
                ),
                modifier = Modifier.testTag("block_switch_${app.packageName}"),
            )
        }
    }
}
