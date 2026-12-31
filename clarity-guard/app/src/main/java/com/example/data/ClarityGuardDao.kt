package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ClarityGuardDao {

    // Managed Apps
    @Query("SELECT * FROM managed_apps ORDER BY sortOrder ASC, addedAt DESC")
    fun observeAllApps(): Flow<List<ManagedAppEntity>>

    @Query("SELECT * FROM managed_apps WHERE packageName = :pkg LIMIT 1")
    suspend fun getAppByPackage(pkg: String): ManagedAppEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertApp(app: ManagedAppEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAppsIfAbsent(apps: List<ManagedAppEntity>)

    @Query("UPDATE managed_apps SET isBlocked = :blocked WHERE packageName = :pkg")
    suspend fun setAppBlocked(pkg: String, blocked: Boolean)

    @Query("UPDATE managed_apps SET isScheduled = :scheduled WHERE packageName = :pkg")
    suspend fun setAppScheduled(pkg: String, scheduled: Boolean)

    @Query("UPDATE managed_apps SET isLimitEnabled = :enabled WHERE packageName = :pkg")
    suspend fun setAppLimitEnabled(pkg: String, enabled: Boolean)

    @Query("UPDATE managed_apps SET dailyLimitMinutes = :minutes WHERE packageName = :pkg")
    suspend fun setAppDailyLimit(pkg: String, minutes: Int)

    @Query("UPDATE managed_apps SET usedMinutesToday = :minutes WHERE packageName = :pkg")
    suspend fun setAppUsedMinutes(pkg: String, minutes: Int)

    @Query("UPDATE managed_apps SET isBlocked = 1 WHERE isScheduled = 1")
    suspend fun blockAllScheduledApps()

    @Query("DELETE FROM managed_apps WHERE packageName = :pkg AND isCustom = 1")
    suspend fun deleteCustomApp(pkg: String)

    // Protection Settings
    @Query("SELECT * FROM protection_settings ORDER BY sortOrder ASC")
    fun observeProtectionSettings(): Flow<List<ProtectionSettingEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSettingsIfAbsent(settings: List<ProtectionSettingEntity>)

    @Query("UPDATE protection_settings SET isEnabled = :enabled WHERE settingKey = :key")
    suspend fun setProtectionEnabled(key: String, enabled: Boolean)

    // Block Schedule
    @Query("SELECT * FROM block_schedule WHERE id = 1")
    fun observeSchedule(): Flow<BlockScheduleEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedule(schedule: BlockScheduleEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertScheduleIfAbsent(schedule: BlockScheduleEntity)

    // Focus Sessions
    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC LIMIT 20")
    fun observeRecentFocusSessions(): Flow<List<FocusSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFocusSession(session: FocusSessionEntity): Long

    @Query("UPDATE focus_sessions SET wasCompleted = 1, completedAt = :completedAt WHERE id = :id")
    suspend fun markFocusCompleted(id: Long, completedAt: Long)

    @Query("SELECT COUNT(*) FROM managed_apps")
    suspend fun countApps(): Int

    @Query("SELECT COUNT(*) FROM protection_settings")
    suspend fun countSettings(): Int

    // Blocked Websites / Domains
    @Query("SELECT * FROM blocked_domains ORDER BY addedAt DESC")
    fun observeBlockedDomains(): Flow<List<BlockedDomainEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBlockedDomain(entity: BlockedDomainEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDomainsIfAbsent(domains: List<BlockedDomainEntity>)

    @Query("UPDATE blocked_domains SET isEnabled = :enabled WHERE domain = :domain")
    suspend fun setDomainEnabled(domain: String, enabled: Boolean)

    @Query("DELETE FROM blocked_domains WHERE domain = :domain")
    suspend fun deleteBlockedDomain(domain: String)

    @Query("SELECT COUNT(*) FROM blocked_domains")
    suspend fun countDomains(): Int
}
