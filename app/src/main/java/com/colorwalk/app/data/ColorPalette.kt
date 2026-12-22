package com.colorwalk.app.data

import androidx.compose.ui.graphics.Color

/**
 * ColorWalk 색상 팔레트.
 *
 * 배열 순서 자체가 '세로 스펙트럼' 순서를 따릅니다.
 * Red -> Pink -> Orange -> Yellow -> Green -> Blue -> Purple -> White/Neutral
 *
 * 기본 7색(빨·주·노·초·파·보·흰)은 첫 7일 여정에서 하나씩 배정되고,
 * 7일 여정을 모두 마치면 31색 전체가 해금됩니다.
 */
data class ColorSpec(
    val id: String,
    val name: String,
    val hex: String,
    val isBase: Boolean
) {
    /** Compose에서 바로 쓸 수 있는 Color 값 */
    val color: Color get() = Color(android.graphics.Color.parseColor(hex))
}

/** 31색 전체 팔레트 (프로토타입 COLOR_PALETTE 와 동일한 순서/값) */
val COLOR_PALETTE: List<ColorSpec> = listOf(
    ColorSpec("scarlet-red", "Scarlet Red", "#D32F2F", false),
    ColorSpec("crimson-red", "Crimson Red", "#E53935", true),      // [기본 1] 빨
    ColorSpec("coral-pink", "Coral Pink", "#FF7043", false),
    ColorSpec("rose-pink", "Rose Pink", "#EC407A", false),
    ColorSpec("peach-blush", "Peach Blush", "#FFAB91", false),
    ColorSpec("burnt-orange", "Burnt Orange", "#E65100", false),
    ColorSpec("sunset-orange", "Sunset Orange", "#FB8C00", true),  // [기본 2] 주
    ColorSpec("apricot", "Apricot", "#FFB74D", false),
    ColorSpec("marigold", "Marigold", "#FFA000", false),
    ColorSpec("lemon-yellow", "Lemon Yellow", "#FDD835", true),    // [기본 3] 노
    ColorSpec("butter-cream", "Butter Cream", "#FFF59D", false),
    ColorSpec("lime-zest", "Lime Zest", "#C0CA33", false),
    ColorSpec("pistachio", "Pistachio", "#9CCC65", false),
    ColorSpec("mint-leaf", "Mint Leaf", "#66BB6A", false),
    ColorSpec("forest-green", "Forest Green", "#43A047", true),    // [기본 4] 초
    ColorSpec("emerald", "Emerald", "#00897B", false),
    ColorSpec("olive-moss", "Olive Moss", "#689F38", false),
    ColorSpec("teal", "Teal", "#00ACC1", false),
    ColorSpec("sky-blue", "Sky Blue", "#4FC3F7", false),
    ColorSpec("cerulean", "Cerulean", "#039BE5", false),
    ColorSpec("cobalt-blue", "Cobalt Blue", "#1E88E5", true),      // [기본 5] 파
    ColorSpec("navy-dusk", "Navy Dusk", "#283593", false),
    ColorSpec("periwinkle", "Periwinkle", "#7986CB", false),
    ColorSpec("lavender", "Lavender", "#B39DDB", false),
    ColorSpec("lilac", "Lilac", "#BA68C8", false),
    ColorSpec("royal-purple", "Royal Purple", "#8E24AA", true),    // [기본 6] 보
    ColorSpec("plum", "Plum", "#6A1B9A", false),
    ColorSpec("warm-beige", "Warm Beige", "#EFEBE9", false),
    ColorSpec("pure-white", "Pure White", "#F8F9FA", true),        // [기본 7] 흰
    ColorSpec("mist-gray", "Mist Gray", "#CFD8DC", false),
    ColorSpec("charcoal", "Charcoal", "#455A64", false)
)

/** 팔레트 조회 헬퍼 */
object ColorPalette {

    /** 기본 7색 */
    val base: List<ColorSpec> = COLOR_PALETTE.filter { it.isBase }

    /** 7일 여정 완료 기준 일수 */
    const val BASE_JOURNEY_DAYS: Int = 7

    /** id로 색상 조회 — 알 수 없는 id면 Lemon Yellow로 대체 (프로토타입과 동일) */
    fun byId(id: String?): ColorSpec =
        COLOR_PALETTE.firstOrNull { it.id == id } ?: COLOR_PALETTE[9]

    fun indexOf(id: String): Int = COLOR_PALETTE.indexOfFirst { it.id == id }

    fun baseIds(): List<String> = base.map { it.id }
}
