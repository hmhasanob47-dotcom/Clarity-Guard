package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.blocking.BlockRuleEngine
import com.example.data.AppPreferences
import com.example.data.BlockScheduleEntity
import com.example.data.BlockedDomainEntity
import com.example.data.ClarityGuardDatabase
import com.example.data.ClarityGuardRepository
import com.example.data.FocusSessionEntity
import com.example.data.GuardPreferencesState
import com.example.data.ManagedAppEntity
import com.example.data.ProtectionSettingEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface GuardDestination {
    data object Home : GuardDestination
    data object ProtectionSettings : GuardDestination
    data object ScheduleBlock : GuardDestination
    data object AppBlock : GuardDestination
    data object ScreenTime : GuardDestination
    data object FocusLock : GuardDestination
    data object Support : GuardDestination
    data object Premium : GuardDestination
}

data class FocusTimerState(
    val isRunning: Boolean = false,
    val selectedMinutes: Int = 25,
    val remainingSeconds: Int = 25 * 60,
    val label: String = "পড়াশোনা / কাজ",
    val activeSessionId: Long? = null,
    val strictMode: Boolean = true,
)

private data class LiveServiceStatus(
    val vpnRunning: Boolean,
    val eventCount: Int,
    val refreshing: Boolean,
    val adminActive: Boolean,
)

data class ClarityGuardUiState(
    val isLoading: Boolean = true,
    val apps: List<ManagedAppEntity> = emptyList(),
    val blockedDomains: List<BlockedDomainEntity> = emptyList(),
    val protectionSettings: List<ProtectionSettingEntity> = emptyList(),
    val schedule: BlockScheduleEntity = BlockScheduleEntity(),
    val focusSessions: List<FocusSessionEntity> = emptyList(),
    val preferences: GuardPreferencesState = GuardPreferencesState(),
    val focusTimer: FocusTimerState = FocusTimerState(),
    val hasUsagePermission: Boolean = false,
    val isAccessibilityEnabled: Boolean = false,
    val isDeviceAdminActive: Boolean = false,
    val isVpnRunning: Boolean = false,
    val blockedEventCount: Int = 0,
    val searchQuery: String = "",
    val isRefreshingList: Boolean = false,
) {
    val blockedAppsCount: Int get() = apps.count { it.isBlocked }
    val blockedDomainsCount: Int get() = blockedDomains.count { it.isEnabled }
    val scheduledApps: List<ManagedAppEntity> get() = apps.filter { it.isScheduled }
    val activeProtectionCount: Int get() = protectionSettings.count { it.isEnabled }
    val totalUsedMinutesToday: Int get() = apps.sumOf { it.usedMinutesToday }
}

class ClarityGuardViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ClarityGuardRepository = run {
        val db = ClarityGuardDatabase.getInstance(application)
        val prefs = AppPreferences(application)
        ClarityGuardRepository(application, db.dao(), prefs)
    }

    private val _searchQuery = MutableStateFlow("")
    private val _focusTimer = MutableStateFlow(FocusTimerState())
    private val _hasUsagePermission = MutableStateFlow(repository.hasUsageStatsPermission())
    private val _isAccessibilityEnabled = MutableStateFlow(repository.isAccessibilityServiceEnabled())
    private val _isDeviceAdminActive = MutableStateFlow(repository.isDeviceAdminActive())
    private val _isRefreshingList = MutableStateFlow(false)
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _pinUnlockedForSession = MutableStateFlow(false)
    val pinUnlockedForSession: StateFlow<Boolean> = _pinUnlockedForSession.asStateFlow()

    private var timerJob: Job? = null

    val uiState: StateFlow<ClarityGuardUiState> = combine(
        combine(
            repository.allApps,
            repository.blockedDomains,
            repository.protectionSettings,
            repository.schedule,
            repository.recentFocusSessions,
        ) { apps, domains, settings, schedule, sessions ->
            Triple(Triple(apps, domains, settings), schedule ?: BlockScheduleEntity(), sessions)
        },
        combine(
            repository.preferencesState,
            _focusTimer,
            _searchQuery,
            _hasUsagePermission,
            _isAccessibilityEnabled,
        ) { prefs, timer, query, usagePerm, accEnabled ->
            arrayOf(prefs, timer, query, usagePerm, accEnabled)
        },
        combine(
            BlockRuleEngine.isVpnRunning,
            BlockRuleEngine.blockedEventCount,
            _isRefreshingList,
            _isDeviceAdminActive,
        ) { vpnRunning, eventCount, refreshing, adminActive ->
            LiveServiceStatus(vpnRunning, eventCount, refreshing, adminActive)
        },
    ) { dataTuple, stateArr, live ->
        val (apps, domains, settings) = dataTuple.first
        val schedule = dataTuple.second
        val sessions = dataTuple.third

        val prefs = stateArr[0] as GuardPreferencesState
        val timer = stateArr[1] as FocusTimerState
        val query = stateArr[2] as String
        val usagePerm = stateArr[3] as Boolean
        val accEnabled = stateArr[4] as Boolean

        val vpnRunning = live.vpnRunning
        val eventCount = live.eventCount
        val refreshing = live.refreshing
        val adminActive = live.adminActive

        // Keep background AccessibilityService & VpnService rules 100% synced in real time
        BlockRuleEngine.updateFromState(
            apps = apps,
            domains = domains,
            settings = settings,
            schedule = schedule,
            strictFocusActive = timer.isRunning && timer.strictMode,
        )

        ClarityGuardUiState(
            isLoading = false,
            apps = apps,
            blockedDomains = domains,
            protectionSettings = settings,
            schedule = schedule,
            focusSessions = sessions,
            preferences = prefs,
            focusTimer = timer,
            hasUsagePermission = usagePerm,
            isAccessibilityEnabled = accEnabled,
            isDeviceAdminActive = adminActive,
            isVpnRunning = vpnRunning,
            blockedEventCount = eventCount,
            searchQuery = query,
            isRefreshingList = refreshing,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ClarityGuardUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            refreshSystemStatuses()
        }
    }

    fun refreshSystemStatuses() {
        viewModelScope.launch {
            _isAccessibilityEnabled.value = repository.isAccessibilityServiceEnabled()
            _isDeviceAdminActive.value = repository.isDeviceAdminActive()
            val granted = repository.hasUsageStatsPermission()
            _hasUsagePermission.value = granted
            if (granted) {
                repository.syncRealDeviceUsageIfPermitted()
            }
        }
    }

    fun deactivateDeviceAdmin() {
        val removed = repository.removeDeviceAdmin()
        _isDeviceAdminActive.value = repository.isDeviceAdminActive()
        if (removed) {
            _messages.tryEmit("আনইনস্টল প্রটেকশন বন্ধ করা হয়েছে – এখন অ্যাপ আনইনস্টল করা যাবে")
        }
    }

    fun showMessage(msg: String) {
        _messages.tryEmit(msg)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun refreshBlocklist() {
        viewModelScope.launch {
            _isRefreshingList.value = true
            delay(550)
            val newCount = repository.refreshBlocklist()
            _isRefreshingList.value = false
            _messages.tryEmit("ব্লকলিস্ট আপডেট হয়েছে – এখন $newCount টি ক্ষতিকর সাইট ব্লকড")
        }
    }

    fun toggleProtectionSetting(key: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleProtectionSetting(key, enabled)
            val statusText = if (enabled) "চালু করা হয়েছে" else "বন্ধ করা হয়েছে"
            _messages.tryEmit("সুরক্ষা সেটিং $statusText")
        }
    }

    fun toggleAppBlocked(pkg: String, appName: String, blocked: Boolean) {
        viewModelScope.launch {
            repository.setAppBlocked(pkg, blocked)
            val tip = if (blocked && !_isAccessibilityEnabled.value) {
                " (কার্যকর করতে Accessibility চালু করুন)"
            } else ""
            _messages.tryEmit(
                if (blocked) "$appName ব্লকলিস্টে যোগ হয়েছে$tip" else "$appName আনব্লক করা হয়েছে"
            )
        }
    }

    fun addCustomPackage(rawPackage: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = repository.addCustomPackage(rawPackage)
            result.onSuccess { added ->
                val tip = if (!_isAccessibilityEnabled.value) {
                    " – কার্যকর করতে Accessibility চালু করুন"
                } else ""
                _messages.tryEmit("${added.appName} ব্লকলিস্টে যোগ হয়েছে$tip")
                onSuccess()
            }.onFailure { err ->
                _messages.tryEmit(err.message ?: "প্যাকেজ নাম সঠিক নয়")
            }
        }
    }

    fun removeCustomApp(pkg: String, appName: String) {
        viewModelScope.launch {
            repository.deleteCustomApp(pkg)
            _messages.tryEmit("$appName তালিকা থেকে সরানো হয়েছে")
        }
    }

    fun addBlockedDomain(rawDomain: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val result = repository.addBlockedDomain(rawDomain)
            result.onSuccess { added ->
                val tip = if (!BlockRuleEngine.isVpnRunning.value) {
                    " – কার্যকর করতে Website Shield (VPN) চালু করুন"
                } else ""
                _messages.tryEmit("${added.domain} ওয়েবসাইট ব্লকলিস্টে যোগ হয়েছে$tip")
                onSuccess()
            }.onFailure { err ->
                _messages.tryEmit(err.message ?: "ওয়েবসাইট ডোমেইন সঠিক নয়")
            }
        }
    }

    fun toggleDomainEnabled(domain: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.setDomainEnabled(domain, enabled)
            _messages.tryEmit(
                if (enabled) "$domain ব্লক চালু হয়েছে" else "$domain ব্লক সাময়িক বন্ধ"
            )
        }
    }

    fun deleteBlockedDomain(domain: String) {
        viewModelScope.launch {
            repository.deleteBlockedDomain(domain)
            _messages.tryEmit("$domain ব্লকলিস্ট থেকে সরানো হয়েছে")
        }
    }

    fun toggleAppScheduled(pkg: String, appName: String, scheduled: Boolean) {
        viewModelScope.launch {
            repository.setAppScheduled(pkg, scheduled)
            _messages.tryEmit(
                if (scheduled) "$appName সময়সূচিতে যোগ হয়েছে" else "$appName সময়সূচি থেকে সরানো হয়েছে"
            )
        }
    }

    fun updateScheduleTimes(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) {
        viewModelScope.launch {
            repository.updateScheduleTimes(startHour, startMinute, endHour, endMinute)
            _messages.tryEmit("ব্লক সময়সূচি সংরক্ষিত হয়েছে")
        }
    }

    fun blockScheduledAppsNow() {
        viewModelScope.launch {
            val count = uiState.value.scheduledApps.size
            if (count == 0) {
                _messages.tryEmit("প্রথমে Select Apps থেকে অন্তত একটি অ্যাপ নির্বাচন করুন")
                return@launch
            }
            repository.activateScheduledBlockNow()
            val tip = if (!_isAccessibilityEnabled.value) {
                " (কার্যকর করতে Accessibility চালু করুন)"
            } else ""
            _messages.tryEmit("$count টি নির্ধারিত অ্যাপ এখনই ব্লক করা হয়েছে$tip")
        }
    }

    fun toggleAppLimitEnabled(pkg: String, appName: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.setAppLimitEnabled(pkg, enabled)
            _messages.tryEmit(
                if (enabled) "$appName এর দৈনিক সীমা চালু" else "$appName এর দৈনিক সীমা বন্ধ"
            )
        }
    }

    fun setAppDailyLimit(pkg: String, appName: String, minutes: Int) {
        viewModelScope.launch {
            repository.setAppDailyLimit(pkg, minutes)
            _messages.tryEmit("$appName এর সময়সীমা আপডেট হয়েছে")
        }
    }

    fun verifyPin(rawPin: String): Boolean {
        val ok = repository.verifyPin(rawPin)
        if (ok) {
            _pinUnlockedForSession.value = true
            _messages.tryEmit("PIN যাচাই সফল হয়েছে")
        }
        return ok
    }

    fun setNewPin(rawPin: String) {
        repository.setPin(rawPin)
        _pinUnlockedForSession.value = false
        _messages.tryEmit("সুরক্ষা PIN সেট করা হয়েছে")
    }

    fun removePin() {
        repository.clearPin()
        _pinUnlockedForSession.value = true
        _messages.tryEmit("সুরক্ষা PIN সরানো হয়েছে")
    }

    fun togglePremiumPlan() {
        val next = !uiState.value.preferences.isPremiumUnlocked
        repository.setPremiumUnlocked(next)
        _messages.tryEmit(
            if (next) "Clarity Guard Pro অ্যাক্টিভেট হয়েছে" else "ফ্রি প্ল্যানে ফিরে যাওয়া হয়েছে"
        )
    }

    // Focus timer controls
    fun selectFocusDuration(minutes: Int) {
        if (_focusTimer.value.isRunning) return
        _focusTimer.value = _focusTimer.value.copy(
            selectedMinutes = minutes,
            remainingSeconds = minutes * 60,
        )
    }

    fun updateFocusLabel(label: String) {
        _focusTimer.value = _focusTimer.value.copy(label = label)
    }

    fun toggleFocusStrictMode(strict: Boolean) {
        _focusTimer.value = _focusTimer.value.copy(strictMode = strict)
    }

    fun startFocusTimer() {
        if (_focusTimer.value.isRunning) return
        val current = _focusTimer.value
        val secondsToRun = if (current.remainingSeconds > 0) current.remainingSeconds else current.selectedMinutes * 60
        viewModelScope.launch {
            val sessionId = repository.startFocusSession(current.label, current.selectedMinutes)
            BlockRuleEngine.setStrictFocusActive(current.strictMode)
            _focusTimer.value = current.copy(
                isRunning = true,
                remainingSeconds = secondsToRun,
                activeSessionId = sessionId,
            )
            _messages.tryEmit("Focus Lock চালু হয়েছে – মনোযোগ ধরে রাখুন")
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (_focusTimer.value.remainingSeconds > 0 && _focusTimer.value.isRunning) {
                    delay(1_000L)
                    _focusTimer.value = _focusTimer.value.copy(
                        remainingSeconds = (_focusTimer.value.remainingSeconds - 1).coerceAtLeast(0)
                    )
                }
                if (_focusTimer.value.remainingSeconds == 0 && _focusTimer.value.isRunning) {
                    val id = _focusTimer.value.activeSessionId
                    if (id != null) {
                        repository.completeFocusSession(id)
                    }
                    BlockRuleEngine.setStrictFocusActive(false)
                    _focusTimer.value = _focusTimer.value.copy(
                        isRunning = false,
                        remainingSeconds = _focusTimer.value.selectedMinutes * 60,
                        activeSessionId = null,
                    )
                    _messages.tryEmit("অভিনন্দন! আপনার Focus Lock সেশন সম্পন্ন হয়েছে")
                }
            }
        }
    }

    fun stopFocusTimer() {
        timerJob?.cancel()
        BlockRuleEngine.setStrictFocusActive(false)
        val current = _focusTimer.value
        _focusTimer.value = current.copy(
            isRunning = false,
            remainingSeconds = current.selectedMinutes * 60,
            activeSessionId = null,
        )
        _messages.tryEmit("Focus Lock বন্ধ করা হয়েছে")
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
