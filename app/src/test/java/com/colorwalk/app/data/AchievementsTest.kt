package com.colorwalk.app.data

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class AchievementsTest {
    private val start = LocalDate.of(2024, 2, 1)
    private val colors = ColorPalette.baseIds() + COLOR_PALETTE.filterNot { it.isBase }.map { it.id }

    private fun cards(n: Int, from: LocalDate = start) = List(n) {
        CompletedCard("id$it", colors[it % colors.size], from.plusDays(it.toLong()).toString(), "", 9)
    }

    private fun report(list: List<CompletedCard>, today: LocalDate = start) =
        achievements(list, today).associateBy { it.title }

    @Test fun oldCardsAndSamples() {
        val first = cards(1).single()
        val old = first.copy(minPhotoCount = null)
        val sample = first.copy(id = "sample_1", minPhotoCount = 1)
        val empty = report(listOf(sample, first.copy(minPhotoCount = 0)))
        assertEquals(9, empty.size)
        assertTrue(empty.values.all { it.level == 0 })
        assertEquals(start, report(listOf(old)).getValue("첫 번째 색").earned)
        assertNull(report(listOf(old)).getValue("여백의 미").earned)
        for (n in 1..8) {
            val card = first.copy(minPhotoCount = n)
            assertEquals(start, report(listOf(card)).getValue("여백의 미").earned)
        }
    }

    @Test fun paletteAcrossMonths() {
        val result = report(cards(31).reversed())
        assertEquals(start.plusDays(6), result.getValue("일곱 빛의 시작").earned)
        assertEquals(start.plusDays(14), result.getValue("나만의 팔레트").earned)
        assertEquals(start.plusDays(30), result.getValue("스펙트럼 완성").earned)
        assertNull(report(cards(30)).getValue("스펙트럼 완성").earned)
    }

    @Test fun calendarMonths() {
        for (date in listOf(start, start.minusYears(1), start.plusMonths(1), start.plusMonths(2))) {
            val all = cards(date.lengthOfMonth(), date)
            assertNull(report(all.drop(1) + all.last(), date).getValue("한 달의 색").earned)
            assertEquals(date.plusMonths(1).minusDays(1),
                report(all, date.plusMonths(1)).getValue("한 달의 색").earned)
        }
    }

    @Test fun weekAcrossYearsAndGaps() {
        val from = LocalDate.of(2024, 12, 29)
        val all = cards(7, from)
        assertEquals(from.plusDays(6), report(all, from.plusMonths(2)).getValue("일주일의 산책").earned)
        val gap = all.filterIndexed { i, _ -> i != 3 }
        assertEquals(3, report(gap, from.plusDays(7)).getValue("일주일의 산책").count)
        assertEquals(0, report(gap, from.plusDays(8)).getValue("일주일의 산책").count)
    }

    @Test fun favoriteCountsDistinctDays() {
        val list = cards(5).map { it.copy(colorId = colors.first()) }
        assertNull(report(list.drop(1) + list.last()).getValue("좋아하는 색").earned)
        assertEquals(start.plusDays(4), report(list).getValue("좋아하는 색").earned)
    }

    @Test fun milestonesOnlyNotifyOnce() {
        listOf(10, 30, 100).forEachIndexed { i, n ->
            val before = achievements(cards(n - 1), start)
            val after = achievements(cards(n), start)
            assertTrue("차곡차곡 ${i + 1}단계" in newAchievements(before, after))
            assertTrue(newAchievements(after, after).isEmpty())
            assertEquals(start.plusDays(n - 1L), after.single { it.title == "차곡차곡" }.stages[i].second)
        }
    }
}
