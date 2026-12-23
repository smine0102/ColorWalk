package com.colorwalk.app.data

import java.time.LocalDate
import java.time.YearMonth

/** Monthly artwork uses fixed color slots, independent of capture dates. */
object MonthLayout {
    const val WIDTH = 1000
    const val HEADER = 108
    // Green -> yellow -> orange -> red/pink -> violet -> blue -> neutral.
    val colorIds = listOf(
        "forest-green", "olive-moss", "emerald", "mint-leaf", "pistachio", "lime-zest",
        "butter-cream", "lemon-yellow", "marigold", "apricot", "sunset-orange", "burnt-orange",
        "peach-blush", "coral-pink", "crimson-red", "scarlet-red", "rose-pink",
        "lilac", "lavender", "royal-purple", "plum", "periwinkle", "navy-dusk",
        "cobalt-blue", "cerulean", "sky-blue", "teal",
        "charcoal", "mist-gray", "warm-beige", "pure-white"
    )

    data class Square(val colorId: String, val x: Int, val y: Int, val size: Int)
    private val sizes = listOf(
        203, 179, 190, 207, 191, 209, 197, 183, 211, 188, 199, 205,
        184, 210, 196, 181, 207, 192, 209, 183, 198, 206, 180, 211,
        201, 187, 206, 195, 182, 210, 194
    )
    val photos: List<Square> = run {
        val ends = intArrayOf(HEADER + 12, HEADER, HEADER + 26, HEADER + 7)
        colorIds.mapIndexed { i, id ->
            val col = ends.indices.minByOrNull { ends[it] }!!
            val size = sizes[i]
            val square = Square(id, 78 + col * 213 + (211 - size) / 2, ends[col], size)
            ends[col] += size + 10 + (i % 3) * 4
            square
        }
    }
    val HEIGHT = photos.maxOf { it.y + it.size } + 42
    val swatches: List<Square> = photos.mapIndexed { i, p ->
        val size = listOf(46, 28, 37, 22, 52, 31)[i % 6]
        val y = (HEADER + 10 + i * (HEIGHT - HEADER - 70) / 30)
        val x = if (i % 2 == 0) 13 + i % 3 * 3 else WIDTH - size - 13 - i % 3 * 3
        Square(p.colorId, x, y, size)
    }

    /** Current month and the archive since the first real completed artwork, newest first. */
    fun availableMonths(cards: List<CompletedCard>, current: YearMonth): List<YearMonth> {
        val earliest = cards.asSequence()
            .filter { !it.id.startsWith("sample_") && it.minPhotoCount != 0 && it.colorId in colorIds }
            .mapNotNull { runCatching { YearMonth.from(LocalDate.parse(it.date)) }.getOrNull() }
            .minOrNull()?.let { minOf(it, current) } ?: current
        return generateSequence(current) { month ->
            if (month > earliest) month.minusMonths(1) else null
        }.toList()
    }

    /** Most recent real artwork per color in the selected calendar month. */
    fun records(cards: List<CompletedCard>, month: YearMonth): Map<String, CompletedCard> =
        cards.asSequence()
            .filter { !it.id.startsWith("sample_") && it.minPhotoCount != 0 && it.colorId in colorIds }
            .filter { runCatching { YearMonth.from(LocalDate.parse(it.date)) == month }.getOrDefault(false) }
            .sortedByDescending { it.date }
            .distinctBy { it.colorId }
            .associateBy { it.colorId }

    fun completedDays(cards: List<CompletedCard>, month: YearMonth): Int =
        cards.asSequence()
            .filter { !it.id.startsWith("sample_") && it.minPhotoCount != 0 && it.colorId in colorIds }
            .mapNotNull { runCatching { LocalDate.parse(it.date) }.getOrNull() }
            .filter { YearMonth.from(it) == month }
            .distinct().count()
}
