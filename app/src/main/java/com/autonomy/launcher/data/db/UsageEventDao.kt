package com.autonomy.launcher.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

data class DailyCount(
    val day: String,
    val count: Int
)

@Dao
interface UsageEventDao {
    @Insert
    suspend fun insert(event: UsageEvent)

    @Query("SELECT COUNT(*) FROM usage_events WHERE type = :type AND timestamp >= :startTimestamp AND timestamp <= :endTimestamp")
    suspend fun getCountByTypeAndDateRange(type: UsageEventType, startTimestamp: Long, endTimestamp: Long): Int

    @Query("SELECT date(timestamp / 1000, 'unixepoch', 'localtime') as day, COUNT(*) as count FROM usage_events WHERE type = :type AND timestamp >= :startTimestamp AND timestamp <= :endTimestamp GROUP BY day ORDER BY day ASC")
    suspend fun getDailyCountsByTypeAndDateRange(type: UsageEventType, startTimestamp: Long, endTimestamp: Long): List<DailyCount>

    @Query("SELECT MIN(timestamp) FROM usage_events")
    suspend fun getOldestEventTimestamp(): Long?
}
