package com.colorwalk.app.data

/**
 * 3×3 또는 4×4 프레임의 한 칸.
 *
 * 프로토타입은 dataURL(base64)을 localStorage에 저장했지만,
 * Android 에서는 내부 저장소 파일 경로(imagePath)만 보관합니다.
 *
 * @param imagePath 내부 저장소에 저장된 사진 파일의 절대 경로
 * @param zoom 1.0x ~ 2.5x 확대 비율
 * @param offsetX 칸 크기 대비 가로 이동 비율 (-0.5 ~ 0.5)
 * @param offsetY 칸 크기 대비 세로 이동 비율 (-0.5 ~ 0.5)
 */
data class CellData(
    val imagePath: String,
    val zoom: Float = 1f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f
)

/**
 * 완성된 프레임 카드 (My Colors 포토북의 벽돌 한 장).
 *
 * @param imagePath 내부 저장소에 저장된 합성 PNG 경로
 */
data class CompletedCard(
    val id: String,
    val colorId: String,
    val date: String,
    val imagePath: String,
    // 재완성해도 여백의 미를 유지한다. 기존 카드의 사진 수는 알 수 없다.
    val minPhotoCount: Int? = null,
    val gridSize: Int = 3,
    val hadPartialFrame: Boolean? = null
) {
    // Older records predate the explicit flag and were always 3×3.
    val hasPartialFrame: Boolean
        get() = hadPartialFrame ?: ((minPhotoCount ?: (gridSize * gridSize)) in 1 until (gridSize * gridSize))
}

/**
 * 앱 전체 상태. SharedPreferences(JSON) 로 영속화됩니다.
 */
data class ColorWalkState(
    /** 테스트용 날짜 오프셋 (일) */
    val simulatedDayOffset: Int = 0,
    /** 현재 활성화된 날짜 (YYYY-MM-DD) */
    val currentDate: String = "",
    /** 오늘 Check! 버튼을 눌렀는지 */
    val hasCheckedToday: Boolean = false,
    /** 오늘 배정된 색상 ID */
    val todayColorId: String? = null,
    /** 오늘 '완성' 버튼을 눌렀는지 */
    val isTodayCompleted: Boolean = false,
    /** 1단계(첫 7일)에서 완성한 기본 7색 ID 목록 */
    val completedBaseColorIds: List<String> = emptyList(),
    /** 31색 전체 해금 여부 */
    val isAllUnlocked: Boolean = false,
    /** 달력 월 추적 키 (YYYY-MM) */
    val monthlyMonthKey: String = "",
    /** 이번 달에 이미 등장한 색상 ID 목록 (달력 기준 리셋) */
    val monthlyUsedColorIds: List<String> = emptyList(),
    /** 현재 프레임 데이터 (9칸 또는 16칸) */
    val cells: List<CellData?> = List(9) { null },
    /** 완성된 프레임 기록 */
    val completedCards: List<CompletedCard> = emptyList(),
    val gridSize: Int = 3
) {
    val allowedGridSizes: List<Int> get() = if (isAllUnlocked) listOf(3, 4) else listOf(3)

    /** Return null if the requested layout would discard photos or is locked. */
    fun resizeGrid(newSize: Int): ColorWalkState? {
        if (newSize !in allowedGridSizes) return null
        if (newSize == gridSize) return this
        if (cells.count { it != null } > newSize * newSize) return null
        val resized = MutableList<CellData?>(newSize * newSize) { null }
        if (newSize > gridSize) {
            cells.forEachIndexed { index, cell ->
                resized[index / gridSize * newSize + index % gridSize] = cell
            }
        } else {
            // Preserve positions in the overlapping area, then move any overflow into empty slots.
            val overflow = mutableListOf<CellData>()
            cells.forEachIndexed { index, cell ->
                if (cell != null) {
                    val row = index / gridSize
                    val col = index % gridSize
                    if (row < newSize && col < newSize) resized[row * newSize + col] = cell
                    else overflow.add(cell)
                }
            }
            overflow.forEach { cell -> resized[resized.indexOfFirst { it == null }] = cell }
        }
        return copy(cells = resized, gridSize = newSize)
    }
    /** 해당 색상으로 완성된 카드 수 */
    fun cardCount(colorId: String): Int = completedCards.count { it.colorId == colorId }

    /** 오늘 날짜 + 오늘 색상으로 저장된 카드 */
    val todayCard: CompletedCard?
        get() = completedCards.firstOrNull { it.date == currentDate && it.colorId == todayColorId }

    /** 진행도 (0 ~ 7) */
    val baseProgress: Int get() = completedBaseColorIds.size.coerceAtMost(ColorPalette.BASE_JOURNEY_DAYS)

    companion object {
        fun empty(currentDate: String, monthKey: String): ColorWalkState =
            ColorWalkState(
                currentDate = currentDate,
                monthlyMonthKey = monthKey,
                cells = List(9) { null },
                completedCards = emptyList()
            )
    }
}
