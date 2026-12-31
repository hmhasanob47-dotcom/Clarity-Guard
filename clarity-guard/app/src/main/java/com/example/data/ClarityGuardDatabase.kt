package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ManagedAppEntity::class,
        ProtectionSettingEntity::class,
        BlockScheduleEntity::class,
        FocusSessionEntity::class,
        BlockedDomainEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class ClarityGuardDatabase : RoomDatabase() {
    abstract fun dao(): ClarityGuardDao

    companion object {
        @Volatile
        private var INSTANCE: ClarityGuardDatabase? = null

        fun getInstance(context: Context): ClarityGuardDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ClarityGuardDatabase::class.java,
                    "clarity_guard.db",
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

object DefaultSeedData {
    val apps: List<ManagedAppEntity> = listOf(
        ManagedAppEntity(
            packageName = "com.zhiliaoapp.musically",
            appName = "TikTok",
            category = "সোশ্যাল",
            isBlocked = false,
            isScheduled = false,
            isLimitEnabled = true,
            dailyLimitMinutes = 45,
            usedMinutesToday = 41,
            iconKey = "tiktok",
            accentHex = 0xFF111827,
            sortOrder = 1,
        ),
        ManagedAppEntity(
            packageName = "com.instagram.android",
            appName = "Instagram",
            category = "সোশ্যাল",
            isBlocked = false,
            isScheduled = true,
            isLimitEnabled = false,
            dailyLimitMinutes = 60,
            usedMinutesToday = 34,
            iconKey = "instagram",
            accentHex = 0xFFE1306C,
            sortOrder = 2,
        ),
        ManagedAppEntity(
            packageName = "com.facebook.katana",
            appName = "Facebook",
            category = "সোশ্যাল",
            isBlocked = false,
            isScheduled = false,
            isLimitEnabled = true,
            dailyLimitMinutes = 120,
            usedMinutesToday = 120,
            iconKey = "facebook",
            accentHex = 0xFF1877F2,
            sortOrder = 3,
        ),
        ManagedAppEntity(
            packageName = "com.snapchat.android",
            appName = "Snapchat",
            category = "সোশ্যাল",
            isBlocked = false,
            isScheduled = false,
            isLimitEnabled = false,
            dailyLimitMinutes = 30,
            usedMinutesToday = 12,
            iconKey = "snapchat",
            accentHex = 0xFFFACC15,
            sortOrder = 4,
        ),
        ManagedAppEntity(
            packageName = "com.twitter.android",
            appName = "Twitter / X",
            category = "সোশ্যাল",
            isBlocked = false,
            isScheduled = false,
            isLimitEnabled = false,
            dailyLimitMinutes = 45,
            usedMinutesToday = 19,
            iconKey = "twitter",
            accentHex = 0xFF0F172A,
            sortOrder = 5,
        ),
        ManagedAppEntity(
            packageName = "com.android.chrome",
            appName = "Chrome",
            category = "ব্রাউজার",
            isBlocked = false,
            isScheduled = false,
            isLimitEnabled = true,
            dailyLimitMinutes = 60,
            usedMinutesToday = 5,
            iconKey = "chrome",
            accentHex = 0xFF2563EB,
            sortOrder = 6,
        ),
        ManagedAppEntity(
            packageName = "com.google.android.youtube",
            appName = "YouTube",
            category = "ভিডিও",
            isBlocked = false,
            isScheduled = false,
            isLimitEnabled = true,
            dailyLimitMinutes = 120,
            usedMinutesToday = 91,
            iconKey = "youtube",
            accentHex = 0xFFFF0000,
            sortOrder = 7,
        ),
        ManagedAppEntity(
            packageName = "com.alorpothe.app",
            appName = "Alor Pothe",
            category = "লাইফস্টাইল",
            isBlocked = false,
            isScheduled = true,
            isLimitEnabled = false,
            dailyLimitMinutes = 60,
            usedMinutesToday = 8,
            iconKey = "alor_pothe",
            accentHex = 0xFFF97316,
            sortOrder = 8,
        ),
        ManagedAppEntity(
            packageName = "com.nemo.vidmate",
            appName = "VidMate",
            category = "ডাউনলোডার",
            isBlocked = false,
            isScheduled = true,
            isLimitEnabled = false,
            dailyLimitMinutes = 30,
            usedMinutesToday = 15,
            iconKey = "vidmate",
            accentHex = 0xFFEF4444,
            sortOrder = 9,
        ),
        ManagedAppEntity(
            packageName = "com.adguard.android.contentblocker",
            appName = "AdGuard Content Blocker",
            category = "ইউটিলিটি",
            isBlocked = false,
            isScheduled = false,
            isLimitEnabled = false,
            dailyLimitMinutes = 60,
            usedMinutesToday = 2,
            iconKey = "adguard",
            accentHex = 0xFF16A34A,
            sortOrder = 10,
        ),
    )

    val settings: List<ProtectionSettingEntity> = listOf(
        ProtectionSettingEntity(
            settingKey = "app_protection",
            title = "App সুরক্ষা",
            subtitle = "অ্যাপ আনইনস্টল থেকে রক্ষা করুন",
            isEnabled = true,
            iconKey = "shield",
            iconBgHex = 0xFF0A4D2E,
            iconTintHex = 0xFF22C55E,
            sortOrder = 1,
        ),
        ProtectionSettingEntity(
            settingKey = "keyword_block",
            title = "4000+ Keyword Block",
            subtitle = "আপনার ব্রাউজিং এখন আরও নিরাপদ",
            isEnabled = true,
            iconKey = "globe",
            iconBgHex = 0xFF0A2E5C,
            iconTintHex = 0xFF38BDF8,
            sortOrder = 2,
        ),
        ProtectionSettingEntity(
            settingKey = "lock_mobile",
            title = "Lock Mobile",
            subtitle = "নির্ধারিত সময়সূচিতে ফোন স্বয়ংক্রিয় লক হবে",
            isEnabled = true,
            iconKey = "lock",
            iconBgHex = 0xFFFCE7EA,
            iconTintHex = 0xFF4B5563,
            sortOrder = 3,
        ),
        ProtectionSettingEntity(
            settingKey = "telegram_block",
            title = "Telegram Group & Search Block",
            subtitle = "প্রাপ্তবয়স্ক গ্রুপ ব্লক করুন",
            isEnabled = true,
            iconKey = "chat",
            iconBgHex = 0xFFFCE7EA,
            iconTintHex = 0xFF4B5563,
            sortOrder = 4,
        ),
        ProtectionSettingEntity(
            settingKey = "facebook_reels",
            title = "Facebook Reels",
            subtitle = "ফেসবুক রিলস ব্লক করুন",
            isEnabled = true,
            iconKey = "facebook",
            iconBgHex = 0xFF450A0A,
            iconTintHex = 0xFFFFFFFF,
            sortOrder = 5,
        ),
        ProtectionSettingEntity(
            settingKey = "instagram_reels",
            title = "Instagram Reels",
            subtitle = "ইনস্টাগ্রাম রিলস ব্লক করুন",
            isEnabled = true,
            iconKey = "instagram",
            iconBgHex = 0xFF450A0A,
            iconTintHex = 0xFFFFFFFF,
            sortOrder = 6,
        ),
        ProtectionSettingEntity(
            settingKey = "youtube_shorts",
            title = "YouTube Shorts",
            subtitle = "ইউটিউব শর্টস ব্লক করুন",
            isEnabled = true,
            iconKey = "youtube",
            iconBgHex = 0xFF450A0A,
            iconTintHex = 0xFFFFFFFF,
            sortOrder = 7,
        ),
    )

    val defaultSchedule = BlockScheduleEntity(
        id = 1,
        startHour = 9,
        startMinute = 15,
        endHour = 9,
        endMinute = 20,
        isActive = true,
        lastActivatedAt = 0L,
    )
}
