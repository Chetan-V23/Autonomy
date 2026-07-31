package com.autonomy.launcher.data.db

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class UsageEventRepositoryTest {

    private lateinit var fakeDao: FakeUsageEventDao
    private lateinit var repository: UsageEventRepository

    @Before
    fun setUp() {
        fakeDao = FakeUsageEventDao()
        repository = UsageEventRepository(fakeDao)
    }

    @Test
    fun testRecordEvent() = runTest {
        assertEquals(0, fakeDao.events.size)
        repository.recordEvent(UsageEventType.UNLOCK)
        assertEquals(1, fakeDao.events.size)
        assertEquals(UsageEventType.UNLOCK, fakeDao.events[0].type)
    }

    @Test
    fun testGetDailyUnlocksAndTotal() = runTest {
        val calendar = Calendar.getInstance()
        
        // Add 5 unlocks today
        val todayMs = calendar.timeInMillis
        for (i in 1..5) {
            fakeDao.insert(UsageEvent(type = UsageEventType.UNLOCK, timestamp = todayMs))
        }

        // Add 3 unlocks yesterday
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayMs = calendar.timeInMillis
        for (i in 1..3) {
            fakeDao.insert(UsageEvent(type = UsageEventType.UNLOCK, timestamp = yesterdayMs))
        }

        // Add 2 submissions yesterday (should not count as unlock)
        for (i in 1..2) {
            fakeDao.insert(UsageEvent(type = UsageEventType.SUBMISSION, timestamp = yesterdayMs))
        }

        // Add 4 unlocks 11 days ago (should not count in 10-day filter)
        calendar.add(Calendar.DAY_OF_YEAR, -10)
        val elevenDaysAgoMs = calendar.timeInMillis
        for (i in 1..4) {
            fakeDao.insert(UsageEvent(type = UsageEventType.UNLOCK, timestamp = elevenDaysAgoMs))
        }

        // Fetch unlocks for last 10 days
        val daily = repository.getDailyUnlocks(10)
        assertEquals(10, daily.size)

        // Today is daily[9], Yesterday is daily[8]
        assertEquals(5, daily[9].second)
        assertEquals(3, daily[8].second)
        // Others should be 0
        for (i in 0..7) {
            assertEquals(0, daily[i].second)
        }

        // Total unlocks in last 10 days should be 5 + 3 = 8
        val total = repository.getTotalUnlocks(10)
        assertEquals(8, total)
    }

    @Test
    fun testGetActiveDays() = runTest {
        // No events
        assertEquals(1, repository.getActiveDays(10))

        // Oldest event today
        val calendar = Calendar.getInstance()
        val todayMs = calendar.timeInMillis
        fakeDao.insert(UsageEvent(type = UsageEventType.UNLOCK, timestamp = todayMs))
        assertEquals(1, repository.getActiveDays(10))

        // Oldest event yesterday (2 calendar days active: yesterday and today)
        calendar.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayMs = calendar.timeInMillis
        fakeDao.insert(UsageEvent(type = UsageEventType.UNLOCK, timestamp = yesterdayMs))
        assertEquals(2, repository.getActiveDays(10))

        // Oldest event 12 days ago (active days should be coerced to max window of 10)
        calendar.add(Calendar.DAY_OF_YEAR, -11)
        val twelveDaysAgoMs = calendar.timeInMillis
        fakeDao.insert(UsageEvent(type = UsageEventType.UNLOCK, timestamp = twelveDaysAgoMs))
        assertEquals(10, repository.getActiveDays(10))
    }

    class FakeUsageEventDao : UsageEventDao {
        val events = mutableListOf<UsageEvent>()

        override suspend fun insert(event: UsageEvent) {
            events.add(event)
        }

        override suspend fun getCountByTypeAndDateRange(
            type: UsageEventType,
            startTimestamp: Long,
            endTimestamp: Long
        ): Int {
            return events.count { it.type == type && it.timestamp in startTimestamp..endTimestamp }
        }

        override suspend fun getDailyCountsByTypeAndDateRange(
            type: UsageEventType,
            startTimestamp: Long,
            endTimestamp: Long
        ): List<DailyCount> {
            val filtered = events.filter { it.type == type && it.timestamp in startTimestamp..endTimestamp }
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val grouped = filtered.groupBy { sdf.format(Date(it.timestamp)) }
            
            return grouped.map { (day, list) ->
                DailyCount(day, list.size)
            }.sortedBy { it.day }
        }

        override suspend fun getOldestEventTimestamp(): Long? {
            return events.map { it.timestamp }.minOrNull()
        }
    }
}
