package com.example.data

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process
import com.example.blocking.BlockRuleEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale

class ClarityGuardRepository(
    private val context: Context,
    private val dao: ClarityGuardDao,
    private val prefs: AppPreferences,
) {
    val allApps: Flow<List<ManagedAppEntity>> = dao.observeAllApps()
    val blockedDomains: Flow<List<BlockedDomainEntity>> = dao.observeBlockedDomains()
    val protectionSettings: Flow<List<ProtectionSettingEntity>> = dao.observeProtectionSettings()
    val schedule: Flow<BlockScheduleEntity?> = dao.observeSchedule()
    val recentFocusSessions: Flow<List<FocusSessionEntity>> = dao.observeRecentFocusSessions()
    val preferencesState: StateFlow<GuardPreferencesState> = prefs.state

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.countApps() == 0) {
            dao.insertAppsIfAbsent(DefaultSeedData.apps)
        }
        if (dao.countSettings() == 0) {
            dao.insertSettingsIfAbsent(DefaultSeedData.settings)
        }
        dao.insertScheduleIfAbsent(DefaultSeedData.defaultSchedule)
    }

    suspend fun setAppBlocked(pkg: String, blocked: Boolean) = withContext(Dispatchers.IO) {
        dao.setAppBlocked(pkg, blocked)
    }

    suspend fun setAppScheduled(pkg: String, scheduled: Boolean) = withContext(Dispatchers.IO) {
        dao.setAppScheduled(pkg, scheduled)
    }

    suspend fun setAppLimitEnabled(pkg: String, enabled: Boolean) = withContext(Dispatchers.IO) {
        dao.setAppLimitEnabled(pkg, enabled)
    }

    suspend fun setAppDailyLimit(pkg: String, minutes: Int) = withContext(Dispatchers.IO) {
        dao.setAppDailyLimit(pkg, minutes.coerceIn(5, 480))
    }

    suspend fun addCustomPackage(rawPackage: String): Result<ManagedAppEntity> =
        withContext(Dispatchers.IO) {
            val cleaned = rawPackage.trim().lowercase(Locale.ROOT)
            val packageRegex = Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$")
            if (!packageRegex.matches(cleaned)) {
                return@withContext Result.failure(
                    IllegalArgumentException("সঠিক প্যাকেজ নাম দিন (যেমন: com.example.app)")
                )
            }
            val existing = dao.getAppByPackage(cleaned)
            if (existing != null) {
                dao.setAppBlocked(cleaned, true)
                return@withContext Result.success(existing.copy(isBlocked = true))
            }
            val guessedName = cleaned.substringAfterLast('.')
                .replace('_', ' ')
                .replaceFirstChar { it.uppercaseChar() }
            val entity = ManagedAppEntity(
                packageName = cleaned,
                appName = guessedName,
                category = "কাস্টম",
                isBlocked = true,
                isScheduled = false,
                isCustom = true,
                isLimitEnabled = false,
                dailyLimitMinutes = 30,
                usedMinutesToday = 0,
                iconKey = "custom",
                accentHex = 0xFFE5252A,
                sortOrder = 0,
            )
            dao.upsertApp(entity)
            Result.success(entity)
        }

    suspend fun deleteCustomApp(pkg: String) = withContext(Dispatchers.IO) {
        dao.deleteCustomApp(pkg)
    }

    suspend fun addBlockedDomain(rawInput: String): Result<BlockedDomainEntity> =
        withContext(Dispatchers.IO) {
            val domain = BlockRuleEngine.normalizeDomain(rawInput)
            val domainRegex = Regex("^([a-z0-9-]+\\.)+[a-z]{2,}$")
            if (!domainRegex.matches(domain)) {
                return@withContext Result.failure(
                    IllegalArgumentException("সঠিক ওয়েবসাইট ডোমেইন দিন (যেমন: facebook.com)")
                )
            }
            val entity = BlockedDomainEntity(
                domain = domain,
                label = domain.substringBefore('.').replaceFirstChar { it.uppercaseChar() },
                isEnabled = true,
            )
            dao.upsertBlockedDomain(entity)
            Result.success(entity)
        }

    suspend fun setDomainEnabled(domain: String, enabled: Boolean) = withContext(Dispatchers.IO) {
        dao.setDomainEnabled(domain, enabled)
    }

    suspend fun deleteBlockedDomain(domain: String) = withContext(Dispatchers.IO) {
        dao.deleteBlockedDomain(domain)
    }

    suspend fun toggleProtectionSetting(key: String, enabled: Boolean) =
        withContext(Dispatchers.IO) {
            dao.setProtectionEnabled(key, enabled)
        }

    suspend fun updateScheduleTimes(
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
    ) = withContext(Dispatchers.IO) {
        dao.upsertSchedule(
            BlockScheduleEntity(
                id = 1,
                startHour = startHour.coerceIn(0, 23),
                startMinute = startMinute.coerceIn(0, 59),
                endHour = endHour.coerceIn(0, 23),
                endMinute = endMinute.coerceIn(0, 59),
                isActive = true,
                lastActivatedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun activateScheduledBlockNow() = withContext(Dispatchers.IO) {
        dao.blockAllScheduledApps()
        prefs.setProtectionLive(true)
    }

    suspend fun startFocusSession(label: String, durationMinutes: Int): Long =
        withContext(Dispatchers.IO) {
            dao.insertFocusSession(
                FocusSessionEntity(
                    label = label.ifBlank { "গভীর মনোযোগ সেশন" },
                    durationMinutes = durationMinutes,
                    startedAt = System.currentTimeMillis(),
                    wasCompleted = false,
                )
            )
        }

    suspend fun completeFocusSession(id: Long) = withContext(Dispatchers.IO) {
        dao.markFocusCompleted(id, System.currentTimeMillis())
    }

    fun refreshBlocklist(): Int = prefs.refreshBlocklist()
    fun setPin(pin: String) = prefs.setPin(pin)
    fun clearPin() = prefs.clearPin()
    fun verifyPin(pin: String): Boolean = prefs.verifyPin(pin)
    fun setPremiumUnlocked(unlocked: Boolean) = prefs.setPremiumUnlocked(unlocked)

    fun isAccessibilityServiceEnabled(): Boolean =
        BlockRuleEngine.isAccessibilityServiceEnabled(context)

    fun isDeviceAdminActive(): Boolean =
        BlockRuleEngine.isDeviceAdminActive(context)

    fun removeDeviceAdmin(): Boolean =
        BlockRuleEngine.removeDeviceAdmin(context)

    fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager
            ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    suspend fun syncRealDeviceUsageIfPermitted(): Boolean = withContext(Dispatchers.IO) {
        if (!hasUsageStatsPermission()) return@withContext false
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return@withContext false
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val stats = usm.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            cal.timeInMillis,
            System.currentTimeMillis(),
        )
        if (stats.isNullOrEmpty()) return@withContext false
        val byPkg = stats.associateBy { it.packageName }
        DefaultSeedData.apps.forEach { app ->
            val stat = byPkg[app.packageName]
            if (stat != null) {
                val minutes = (stat.totalTimeInForeground / 60_000L).toInt().coerceAtLeast(0)
                dao.setAppUsedMinutes(app.packageName, minutes)
            }
        }
        true
    }
}

fun formatTime12Hour(hour: Int, minute: Int): String {
    val amPm = if (hour < 12) "AM" else "PM"
    val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return String.format(Locale.US, "%02d:%02d %s", displayHour, minute, amPm)
}

fun formatDurationBengali(totalMinutes: Int): String {
    if (totalMinutes <= 0) return "0 মিনিট"
    val hours = totalMinutes / 60
    val mins = totalMinutes % 60
    return when {
        hours > 0 && mins > 0 -> "$hours ঘ ${mins}মি"
        hours > 0 -> "$hours ঘণ্টা"
        else -> "$mins মিনিট"
    }
}

fun formatDurationFullBengali(totalMinutes: Int): String {
    if (totalMinutes <= 0) return "0 মিনিট"
    val hours = totalMinutes / 60
    val mins = totalMinutes % 60
    return when {
        hours > 0 && mins > 0 -> "$hours ঘণ্টা $mins মিনিট"
        hours > 0 -> "$hours ঘণ্টা"
        else -> "$mins মিনিট"
    }
}
