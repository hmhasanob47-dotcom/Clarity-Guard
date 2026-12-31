package com.example.blocking

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import com.example.data.BlockScheduleEntity
import com.example.data.BlockedDomainEntity
import com.example.data.ClarityGuardDatabase
import com.example.data.ManagedAppEntity
import com.example.data.ProtectionSettingEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

data class BlockingRuleSnapshot(
    val blockedPackages: Set<String> = emptySet(),
    val scheduledPackages: Set<String> = emptySet(),
    val limitReachedPackages: Set<String> = emptySet(),
    val blockedDomains: Set<String> = emptySet(),
    val blockedKeywords: Set<String> = emptySet(),
    val schedule: BlockScheduleEntity = BlockScheduleEntity(),
    val appProtectionEnabled: Boolean = true,
    val keywordBlockEnabled: Boolean = true,
    val blockFacebookReels: Boolean = true,
    val blockInstagramReels: Boolean = true,
    val blockYoutubeShorts: Boolean = true,
    val blockTelegramAdult: Boolean = true,
    val strictFocusActive: Boolean = false,
)

/**
 * Thread-safe in-memory rule snapshot shared by MainActivity, ClarityAccessibilityService,
 * and ClarityVpnService so app/URL/DNS checks run in microseconds with zero UI jank.
 */
object BlockRuleEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var snapshot = BlockingRuleSnapshot()

    @Volatile
    private var lastBlockedAt = 0L

    @Volatile
    private var lastBlockedTarget = ""

    private val _isVpnRunning = MutableStateFlow(false)
    val isVpnRunning: StateFlow<Boolean> = _isVpnRunning.asStateFlow()

    private val _blockedEventCount = MutableStateFlow(0)
    val blockedEventCount: StateFlow<Int> = _blockedEventCount.asStateFlow()

    // Core harmful/distraction domains blocked when 4000+ Keyword Block toggle is active
    val builtInAdultDomains: Set<String> = setOf(
        "pornhub.com",
        "xvideos.com",
        "xnxx.com",
        "xhamster.com",
        "redtube.com",
        "youporn.com",
        "tube8.com",
        "spankbang.com",
        "chaturbate.com",
        "stripchat.com",
        "onlyfans.com",
        "brazzers.com",
        "porntrex.com",
        "beeg.com",
        "eporner.com",
        "hclips.com",
        "txxx.com",
        "porn.com",
        "sex.com",
        "cam4.com",
        "bongacams.com",
        "livejasmin.com",
        "bet365.com",
        "1xbet.com",
        "mostbet.com",
    )

    val builtInBlockedKeywords: Set<String> = setOf(
        "porn",
        "xxx",
        "xnxx",
        "xvideos",
        "xhamster",
        "hentai",
        "nude",
        "naked",
        "nsfw",
        "erotic",
        "redtube",
        "youporn",
        "spankbang",
        "chaturbate",
        "onlyfans",
        "brazzers",
        "bet365",
        "1xbet",
    )

    // System packages that must NEVER be blocked to avoid locking out the user
    private val neverBlockPackages: Set<String> = setOf(
        "com.android.systemui",
        "com.android.settings",
        "com.android.launcher",
        "com.android.launcher3",
        "com.google.android.apps.nexuslauncher",
        "com.sec.android.app.launcher",
        "com.miui.home",
        "com.oppo.launcher",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller",
    )

    fun setVpnRunning(running: Boolean) {
        _isVpnRunning.value = running
    }

    fun recordBlockedAttempt() {
        _blockedEventCount.value = _blockedEventCount.value + 1
    }

    fun shouldThrottleOverlay(targetKey: String): Boolean {
        val now = System.currentTimeMillis()
        if (targetKey == lastBlockedTarget && now - lastBlockedAt < 1800L) {
            return true
        }
        lastBlockedTarget = targetKey
        lastBlockedAt = now
        return false
    }

    fun updateFromState(
        apps: List<ManagedAppEntity>,
        domains: List<BlockedDomainEntity>,
        settings: List<ProtectionSettingEntity>,
        schedule: BlockScheduleEntity,
        strictFocusActive: Boolean,
    ) {
        val settingsMap = settings.associateBy { it.settingKey }
        val customDomains = domains.filter { it.isEnabled }.map { normalizeDomain(it.domain) }.toSet()
        snapshot = BlockingRuleSnapshot(
            blockedPackages = apps.filter { it.isBlocked }.map { it.packageName }.toSet(),
            scheduledPackages = apps.filter { it.isScheduled }.map { it.packageName }.toSet(),
            limitReachedPackages = apps.filter { it.isLimitEnabled && it.usedMinutesToday >= it.dailyLimitMinutes }
                .map { it.packageName }.toSet(),
            blockedDomains = customDomains,
            blockedKeywords = builtInBlockedKeywords,
            schedule = schedule,
            appProtectionEnabled = settingsMap["app_protection"]?.isEnabled ?: true,
            keywordBlockEnabled = settingsMap["keyword_block"]?.isEnabled ?: true,
            blockFacebookReels = settingsMap["facebook_reels"]?.isEnabled ?: true,
            blockInstagramReels = settingsMap["instagram_reels"]?.isEnabled ?: true,
            blockYoutubeShorts = settingsMap["youtube_shorts"]?.isEnabled ?: true,
            blockTelegramAdult = settingsMap["telegram_block"]?.isEnabled ?: true,
            strictFocusActive = strictFocusActive,
        )
    }

    fun setStrictFocusActive(active: Boolean) {
        snapshot = snapshot.copy(strictFocusActive = active)
    }

    /**
     * Loads the latest rules directly from Room in case a background service starts
     * before MainActivity opens (e.g. after reboot or process restart).
     */
    fun loadSnapshotAsync(context: Context) {
        scope.launch {
            runCatching {
                val db = ClarityGuardDatabase.getInstance(context)
                val dao = db.dao()
                val apps = dao.observeAllApps().first()
                val domains = dao.observeBlockedDomains().first()
                val settings = dao.observeProtectionSettings().first()
                val schedule = dao.observeSchedule().first() ?: BlockScheduleEntity()
                updateFromState(
                    apps = apps,
                    domains = domains,
                    settings = settings,
                    schedule = schedule,
                    strictFocusActive = snapshot.strictFocusActive,
                )
            }
        }
    }

    fun currentSnapshot(): BlockingRuleSnapshot = snapshot

    /**
     * Returns a Bengali reason string if this app package should be blocked right now, or null if allowed.
     */
    fun checkAppBlockReason(packageName: String, ownPackageName: String): String? {
        if (packageName == ownPackageName || packageName in neverBlockPackages) {
            return null
        }
        val rules = snapshot
        if (packageName in rules.blockedPackages) {
            return "এই অ্যাপটি App Block তালিকায় স্থায়ীভাবে ব্লক করা আছে।"
        }
        if (packageName in rules.limitReachedPackages) {
            return "আজকের দৈনিক স্ক্রিন টাইম সীমা শেষ হয়ে গেছে।"
        }
        if (packageName in rules.scheduledPackages && isWithinScheduleWindow(rules.schedule)) {
            return "নির্ধারিত Schedule Block সময়সূচি এখন চালু রয়েছে।"
        }
        if (rules.strictFocusActive && (packageName in rules.scheduledPackages || packageName in defaultFocusDistractions)) {
            return "Focus Lock সেশন চলাকালীন এই অ্যাপটি লক করা আছে।"
        }
        return null
    }

    /**
     * Returns a Bengali reason string if this domain (from DNS query) should be blocked, or null if allowed.
     */
    fun checkDomainBlockReason(rawDomain: String): String? {
        val domain = normalizeDomain(rawDomain)
        if (domain.isBlank()) return null
        val rules = snapshot

        // Check user-added blocked domains (exact match or subdomain)
        for (blocked in rules.blockedDomains) {
            if (domain == blocked || domain.endsWith(".$blocked")) {
                return "ওয়েবসাইটটি আপনার ব্লকলিস্টে যুক্ত আছে ($blocked)"
            }
        }

        // Check built-in harmful domain & keyword filter
        if (rules.keywordBlockEnabled) {
            for (bad in builtInAdultDomains) {
                if (domain == bad || domain.endsWith(".$bad")) {
                    return "ক্ষতিকর ওয়েবসাইট সুরক্ষা দ্বারা ব্লক করা হয়েছে"
                }
            }
            for (kw in rules.blockedKeywords) {
                if (domain.contains(kw)) {
                    return "Keyword Block দ্বারা ব্লক করা হয়েছে"
                }
            }
        }
        return null
    }

    /**
     * Checks a full browser URL or search text from the address bar (catches Chrome Secure DNS/DoH bypasses).
     */
    fun checkUrlOrTextBlockReason(rawText: String): String? {
        val text = rawText.trim().lowercase(Locale.ROOT)
        if (text.length < 3) return null
        val rules = snapshot

        for (blocked in rules.blockedDomains) {
            if (text.contains(blocked)) {
                return "এই ওয়েবসাইটটি ($blocked) ব্লক করা হয়েছে।"
            }
        }
        if (rules.keywordBlockEnabled) {
            for (bad in builtInAdultDomains) {
                if (text.contains(bad)) {
                    return "ক্ষতিকর ওয়েবসাইট ব্লক করা হয়েছে।"
                }
            }
            for (kw in rules.blockedKeywords) {
                if (Regex("\\b${Regex.escape(kw)}\\b").containsMatchIn(text) || text.contains(".$kw") || text.contains("/$kw")) {
                    return "অনিরাপদ সার্চ বা কিওয়ার্ড ব্লক করা হয়েছে।"
                }
            }
        }
        return null
    }

    private val defaultFocusDistractions = setOf(
        "com.zhiliaoapp.musically",
        "com.instagram.android",
        "com.facebook.katana",
        "com.snapchat.android",
        "com.twitter.android",
        "com.google.android.youtube",
        "com.nemo.vidmate",
    )

    fun isWithinScheduleWindow(schedule: BlockScheduleEntity): Boolean {
        if (!schedule.isActive) return false
        val cal = Calendar.getInstance()
        val nowMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val startMins = schedule.startHour * 60 + schedule.startMinute
        val endMins = schedule.endHour * 60 + schedule.endMinute
        if (startMins == endMins) return false
        return if (startMins < endMins) {
            nowMins in startMins until endMins
        } else {
            // Overnight schedule window (e.g. 11:00 PM to 06:00 AM)
            nowMins >= startMins || nowMins < endMins
        }
    }

    fun normalizeDomain(raw: String): String {
        return raw.trim()
            .lowercase(Locale.ROOT)
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore(':')
            .trimEnd('.')
    }

    fun isAccessibilityServiceEnabled(context: Context): Boolean {
        val expected = ComponentName(context, ClarityAccessibilityService::class.java).flattenToString()
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ) ?: return false
        return enabledServices.split(':').any { it.equals(expected, ignoreCase = true) }
    }

    fun isDeviceAdminActive(context: Context): Boolean {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? android.app.admin.DevicePolicyManager
            ?: return false
        val component = ComponentName(context, ClarityDeviceAdminReceiver::class.java)
        return dpm.isAdminActive(component)
    }

    fun removeDeviceAdmin(context: Context): Boolean {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? android.app.admin.DevicePolicyManager
            ?: return false
        val component = ComponentName(context, ClarityDeviceAdminReceiver::class.java)
        return if (dpm.isAdminActive(component)) {
            dpm.removeActiveAdmin(component)
            true
        } else {
            false
        }
    }
}
