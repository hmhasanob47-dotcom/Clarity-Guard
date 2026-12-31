package com.example

import android.Manifest
import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.blocking.ClarityDeviceAdminReceiver
import com.example.blocking.ClarityVpnService
import com.example.ui.ClarityGuardViewModel
import com.example.ui.GuardDestination
import com.example.ui.components.BottomNavTab
import com.example.ui.components.GuardBottomNavigationBar
import com.example.ui.components.PinDialog
import com.example.ui.screens.AppBlockScreen
import com.example.ui.screens.FocusLockScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PremiumScreen
import com.example.ui.screens.ProtectionSettingsScreen
import com.example.ui.screens.ScheduleBlockScreen
import com.example.ui.screens.ScreenTimeScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.theme.ClarityGuardTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClarityGuardTheme {
                ClarityGuardApp()
            }
        }
    }
}

@Composable
fun ClarityGuardApp(
    viewModel: ClarityGuardViewModel = viewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pinUnlockedForSession by viewModel.pinUnlockedForSession.collectAsStateWithLifecycle()
    var destination by remember { mutableStateOf<GuardDestination>(GuardDestination.Home) }
    val snackbarHostState = remember { SnackbarHostState() }
    var showAdminDisablePinDialog by remember { mutableStateOf(false) }
    var adminPinError by remember { mutableStateOf<String?>(null) }

    fun startVpnService() {
        val intent = Intent(context, ClarityVpnService::class.java).apply {
            action = ClarityVpnService.ACTION_START
        }
        ContextCompat.startForegroundService(context, intent)
        viewModel.showMessage("ওয়েবসাইট DNS শিল্ড (Local VPN) চালু হচ্ছে...")
    }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            startVpnService()
        } else {
            viewModel.showMessage("ওয়েবসাইট ব্লক করার জন্য VPN অনুমতি প্রয়োজন")
        }
    }

    val deviceAdminLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refreshSystemStatuses()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        val prepareIntent = VpnService.prepare(context)
        if (prepareIntent != null) {
            vpnPermissionLauncher.launch(prepareIntent)
        } else {
            startVpnService()
        }
    }

    fun toggleVpnShield() {
        if (uiState.isVpnRunning) {
            val stopIntent = Intent(context, ClarityVpnService::class.java).apply {
                action = ClarityVpnService.ACTION_STOP
            }
            context.startService(stopIntent)
            viewModel.showMessage("ওয়েবসাইট DNS শিল্ড বন্ধ করা হয়েছে")
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }
        val prepareIntent = VpnService.prepare(context)
        if (prepareIntent != null) {
            vpnPermissionLauncher.launch(prepareIntent)
        } else {
            startVpnService()
        }
    }

    fun toggleDeviceAdmin() {
        if (uiState.isDeviceAdminActive) {
            val appProtectionOn = uiState.protectionSettings
                .firstOrNull { it.settingKey == "app_protection" }?.isEnabled == true
            if (appProtectionOn) {
                viewModel.showMessage("আনইনস্টল ব্লক বন্ধ করতে আগে সুরক্ষা সেটিংস থেকে App সুরক্ষা বন্ধ করুন")
                return
            }
            if (uiState.preferences.isPinEnabled && !pinUnlockedForSession) {
                adminPinError = null
                showAdminDisablePinDialog = true
            } else {
                viewModel.deactivateDeviceAdmin()
            }
            return
        }

        val adminComponent = ComponentName(context, ClarityDeviceAdminReceiver::class.java)
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
            putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Clarity Guard কে অনিচ্ছাকৃত বা অননুমোদিত আনইনস্টল থেকে রক্ষা করতে এটি চালু করুন।",
            )
        }
        runCatching {
            deviceAdminLauncher.launch(intent)
        }.onFailure {
            viewModel.showMessage("এই ডিভাইসে Device Admin সেটিংস খোলা যায়নি")
        }
    }

    fun openAccessibilitySettings() {
        runCatching {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            viewModel.showMessage("Accessibility থেকে Clarity Guard চালু করুন")
        }
    }

    // Refresh Device Admin, Accessibility, Usage Access, and stats whenever user returns from Settings
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshSystemStatuses()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val currentBottomTab = when (destination) {
        GuardDestination.Home -> BottomNavTab.HOME
        GuardDestination.Support -> BottomNavTab.SUPPORT
        GuardDestination.Premium -> BottomNavTab.PREMIUM
        else -> null
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (currentBottomTab != null) {
                GuardBottomNavigationBar(
                    selectedTab = currentBottomTab,
                    onSelectTab = { tab ->
                        destination = when (tab) {
                            BottomNavTab.HOME -> GuardDestination.Home
                            BottomNavTab.SUPPORT -> GuardDestination.Support
                            BottomNavTab.PREMIUM -> GuardDestination.Premium
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = destination,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "clarity_guard_nav",
            modifier = Modifier.fillMaxSize(),
        ) { screen ->
            when (screen) {
                GuardDestination.Home -> HomeScreen(
                    uiState = uiState,
                    onNavigate = { destination = it },
                    onRefreshBlocklist = viewModel::refreshBlocklist,
                    onOpenAccessibilitySettings = ::openAccessibilitySettings,
                    onToggleVpn = ::toggleVpnShield,
                    onToggleDeviceAdmin = ::toggleDeviceAdmin,
                    contentPadding = innerPadding,
                )

                GuardDestination.ProtectionSettings -> ProtectionSettingsScreen(
                    uiState = uiState,
                    pinUnlockedForSession = pinUnlockedForSession,
                    onToggleSetting = viewModel::toggleProtectionSetting,
                    onVerifyPin = viewModel::verifyPin,
                    onOpenAccessibilitySettings = ::openAccessibilitySettings,
                    onToggleVpn = ::toggleVpnShield,
                    onToggleDeviceAdmin = ::toggleDeviceAdmin,
                    onBack = { destination = GuardDestination.Home },
                    contentPadding = innerPadding,
                )

                GuardDestination.ScheduleBlock -> ScheduleBlockScreen(
                    uiState = uiState,
                    onUpdateTimes = viewModel::updateScheduleTimes,
                    onToggleAppScheduled = viewModel::toggleAppScheduled,
                    onBlockNow = viewModel::blockScheduledAppsNow,
                    onBack = { destination = GuardDestination.Home },
                    contentPadding = innerPadding,
                )

                GuardDestination.AppBlock -> AppBlockScreen(
                    uiState = uiState,
                    onToggleBlocked = viewModel::toggleAppBlocked,
                    onAddCustomPackage = viewModel::addCustomPackage,
                    onDeleteCustomApp = viewModel::removeCustomApp,
                    onAddBlockedDomain = viewModel::addBlockedDomain,
                    onToggleDomainEnabled = viewModel::toggleDomainEnabled,
                    onDeleteDomain = viewModel::deleteBlockedDomain,
                    onOpenAccessibilitySettings = ::openAccessibilitySettings,
                    onToggleVpn = ::toggleVpnShield,
                    onToggleDeviceAdmin = ::toggleDeviceAdmin,
                    onBack = { destination = GuardDestination.Home },
                    contentPadding = innerPadding,
                )

                GuardDestination.ScreenTime -> ScreenTimeScreen(
                    uiState = uiState,
                    pinUnlockedForSession = pinUnlockedForSession,
                    onSearchChange = viewModel::onSearchQueryChange,
                    onToggleLimit = viewModel::toggleAppLimitEnabled,
                    onUpdateLimit = viewModel::setAppDailyLimit,
                    onVerifyPin = viewModel::verifyPin,
                    onOpenPremiumForPin = { destination = GuardDestination.Premium },
                    onBack = { destination = GuardDestination.Home },
                    contentPadding = innerPadding,
                )

                GuardDestination.FocusLock -> FocusLockScreen(
                    uiState = uiState,
                    onSelectDuration = viewModel::selectFocusDuration,
                    onLabelChange = viewModel::updateFocusLabel,
                    onToggleStrictMode = viewModel::toggleFocusStrictMode,
                    onStartTimer = viewModel::startFocusTimer,
                    onStopTimer = viewModel::stopFocusTimer,
                    onBack = { destination = GuardDestination.Home },
                    contentPadding = innerPadding,
                )

                GuardDestination.Support -> SupportScreen(
                    onNavigate = { destination = it },
                    contentPadding = innerPadding,
                )

                GuardDestination.Premium -> PremiumScreen(
                    uiState = uiState,
                    onSetPin = viewModel::setNewPin,
                    onVerifyPin = viewModel::verifyPin,
                    onRemovePin = viewModel::removePin,
                    onTogglePremium = viewModel::togglePremiumPlan,
                    contentPadding = innerPadding,
                )
            }
        }
    }

    if (showAdminDisablePinDialog) {
        PinDialog(
            title = "সুরক্ষা PIN লিখুন",
            description = "আনইনস্টল ব্লক (Device Admin) বন্ধ করতে আপনার PIN যাচাই করুন।",
            confirmLabel = "বন্ধ করুন",
            errorMessage = adminPinError,
            onDismiss = {
                showAdminDisablePinDialog = false
                adminPinError = null
            },
            onConfirm = { entered ->
                if (viewModel.verifyPin(entered)) {
                    showAdminDisablePinDialog = false
                    adminPinError = null
                    viewModel.deactivateDeviceAdmin()
                } else {
                    adminPinError = "ভুল PIN! আবার চেষ্টা করুন।"
                }
            },
        )
    }
}
