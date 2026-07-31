package com.autonomy.launcher.data.db

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class UsageEventRepository(private val dao: UsageEventDao) {

    suspend fun recordEvent(type: UsageEventType, timestamp: Long = System.currentTimeMillis()) {
        dao.insert(UsageEvent(type = type, timestamp = timestamp))
    }

    /**
     * Returns a list of daily unlocks for the last [days] days, ordered from oldest to newest.
     * Every day in the range is guaranteed to be present in the output list.
     */
    suspend fun getDailyUnlocks(days: Int): List<Pair<String, Int>> {
        val calendar = Calendar.getInstance()
        // Reset to end of today
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endTimestamp = calendar.timeInMillis

        // Go back [days - 1] days to start of that day
        calendar.add(Calendar.DAY_OF_YEAR, -(days - 1))
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTimestamp = calendar.timeInMillis

        val dailyCounts = dao.getDailyCountsByTypeAndDateRange(
            type = UsageEventType.UNLOCK,
            startTimestamp = startTimestamp,
            endTimestamp = endTimestamp
        )

        // Create a map for quick lookup
        val countMap = dailyCounts.associate { it.day to it.count }

        // Generate date entries for each day in range
        val sdfQuery = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val sdfDisplay = SimpleDateFormat("E", Locale.US) // e.g. "Mon", "Tue"

        val result = mutableListOf<Pair<String, Int>>()
        val dayCalendar = Calendar.getInstance()
        dayCalendar.timeInMillis = startTimestamp

        for (i in 0 until days) {
            val queryDateStr = sdfQuery.format(dayCalendar.time)
            val displayLabel = sdfDisplay.format(dayCalendar.time)
            val count = countMap[queryDateStr] ?: 0
            result.add(displayLabel to count)
            dayCalendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        return result
    }

    suspend fun getTotalUnlocks(days: Int): Int {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endTimestamp = calendar.timeInMillis

        calendar.add(Calendar.DAY_OF_YEAR, -(days - 1))
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startTimestamp = calendar.timeInMillis

        return dao.getCountByTypeAndDateRange(
            type = UsageEventType.UNLOCK,
            startTimestamp = startTimestamp,
            endTimestamp = endTimestamp
        )
    }

    suspend fun getOldestEventTimestamp(): Long? {
        return dao.getOldestEventTimestamp()
    }

    suspend fun getActiveDays(days: Int): Int {
        val oldestTimestamp = dao.getOldestEventTimestamp() ?: return 1
        val now = System.currentTimeMillis()
        
        val startCal = Calendar.getInstance().apply {
            timeInMillis = oldestTimestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endCal = Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        var daysDiff = 0
        if (startCal.before(endCal)) {
            while (startCal.before(endCal)) {
                startCal.add(Calendar.DAY_OF_YEAR, 1)
                daysDiff++
            }
        }
        
        val activeDays = daysDiff + 1
        return activeDays.coerceIn(1, days)
    }
}
