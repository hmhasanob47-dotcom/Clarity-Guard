package com.example.blocking

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import java.util.Locale

class ClarityAccessibilityService : AccessibilityService() {

    private val browserUrlBarIds: Map<String, List<String>> = mapOf(
        "com.android.chrome" to listOf(
            "com.android.chrome:id/url_bar",
            "com.android.chrome:id/search_box_text",
        ),
        "org.mozilla.firefox" to listOf(
            "org.mozilla.firefox:id/mozac_browser_toolbar_url_view",
            "org.mozilla.firefox:id/toolbar_wrapper",
        ),
        "com.brave.browser" to listOf("com.brave.browser:id/url_bar"),
        "com.microsoft.emmx" to listOf("com.microsoft.emmx:id/url_bar"),
        "com.opera.browser" to listOf("com.opera.browser:id/url_field"),
        "com.sec.android.app.sbrowser" to listOf("com.sec.android.app.sbrowser:id/location_bar_edit_text"),
    )

    private val settingsAndInstallerPackages = setOf(
        "com.android.settings",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller",
        "com.miui.securitycenter",
        "com.coloros.safecenter",
        "com.samsung.android.lool",
    )

    private val dangerActionKeywords = listOf(
        "uninstall",
        "force stop",
        "deactivate",
        "clear data",
        "clear storage",
        "turn off",
        "আনইনস্টল",
        "বন্ধ করুন",
        "নিষ্ক্রিয়",
    )

    override fun onServiceConnected() {
        super.onServiceConnected()
        BlockRuleEngine.loadSnapshotAsync(applicationContext)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName) return

        val rules = BlockRuleEngine.currentSnapshot()
        val root = rootInActiveWindow

        // 0. Anti-Uninstall & Self-Protection Guard (only blocks Clarity Guard's uninstall/deactivate screen)
        if (rules.appProtectionEnabled && pkg in settingsAndInstallerPackages && root != null) {
            if (isTryingToUninstallOrDisableSelf(root)) {
                performGlobalAction(GLOBAL_ACTION_HOME)
                triggerBlock(
                    targetName = "Uninstall Blocked",
                    reason = "App সুরক্ষা চালু থাকার কারণে Clarity Guard আনইনস্টল, বন্ধ বা নিষ্ক্রিয় করা যাবে না। বন্ধ করতে অ্যাপের ভিতরে সুরক্ষা সেটিংস থেকে (PIN সহ) বন্ধ করুন।",
                    key = "self:protect",
                )
                return
            }
        }

        // 1. Check direct app blocking (permanent, schedule, daily limit, strict focus lock)
        val appReason = BlockRuleEngine.checkAppBlockReason(pkg, packageName)
        if (appReason != null) {
            triggerBlock(targetName = friendlyAppLabel(pkg), reason = appReason, key = "app:$pkg")
            return
        }

        root ?: return

        // 2. Browser address bar URL / keyword blocking (catches Chrome Secure DNS / DoH bypasses)
        val urlBarIds = browserUrlBarIds[pkg]
        if (urlBarIds != null) {
            for (viewId in urlBarIds) {
                val nodes = runCatching { root.findAccessibilityNodeInfosByViewId(viewId) }.getOrNull()
                val text = nodes?.firstOrNull()?.text?.toString()
                if (!text.isNullOrBlank()) {
                    val urlReason = BlockRuleEngine.checkUrlOrTextBlockReason(text)
                    if (urlReason != null) {
                        performGlobalAction(GLOBAL_ACTION_BACK)
                        triggerBlock(targetName = text.take(48), reason = urlReason, key = "url:$text")
                        return
                    }
                }
            }
        }

        // 3. YouTube Shorts blocking
        if (pkg == "com.google.android.youtube" && rules.blockYoutubeShorts) {
            if (hasVisibleViewId(root, "com.google.android.youtube:id/reel_player_page_container") ||
                hasVisibleViewId(root, "com.google.android.youtube:id/reel_recycler")
            ) {
                performGlobalAction(GLOBAL_ACTION_BACK)
                triggerBlock(
                    targetName = "YouTube Shorts",
                    reason = "সুরক্ষা সেটিংস থেকে YouTube Shorts ব্লক করা আছে।",
                    key = "shorts:youtube",
                )
                return
            }
        }

        // 4. Instagram Reels blocking
        if (pkg == "com.instagram.android" && rules.blockInstagramReels) {
            if (hasVisibleViewId(root, "com.instagram.android:id/clips_viewer_view_pager") ||
                hasVisibleViewId(root, "com.instagram.android:id/clips_video_container")
            ) {
                performGlobalAction(GLOBAL_ACTION_BACK)
                triggerBlock(
                    targetName = "Instagram Reels",
                    reason = "সুরক্ষা সেটিংস থেকে Instagram Reels ব্লক করা আছে।",
                    key = "reels:instagram",
                )
                return
            }
        }

        // 5. Facebook Reels blocking
        if (pkg == "com.facebook.katana" && rules.blockFacebookReels) {
            val foundReels = event.text.any { it.toString().equals("Reels", ignoreCase = true) } ||
                event.className?.toString()?.contains("Reels", ignoreCase = true) == true
            if (foundReels) {
                performGlobalAction(GLOBAL_ACTION_BACK)
                triggerBlock(
                    targetName = "Facebook Reels",
                    reason = "সুরক্ষা সেটিংস থেকে Facebook Reels ব্লক করা আছে।",
                    key = "reels:facebook",
                )
                return
            }
        }

        // 6. Telegram adult/keyword search blocking
        if ((pkg == "org.telegram.messenger" || pkg == "org.telegram.plus") && rules.blockTelegramAdult) {
            val joinedText = event.text.joinToString(" ")
            val tgReason = BlockRuleEngine.checkUrlOrTextBlockReason(joinedText)
            if (tgReason != null) {
                performGlobalAction(GLOBAL_ACTION_BACK)
                triggerBlock(
                    targetName = "Telegram Search",
                    reason = tgReason,
                    key = "tg:$joinedText",
                )
            }
        }
    }

    /**
     * Checks whether the current Settings or Package Installer screen specifically targets
     * Clarity Guard with an uninstall, deactivate, force-stop, or clear-data action.
     * Normal Settings pages are never blocked.
     */
    private fun isTryingToUninstallOrDisableSelf(root: AccessibilityNodeInfo): Boolean {
        val screenText = collectNodeText(root, maxNodes = 80).lowercase(Locale.ROOT)
        val targetsSelf = screenText.contains("clarity guard") || screenText.contains(packageName.lowercase(Locale.ROOT))
        if (!targetsSelf) return false
        return dangerActionKeywords.any { screenText.contains(it) }
    }

    private fun collectNodeText(root: AccessibilityNodeInfo, maxNodes: Int): String {
        val sb = StringBuilder()
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        var visited = 0
        while (queue.isNotEmpty() && visited < maxNodes) {
            val node = queue.removeFirst()
            visited++
            val t = node.text?.toString()
            if (!t.isNullOrBlank()) {
                sb.append(' ').append(t)
            }
            val desc = node.contentDescription?.toString()
            if (!desc.isNullOrBlank()) {
                sb.append(' ').append(desc)
            }
            for (i in 0 until node.childCount) {
                val child = node.getChild(i) ?: continue
                queue.add(child)
            }
        }
        return sb.toString()
    }

    override fun onInterrupt() {
        // No-op
    }

    private fun hasVisibleViewId(root: AccessibilityNodeInfo, viewId: String): Boolean {
        val nodes = runCatching { root.findAccessibilityNodeInfosByViewId(viewId) }.getOrNull()
        return nodes?.any { it.isVisibleToUser } == true
    }

    private fun triggerBlock(targetName: String, reason: String, key: String) {
        if (BlockRuleEngine.shouldThrottleOverlay(key)) return
        BlockRuleEngine.recordBlockedAttempt()
        val intent = Intent(this, BlockOverlayActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(BlockOverlayActivity.EXTRA_TARGET_NAME, targetName)
            putExtra(BlockOverlayActivity.EXTRA_REASON, reason)
        }
        startActivity(intent)
    }

    private fun friendlyAppLabel(pkg: String): String {
        return runCatching {
            val ai = packageManager.getApplicationInfo(pkg, 0)
            packageManager.getApplicationLabel(ai).toString()
        }.getOrElse { pkg }
    }
}
