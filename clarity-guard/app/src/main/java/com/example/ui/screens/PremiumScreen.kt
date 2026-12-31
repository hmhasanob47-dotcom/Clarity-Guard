package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.ClarityGuardUiState
import com.example.ui.components.PinDialog
import com.example.ui.theme.GuardAmber
import com.example.ui.theme.GuardAmberSoft
import com.example.ui.theme.GuardBlue
import com.example.ui.theme.GuardBlueDark
import com.example.ui.theme.GuardGreen
import com.example.ui.theme.GuardGreenSoft
import com.example.ui.theme.GuardRed

@Composable
fun PremiumScreen(
    uiState: ClarityGuardUiState,
    onSetPin: (String) -> Unit,
    onVerifyPin: (String) -> Boolean,
    onRemovePin: () -> Unit,
    onTogglePremium: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    var showCreatePinDialog by remember { mutableStateOf(false) }
    var showRemovePinDialog by remember { mutableStateOf(false) }
    var pinError by remember { mutableStateOf<String?>(null) }

    val isPro = uiState.preferences.isPremiumUnlocked
    val hasPin = uiState.preferences.isPinEnabled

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
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Text(
                    text = "Clarity Guard Pro",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "PIN সুরক্ষা এবং উন্নত ফোকাস কন্ট্রোল",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            // Hero Pro Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(GuardBlueDark, GuardBlue)
                            )
                        )
                        .padding(20.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(GuardAmberSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = GuardAmber,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = if (isPro) "Pro সুরক্ষা সক্রিয়" else "উন্নত সুরক্ষা আনলক করুন",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                )
                                Text(
                                    text = if (isPro) "সকল ফিচার ব্যবহারের জন্য প্রস্তুত" else "বিকাশ ও ফোকাসড জীবনের জন্য",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                            }
                        }

                        ProFeatureBullet("অ্যাপ স্ক্রিন টাইম পরিবর্তনে ৪–৬ সংখ্যার PIN লক")
                        ProFeatureBullet("সীমাহীন কাস্টম প্যাকেজ ও রুটিন ব্লক")
                        ProFeatureBullet("Reels, Shorts ও Telegram গ্রুপ প্রটেকশন")
                        ProFeatureBullet("গভীর মনোযোগের জন্য কঠোর Focus Lock")

                        Spacer(Modifier.height(2.dp))
                        Button(
                            onClick = onTogglePremium,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPro) GuardGreen else Color(0xFFFACC15),
                                contentColor = if (isPro) Color.White else GuardBlueDark,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("premium_toggle_button"),
                        ) {
                            Text(
                                text = if (isPro) "✓ Pro সক্রিয় আছে" else "Pro ডেমো চালু করুন",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }

            // PIN Security Vault Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(if (hasPin) GuardGreenSoft else GuardAmberSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (hasPin) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                    contentDescription = null,
                                    tint = if (hasPin) GuardGreen else GuardAmber,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "PIN সুরক্ষা ভল্ট",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                )
                                Text(
                                    text = if (hasPin) "সুরক্ষা PIN চালু আছে (স্ক্রিন টাইম লকড)" else "কোনো PIN সেট করা নেই",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (hasPin) GuardGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        Text(
                            text = "PIN সেট করলে অ্যাপ স্ক্রিন টাইমের দৈনিক সীমা পরিবর্তন বা বন্ধ করতে PIN যাচাই করতে হবে। PIN নিরাপদভাবে এনক্রিপ্ট করে আপনার ডিভাইসে সংরক্ষিত থাকে।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { showCreatePinDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GuardBlue),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("vault_set_pin_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (hasPin) "PIN পরিবর্তন" else "PIN সেট করুন")
                            }
                            if (hasPin) {
                                OutlinedButton(
                                    onClick = {
                                        pinError = null
                                        showRemovePinDialog = true
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, GuardRed),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GuardRed),
                                    modifier = Modifier.testTag("vault_remove_pin_button"),
                                ) {
                                    Text("সরান")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreatePinDialog) {
        PinDialog(
            title = "নতুন PIN সেট করুন",
            description = "স্ক্রিন টাইম সীমা সুরক্ষিত রাখতে ৪ থেকে ৬ সংখ্যার একটি PIN দিন।",
            confirmLabel = "PIN সংরক্ষণ",
            onDismiss = { showCreatePinDialog = false },
            onConfirm = { newPin ->
                onSetPin(newPin)
                showCreatePinDialog = false
            },
        )
    }

    if (showRemovePinDialog) {
        PinDialog(
            title = "PIN সরানোর আগে যাচাই করুন",
            description = "সুরক্ষা PIN বন্ধ করতে বর্তমান PIN লিখুন।",
            confirmLabel = "PIN সরান",
            errorMessage = pinError,
            onDismiss = {
                showRemovePinDialog = false
                pinError = null
            },
            onConfirm = { entered ->
                if (onVerifyPin(entered)) {
                    onRemovePin()
                    showRemovePinDialog = false
                    pinError = null
                } else {
                    pinError = "ভুল PIN! অনুগ্রহ করে আবার চেষ্টা করুন।"
                }
            },
        )
    }
}

@Composable
private fun ProFeatureBullet(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = Color(0xFF86EFAC),
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.94f),
        )
    }
}
