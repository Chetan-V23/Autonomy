package com.autonomy.launcher.ui

import com.autonomy.launcher.data.WidgetCellEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class WidgetGridTest {

    @Test
    fun testWidgetCellEntryDataClass() {
        val entry = WidgetCellEntry(id = 101, cellX = 0, cellY = 0, spanX = 2, spanY = 2)
        assertEquals(101, entry.id)
        assertEquals(0, entry.cellX)
        assertEquals(0, entry.cellY)
        assertEquals(2, entry.spanX)
        assertEquals(2, entry.spanY)

        val updated = entry.copy(cellX = 2, spanX = 2)
        assertEquals(2, updated.cellX)
        assertEquals(entry.id, updated.id)
        assertNotEquals(entry, updated)
    }

    @Test
    fun testSerializationFormat() {
        val entry = WidgetCellEntry(101, 1, 2, 3, 4)
        val serialized = "${entry.id}:${entry.cellX}:${entry.cellY}:${entry.spanX}:${entry.spanY}"
        assertEquals("101:1:2:3:4", serialized)

        val parts = serialized.split(":")
        val deserialized = WidgetCellEntry(
            id = parts[0].toInt(),
            cellX = parts[1].toInt(),
            cellY = parts[2].toInt(),
            spanX = parts[3].toInt(),
            spanY = parts[4].toInt()
        )
        assertEquals(entry, deserialized)
    }
}
