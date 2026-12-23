package com.colorwalk.app.data

import org.junit.Assert.*
import org.junit.Test
import java.time.YearMonth

class MonthLayoutTest {
    @Test fun paletteAndStableCoordinates() {
        assertEquals(31, MonthLayout.photos.size)
        assertEquals(COLOR_PALETTE.map { it.id }.toSet(), MonthLayout.colorIds.toSet())
        assertEquals(31, MonthLayout.colorIds.distinct().size)
        assertEquals(MonthLayout.photos, MonthLayout.photos.sortedBy { it.y })
        assertTrue(MonthLayout.photos.map { it.size }.distinct().size > 5)
        assertTrue(MonthLayout.photos.minOf { it.size } > MonthLayout.swatches.maxOf { it.size } * 3)
    }
    @Test fun noOverlapAndInsideCanvas() {
        val squares = MonthLayout.photos + MonthLayout.swatches
        for ((i, a) in squares.withIndex()) {
            assertTrue(a.x >= 0 && a.y >= MonthLayout.HEADER)
            assertTrue(a.x + a.size <= MonthLayout.WIDTH && a.y + a.size <= MonthLayout.HEIGHT)
            for (b in squares.drop(i + 1)) {
                assertTrue("Overlap: $a $b", a.x + a.size <= b.x || b.x + b.size <= a.x ||
                    a.y + a.size <= b.y || b.y + b.size <= a.y)
            }
        }
    }
    @Test fun monthFilterRealRecordsAndLatestColor() {
        val cards = listOf(
            CompletedCard("1", "forest-green", "2024-02-01", "a", 1),
            CompletedCard("2", "forest-green", "2024-02-29", "b", 9),
            CompletedCard("3", "lemon-yellow", "2024-02-29", "c", 2),
            CompletedCard("sample_4", "teal", "2024-02-02", "d", 9),
            CompletedCard("5", "teal", "2024-03-01", "e", 9),
            CompletedCard("6", "pure-white", "2024-02-03", "f", 0),
            CompletedCard("7", "sky-blue", "2024-02-30", "g", 9)
        )
        val month = YearMonth.of(2024, 2)
        assertEquals(setOf("forest-green", "lemon-yellow"), MonthLayout.records(cards, month).keys)
        assertEquals("b", MonthLayout.records(cards, month)["forest-green"]?.imagePath)
        assertEquals(2, MonthLayout.completedDays(cards, month))
        assertEquals(1, MonthLayout.completedDays(cards, month.plusMonths(1)))
        assertTrue(MonthLayout.records(cards, month.minusMonths(1)).isEmpty())
    }
    @Test fun archiveIncludesCalendarMonthsAcrossYears() {
        val today = YearMonth.of(2026, 2)
        val cards = listOf(
            CompletedCard("1", "forest-green", "2025-12-01", "a", 1),
            CompletedCard("sample_2", "forest-green", "2025-01-01", "b", 9),
            CompletedCard("3", "teal", "2025-02-01", "c", 0),
            CompletedCard("4", "teal", "2026-04-01", "d", 2)
        )
        assertEquals(listOf("2026-02", "2026-01", "2025-12"),
            MonthLayout.availableMonths(cards, today).map { it.toString() })
        assertEquals(listOf(today), MonthLayout.availableMonths(emptyList(), today))
        assertEquals(listOf(today), MonthLayout.availableMonths(cards.drop(1), today))
    }
}
