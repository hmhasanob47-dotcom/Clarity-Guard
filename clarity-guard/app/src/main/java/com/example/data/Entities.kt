package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "managed_apps")
data class ManagedAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val category: String,
    val isBlocked: Boolean = false,
    val isScheduled: Boolean = false,
    val isCustom: Boolean = false,
    val isLimitEnabled: Boolean = false,
    val dailyLimitMinutes: Int = 60,
    val usedMinutesToday: Int = 0,
    val iconKey: String = "app",
    val accentHex: Long = 0xFF1652C5,
    val sortOrder: Int = 0,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "protection_settings")
data class ProtectionSettingEntity(
    @PrimaryKey val settingKey: String,
    val title: String,
    val subtitle: String,
    val isEnabled: Boolean,
    val iconKey: String,
    val iconBgHex: Long,
    val iconTintHex: Long,
    val sortOrder: Int,
)

@Entity(tableName = "block_schedule")
data class BlockScheduleEntity(
    @PrimaryKey val id: Int = 1,
    val startHour: Int = 9,
    val startMinute: Int = 15,
    val endHour: Int = 9,
    val endMinute: Int = 20,
    val isActive: Boolean = false,
    val lastActivatedAt: Long = 0L,
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val label: String,
    val durationMinutes: Int,
    val startedAt: Long,
    val completedAt: Long = 0L,
    val wasCompleted: Boolean = false,
)

@Entity(tableName = "blocked_domains")
data class BlockedDomainEntity(
    @PrimaryKey val domain: String,
    val label: String = "",
    val isEnabled: Boolean = true,
    val addedAt: Long = System.currentTimeMillis(),
)
