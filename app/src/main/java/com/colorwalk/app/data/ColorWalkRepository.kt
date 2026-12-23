package com.colorwalk.app.data

import android.content.Context
import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** '완성' 처리 결과 */
data class CompleteOutcome(
    val state: ColorWalkState,
    val message: String
)

/**
 * ColorWalk 상태 저장소.
 *
 * - SharedPreferences + org.json 으로 앱 상태를 영속화합니다.
 * - 날짜가 바뀌면(YYYY-MM-DD) 프레임을 비우고 오늘의 색을 새로 추첨합니다.
 * - 7일 기본색 여정 -> 31색 전체 해금 -> 달력 월 기준 중복 없는 랜덤 순환.
 */
class ColorWalkRepository(private val context: Context) {

    private val prefs =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // ---------------------------------------------------------------- 날짜 유틸

    /** 오늘(또는 시뮬레이션 오프셋 적용) 날짜 문자열 YYYY-MM-DD */
    fun todayString(offsetDays: Int = 0): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, offsetDays)
        return SimpleDateFormat(DATE_PATTERN, Locale.US).format(calendar.time)
    }

    /** 화면 표기용 날짜 포맷 (YYYY. MM. DD) */
    fun formatDisplayDate(dateStr: String): String = dateStr.replace("-", ". ")

    /** YYYY-MM-DD -> YYYY-MM */
    fun monthKeyOf(dateStr: String): String = dateStr.take(7)

    // ---------------------------------------------------------------- 로드/저장

    fun freshState(offsetDays: Int = 0): ColorWalkState {
        val today = todayString(offsetDays)
        return ColorWalkState(
            simulatedDayOffset = offsetDays,
            currentDate = today,
            monthlyMonthKey = monthKeyOf(today),
            cells = List(9) { null }
        )
    }

    fun loadState(): ColorWalkState {
        val raw = prefs.getString(KEY_STATE, null) ?: return freshState()
        return try {
            fromJson(JSONObject(raw))
        } catch (t: Throwable) {
            Log.w(TAG, "저장된 상태를 읽지 못해 초기화합니다.", t)
            freshState()
        }
    }

    fun save(state: ColorWalkState) {
        try {
            prefs.edit().putString(KEY_STATE, toJson(state).toString()).apply()
        } catch (t: Throwable) {
            Log.w(TAG, "상태를 저장하지 못했습니다.", t)
        }
    }

    fun clearState() {
        prefs.edit().remove(KEY_STATE).apply()
    }

    // ------------------------------------------------------- 날짜 경계/추첨 로직

    /**
     * 날짜가 바뀌었거나 오늘의 색이 아직 없으면 새 컬러를 추첨합니다.
     * (프로토타입의 syncDateRollover 와 동일한 흐름)
     */
    fun syncDateRollover(state: ColorWalkState): ColorWalkState {
        var s = state

        val actualToday = todayString(s.simulatedDayOffset)
        val currentMonthKey = monthKeyOf(actualToday)

        // 달력 기준 월이 바뀌면 이번 달 사용 색상 목록을 초기화 (이월 없음)
        if (s.monthlyMonthKey != currentMonthKey) {
            s = s.copy(monthlyMonthKey = currentMonthKey, monthlyUsedColorIds = emptyList())
        }

        // 새 날이 되었거나 오늘 색상이 비어 있으면 새로 추첨
        if (s.currentDate != actualToday || s.todayColorId == null) {
            s = s.copy(
                currentDate = actualToday,
                hasCheckedToday = false,
                isTodayCompleted = false,
                cells = List(s.gridSize * s.gridSize) { null }
            )
            val (colorId, updated) = drawNextColorId(s)
            s = updated.copy(todayColorId = colorId)
        }

        save(s)
        return s
    }

    /**
     * 핵심 랜덤 추첨 알고리즘.
     *
     * [1단계] 7색 해금 전: 기본 7색 중 아직 완성하지 않은 색에서 중복 없이 랜덤 선택
     * [2단계] 31색 전체 해금 후: 이번 달(달력 기준)에 아직 나오지 않은 색 중 랜덤 선택
     */
    private fun drawNextColorId(state: ColorWalkState): Pair<String, ColorWalkState> {
        var s = state

        if (!s.isAllUnlocked) {
            val remainingBase = ColorPalette.base.filter { it.id !in s.completedBaseColorIds }
            if (remainingBase.isNotEmpty()) {
                return remainingBase.random().id to s
            }
            // 남은 기본색이 없으면 즉시 31색 해금 단계로 넘어갑니다.
            s = s.copy(isAllUnlocked = true)
        }

        var pool = COLOR_PALETTE.filter { it.id !in s.monthlyUsedColorIds }
        if (pool.isEmpty()) {
            // 예외 안전장치: 모든 색이 소진되면 풀 초기화
            s = s.copy(monthlyUsedColorIds = emptyList())
            pool = COLOR_PALETTE
        }
        return pool.random().id to s
    }

    /** 접근 가능한 색상 목록 (세로 스펙트럼 순서 유지) */
    fun unlockedColors(state: ColorWalkState): List<ColorSpec> =
        if (state.isAllUnlocked) COLOR_PALETTE else ColorPalette.base

    // ---------------------------------------------------------------- 액션들

    fun markCheckedToday(state: ColorWalkState): ColorWalkState =
        state.copy(hasCheckedToday = true)

    /**
     * '완성' 버튼 처리.
     * 1) 오늘 완성 표시
     * 2) 이번 달 등장 색 목록에 오늘 색 추가
     * 3) 기본 7색 여정 카운트 반영 및 31색 해금 판정
     * 4) 포토북 카드 저장 (같은 날 재완성 시 최신본으로 갱신)
     */
    fun completeFrame(state: ColorWalkState, compositePath: String): CompleteOutcome {
        var s = state
        val count = s.cells.count { it != null }
        if (count == 0) return CompleteOutcome(s, "사진을 한 장 이상 넣어 주세요.")
        val colorId = s.todayColorId ?: return CompleteOutcome(s, "오늘의 컬러가 아직 없습니다.")
        val colorSpec = ColorPalette.byId(colorId)

        s = s.copy(isTodayCompleted = true)

        if (colorId !in s.monthlyUsedColorIds) {
            s = s.copy(monthlyUsedColorIds = s.monthlyUsedColorIds + colorId)
        }

        var journeyCompleted = false
        var baseCounted = false

        if (!s.isAllUnlocked && colorSpec.isBase && colorId !in s.completedBaseColorIds) {
            s = s.copy(completedBaseColorIds = s.completedBaseColorIds + colorId)
            baseCounted = true
            if (s.completedBaseColorIds.size >= ColorPalette.BASE_JOURNEY_DAYS) {
                s = s.copy(isAllUnlocked = true)
                journeyCompleted = true
            }
        }

        // 포토북 카드 저장/갱신
        val newCard = CompletedCard(
            id = "${s.currentDate}_$colorId",
            colorId = colorId,
            date = s.currentDate,
            imagePath = compositePath,
            minPhotoCount = minOf(count, s.todayCard?.minPhotoCount ?: count),
            gridSize = s.gridSize,
            hadPartialFrame = s.todayCard?.hasPartialFrame == true || count < s.gridSize * s.gridSize
        )
        val existingIndex = s.completedCards.indexOfFirst {
            it.date == s.currentDate && it.colorId == colorId
        }
        val cards = s.completedCards.toMutableList()
        if (existingIndex >= 0) cards[existingIndex] = newCard else cards.add(0, newCard)
        s = s.copy(completedCards = cards)

        val message = when {
            journeyCompleted ->
                "🎉 7일 여정 완료! 31색과 4×4 프레임이 해금되었습니다!"
            baseCounted ->
                "완성되었습니다! (${s.completedBaseColorIds.size}/7일 달성)"
            else ->
                "오늘의 ColorWalk 프레임이 완성되었습니다!"
        }

        return CompleteOutcome(s, message)
    }

    /** 테스트용: 다음 날로 이동 */
    fun simulateNextDay(state: ColorWalkState): ColorWalkState =
        syncDateRollover(state.copy(simulatedDayOffset = state.simulatedDayOffset + 1))

    /** 테스트용: 31색 전체 즉시 해금 */
    fun unlockAllColors(state: ColorWalkState): ColorWalkState =
        state.copy(
            isAllUnlocked = true,
            completedBaseColorIds = ColorPalette.baseIds()
        )

    /** 테스트용: 현재 색상에 샘플 벽돌 카드 추가 */
    fun addSampleCard(state: ColorWalkState, compositePath: String): ColorWalkState {
        val colorId = state.todayColorId ?: return state
        val card = CompletedCard(
            id = "sample_${System.currentTimeMillis()}",
            colorId = colorId,
            date = todayString(state.simulatedDayOffset - (state.completedCards.size + 1)),
            imagePath = compositePath
        )
        return state.copy(completedCards = state.completedCards + card)
    }

    // -------------------------------------------------------------- JSON 변환

    private fun toJson(s: ColorWalkState): JSONObject = JSONObject().apply {
        put("simulatedDayOffset", s.simulatedDayOffset)
        put("currentDate", s.currentDate)
        put("hasCheckedToday", s.hasCheckedToday)
        put("todayColorId", s.todayColorId ?: JSONObject.NULL)
        put("isTodayCompleted", s.isTodayCompleted)
        put("completedBaseColorIds", JSONArray(s.completedBaseColorIds))
        put("isAllUnlocked", s.isAllUnlocked)
        put("gridSize", s.gridSize)
        put("monthlyMonthKey", s.monthlyMonthKey)
        put("monthlyUsedColorIds", JSONArray(s.monthlyUsedColorIds))
        put(
            "cells",
            JSONArray().apply {
                s.cells.forEach { cell ->
                    if (cell == null) {
                        put(JSONObject.NULL)
                    } else {
                        put(
                            JSONObject().apply {
                                put("imagePath", cell.imagePath)
                                put("zoom", cell.zoom.toDouble())
                                put("offsetX", cell.offsetX.toDouble())
                                put("offsetY", cell.offsetY.toDouble())
                            }
                        )
                    }
                }
            }
        )
        put(
            "completedCards",
            JSONArray().apply {
                s.completedCards.forEach { card ->
                    put(
                        JSONObject().apply {
                            put("id", card.id)
                            put("colorId", card.colorId)
                            put("date", card.date)
                            put("imagePath", card.imagePath)
                            card.minPhotoCount?.let { put("minPhotoCount", it) }
                            put("gridSize", card.gridSize)
                            card.hadPartialFrame?.let { put("hadPartialFrame", it) }
                        }
                    )
                }
            }
        )
    }

    private fun fromJson(o: JSONObject): ColorWalkState {
        // Existing installations have no gridSize key; their 3×3 data stays unchanged.
        val gridSize = if (o.optBoolean("isAllUnlocked", false) && o.optInt("gridSize", 3) == 4) 4 else 3
        val cells = MutableList<CellData?>(gridSize * gridSize) { null }
        val cellsJson = o.optJSONArray("cells")
        if (cellsJson != null) {
            val count = minOf(cells.size, cellsJson.length())
            for (i in 0 until count) {
                val cell = cellsJson.optJSONObject(i) ?: continue
                val path = cell.optString("imagePath", "")
                if (path.isEmpty()) continue
                cells[i] = CellData(
                    imagePath = path,
                    zoom = cell.optDouble("zoom", 1.0).toFloat().coerceIn(1f, 2.5f),
                    offsetX = cell.optDouble("offsetX", 0.0).toFloat().coerceIn(-0.5f, 0.5f),
                    offsetY = cell.optDouble("offsetY", 0.0).toFloat().coerceIn(-0.5f, 0.5f)
                )
            }
        }

        // 완성 카드 복원
        val cards = mutableListOf<CompletedCard>()
        val cardsJson = o.optJSONArray("completedCards")
        if (cardsJson != null) {
            for (i in 0 until cardsJson.length()) {
                val card = cardsJson.optJSONObject(i) ?: continue
                val colorId = card.optString("colorId", "")
                val imagePath = card.optString("imagePath", "")
                if (colorId.isEmpty() || imagePath.isEmpty()) continue
                cards.add(
                    CompletedCard(
                        id = card.optString("id", "${card.optString("date")}_$colorId"),
                        colorId = colorId,
                        date = card.optString("date", ""),
                        imagePath = imagePath,
                        minPhotoCount = card.optInt("minPhotoCount", -1).takeIf { it in 0..16 },
                        gridSize = if (card.optInt("gridSize", 3) == 4) 4 else 3,
                        hadPartialFrame = if (card.has("hadPartialFrame") && !card.isNull("hadPartialFrame"))
                            card.optBoolean("hadPartialFrame") else null
                    )
                )
            }
        }

        val today = o.optString("currentDate", "")
        return ColorWalkState(
            simulatedDayOffset = o.optInt("simulatedDayOffset", 0),
            currentDate = today,
            hasCheckedToday = o.optBoolean("hasCheckedToday", false),
            todayColorId = if (o.isNull("todayColorId")) null else o.optString("todayColorId", "").ifEmpty { null },
            isTodayCompleted = o.optBoolean("isTodayCompleted", false),
            completedBaseColorIds = o.optJSONArray("completedBaseColorIds").toStringList(),
            isAllUnlocked = o.optBoolean("isAllUnlocked", false),
            monthlyMonthKey = o.optString("monthlyMonthKey", monthKeyOf(today)),
            monthlyUsedColorIds = o.optJSONArray("monthlyUsedColorIds").toStringList(),
            cells = cells,
            completedCards = cards,
            gridSize = gridSize
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        val result = mutableListOf<String>()
        for (i in 0 until length()) {
            val value = optString(i, "")
            if (value.isNotEmpty()) result.add(value)
        }
        return result
    }

    companion object {
        private const val TAG = "ColorWalkRepository"
        private const val PREFS_NAME = "colorwalk_app_state_v1"
        private const val KEY_STATE = "colorwalk_app_state_v1"
        private const val DATE_PATTERN = "yyyy-MM-dd"
    }
}
