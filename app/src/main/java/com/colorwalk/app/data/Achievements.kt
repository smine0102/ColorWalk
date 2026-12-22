package com.colorwalk.app.data

import java.time.LocalDate
import java.time.YearMonth

data class Achievement(
    val title: String,
    val description: String,
    val count: Int,
    val goal: Int,
    val earned: LocalDate?,
    val stages: List<Pair<Int, LocalDate?>> = emptyList()
) {
    val level: Int get() = if (stages.isEmpty()) {
        if (earned == null) 0 else 1
    } else stages.count { it.second != null }
}

fun achievements(
    cards: List<CompletedCard>,
    today: LocalDate,
    baseIds: Set<String> = ColorPalette.baseIds().toSet(),
    palette: Set<String> = COLOR_PALETTE.map { it.id }.toSet()
): List<Achievement> {
    val days = cards.asSequence()
        .filter { !it.id.startsWith("sample_") && it.colorId in palette && it.minPhotoCount != 0 }
        .mapNotNull { card ->
            runCatching { LocalDate.parse(card.date) }.getOrNull()?.let { it to card }
        }
        .distinctBy { it.first }
        .sortedBy { it.first }
        .toList()
    val colors = days.distinctBy { it.second.colorId }
    val basics = colors.filter { it.second.colorId in baseIds }
    val favorites = days.groupBy { it.second.colorId }.values
    val fifth = favorites.mapNotNull { it.getOrNull(4)?.first }.minOrNull()
    val space = days.firstOrNull { (it.second.minPhotoCount ?: 9) in 1..8 }?.first

    var streak = 0
    var week: LocalDate? = null
    var previous: LocalDate? = null
    for ((date, _) in days) {
        streak = if (previous?.plusDays(1) == date) streak + 1 else 1
        if (streak == 7 && week == null) week = date
        previous = date
    }
    if (previous != today && previous != today.minusDays(1)) streak = 0

    val months = days.groupingBy { YearMonth.from(it.first) }.eachCount()
    val fullMonth = months.keys.filter { months[it] == it.lengthOfMonth() }.minOrNull()
    val month = fullMonth ?: YearMonth.from(today)
    val stages = listOf(10, 30, 100).map { it to days.getOrNull(it - 1)?.first }
    val next = stages.firstOrNull { it.second == null }?.first ?: 100

    return listOf(
        Achievement("첫 번째 색", "첫 콜라주 완성", days.size, 1, days.firstOrNull()?.first),
        Achievement("일곱 빛의 시작", "기본 7색을 모두 모아 31색 열기",
            basics.size, baseIds.size, basics.getOrNull(baseIds.size - 1)?.first),
        Achievement("나만의 팔레트", "서로 다른 15색으로 작품 완성",
            colors.size, 15, colors.getOrNull(14)?.first),
        Achievement("스펙트럼 완성", "여러 달에 걸쳐 31색 모두 수집",
            colors.size, palette.size, colors.getOrNull(palette.size - 1)?.first),
        Achievement("일주일의 산책", "7일 연속으로 작품 완성",
            if (week != null) 7 else streak, 7, week),
        Achievement("한 달의 색", "${month.year}년 ${month.monthValue}월 매일 작품 완성",
            months[month] ?: 0, month.lengthOfMonth(), fullMonth?.atEndOfMonth()),
        Achievement("차곡차곡", "누적 작품 수에 따라 3단계로 성장",
            days.size, next, stages.last().second, stages),
        Achievement("좋아하는 색", "같은 색으로 서로 다른 5일에 작품 완성",
            favorites.maxOfOrNull { it.size } ?: 0, 5, fifth),
        Achievement("여백의 미", "사진과 단색 칸을 함께 담아 완성",
            if (space == null) 0 else 1, 1, space)
    )
}

fun newAchievements(before: List<Achievement>, after: List<Achievement>): List<String> =
    after.filterIndexed { i, item -> item.level > before[i].level }
        .map { if (it.stages.isEmpty()) it.title else "${it.title} ${it.level}단계" }
