package com.colorwalk.app.ui

import android.app.Application
import com.colorwalk.app.data.achievements
import com.colorwalk.app.data.newAchievements
import java.time.LocalDate
import java.time.YearMonth
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.colorwalk.app.data.CellData
import com.colorwalk.app.data.ColorPalette
import com.colorwalk.app.data.ColorSpec
import com.colorwalk.app.data.ColorWalkRepository
import com.colorwalk.app.data.ColorWalkState
import com.colorwalk.app.data.CompletedCard
import com.colorwalk.app.image.CanvasCompositor
import com.colorwalk.app.image.ImageDecoding
import com.colorwalk.app.image.ImageStore
import com.colorwalk.app.image.MediaExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** 앱 내부 화면 (프로토타입의 5개 뷰) */
enum class ColorWalkScreen { Reveal, Frame, MyColors, Achievements, Settings, Month, MonthPreview }

/**
 * ColorWalk 의 화면 상태와 모든 액션을 담당합니다.
 */
class ColorWalkViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ColorWalkRepository(application)
    private val imageStore = ImageStore(application)
    private val compositor = CanvasCompositor()

    /** 앱 전체 상태 (로드 + 날짜 경계 처리) */
    var state by mutableStateOf(repository.syncDateRollover(repository.loadState()))
        private set

    /** 현재 화면 — 이미 오늘 Check! 를 눌렀다면 프레임 화면에서 시작 */
    var screen by mutableStateOf(
        if (state.hasCheckedToday) ColorWalkScreen.Frame else ColorWalkScreen.Reveal
    )
        private set

    /** 하단 토스트 메시지 */
    var message by mutableStateOf<String?>(null)
        private set

    /** 이미지 합성/저장 등 진행 중 여부 */
    var isBusy by mutableStateOf(false)
        private set

    /** My Colors 포토북에서 보고 있는 색상 ID */
    var selectedPhotobookColorId by mutableStateOf<String?>(null)
        private set

    /** 확대해서 보고 있는 완성 카드 */
    var detailCard by mutableStateOf<CompletedCard?>(null)
        private set

    // ------------------------------------------------------------- 파생 값

    val todayColor: ColorSpec get() = ColorPalette.byId(state.todayColorId)

    val displayDate: String get() = repository.formatDisplayDate(state.currentDate)

    fun formatDate(date: String): String = repository.formatDisplayDate(date)

    /** 카메라 앱이 결과를 기록할 임시 파일 (FileProvider 경유) */
    fun createCaptureFile(): File = imageStore.createCaptureFile()

    val unlockedColors: List<ColorSpec> get() = repository.unlockedColors(state)

    val todayCard: CompletedCard? get() = state.todayCard

    /** 포토북에서 현재 선택된 색상 (해금 목록 밖이면 오늘 색/첫 색으로 대체) */
    val photobookColor: ColorSpec
        get() {
            val colors = unlockedColors
            val selected = selectedPhotobookColorId
            return colors.firstOrNull { it.id == selected }
                ?: colors.firstOrNull { it.id == state.todayColorId }
                ?: colors.first()
        }

    fun cardCount(colorId: String): Int = state.cardCount(colorId)

    // ------------------------------------------------------------- 화면 이동

    fun checkToday() {
        state = repository.markCheckedToday(state)
        repository.save(state)
        screen = ColorWalkScreen.Frame
    }

    fun goHome() {
        screen = if (state.hasCheckedToday) ColorWalkScreen.Frame else ColorWalkScreen.Reveal
    }

    fun openMyColors(colorId: String? = null) {
        if (colorId != null) selectedPhotobookColorId = colorId
        screen = ColorWalkScreen.MyColors
    }

    var selectedMonth by mutableStateOf<YearMonth?>(null)
        private set

    fun openMonth(preview: Boolean = false, month: YearMonth? = null) {
        selectedMonth = month
        screen = if (preview) ColorWalkScreen.MonthPreview else ColorWalkScreen.Month
    }

    fun openAchievements() {
        screen = ColorWalkScreen.Achievements
    }

    fun openSettings() {
        screen = ColorWalkScreen.Settings
    }

    fun selectPhotobookColor(colorId: String) {
        selectedPhotobookColorId = colorId
    }

    fun openDetail(card: CompletedCard) {
        detailCard = card
    }

    fun closeDetail() {
        detailCard = null
    }

    /** 앱이 다시 활성화될 때 날짜 변경 여부를 반영합니다. */
    fun refreshDate() {
        val updated = repository.syncDateRollover(state)
        if (updated != state) {
            state = updated
        }
    }

    // ------------------------------------------------------------- 메시지

    fun showMessage(text: String) {
        message = text
    }

    fun clearMessage() {
        message = null
    }

    // ------------------------------------------------------------- 프레임 칸

    fun onGalleryPicked(index: Int, uri: Uri) {
        viewModelScope.launch {
            isBusy = true
            val path = withContext(Dispatchers.IO) { imageStore.importFromUri(uri) }
            isBusy = false
            if (path != null) {
                updateCell(index, CellData(imagePath = path))
            } else {
                message = "사진을 불러오지 못했습니다. 다른 사진을 선택해 주세요."
            }
        }
    }

    fun onCameraCaptured(index: Int, file: File) {
        viewModelScope.launch {
            isBusy = true
            val path = withContext(Dispatchers.IO) {
                imageStore.importFromFile(file, deleteSource = true)
            }
            isBusy = false
            if (path != null) {
                updateCell(index, CellData(imagePath = path))
            } else {
                message = "촬영한 사진을 저장하지 못했습니다."
            }
        }
    }

    fun applyEdit(index: Int, zoom: Float, offsetX: Float, offsetY: Float) {
        val existing = state.cells.getOrNull(index) ?: return
        updateCell(
            index,
            existing.copy(
                zoom = zoom.coerceIn(MIN_ZOOM, MAX_ZOOM),
                offsetX = offsetX.coerceIn(-0.5f, 0.5f),
                offsetY = offsetY.coerceIn(-0.5f, 0.5f)
            )
        )
    }

    fun clearCell(index: Int) {
        updateCell(index, null)
    }

    fun selectGridSize(size: Int) {
        if (isBusy || size == state.gridSize) return
        val updated = state.resizeGrid(size)
        if (updated == null) {
            message = if (size !in state.allowedGridSizes) "기본 7색을 완성하면 4×4가 해금됩니다."
                else "3×3으로 줄이려면 사진을 9장 이하로 줄여 주세요."
            return
        }
        state = updated
        repository.save(state)
        if (state.isTodayCompleted) message = "프레임을 변경했습니다. 다시 완성하면 새 프레임이 저장됩니다."
    }

    private fun updateCell(index: Int, cell: CellData?) {
        if (index !in state.cells.indices) return
        val previous = state.cells.getOrNull(index)
        val cells = state.cells.toMutableList()
        cells[index] = cell
        state = state.copy(cells = cells)
        repository.save(state)

        // 교체/비우기로 더 이상 쓰이지 않는 사진 파일 정리
        val oldPath = previous?.imagePath
        if (oldPath != null && oldPath != cell?.imagePath) {
            viewModelScope.launch(Dispatchers.IO) {
                runCatching { File(oldPath).delete() }
            }
        }
    }

    // ------------------------------------------------------------- 완성/저장/공유

    /** '완성' — 선택한 프레임을 1080x1080 PNG 로 합성하고 포토북에 기록합니다. */
    fun completeToday() {
        if (isBusy) return
        val colorId = state.todayColorId
        if (colorId == null) {
            message = "오늘의 컬러가 아직 없습니다."
            return
        }
        val cards = state.cells
        if (cards.none { it != null }) {
            message = "사진을 한 장 이상 넣어 주세요."
            return
        }
        val date = state.currentDate
        val swatchHex = todayColor.hex
        val previousPath = state.todayCard?.imagePath

        viewModelScope.launch {
            isBusy = true
            message = "${state.gridSize}×${state.gridSize} 프레임을 한 장의 사진으로 완성하는 중..."

            val target = withContext(Dispatchers.IO) { imageStore.compositeFile(date, colorId) }
            val rendered = withContext(Dispatchers.IO) {
                compositor.renderToFile(cards, swatchHex, target)
            }

            if (rendered && state.currentDate == date && state.todayColorId == colorId && state.cells == cards) {
                val today = LocalDate.parse(date)
                val wasUnlocked = state.isAllUnlocked
                val before = achievements(state.completedCards, today)
                val outcome = repository.completeFrame(state, target.absolutePath)
                state = outcome.state
                repository.save(state)
                val earned = newAchievements(before, achievements(state.completedCards, today))
                message = when {
                    !wasUnlocked && outcome.state.isAllUnlocked -> outcome.message
                    earned.isNotEmpty() -> "업적 달성 · " + earned.joinToString()
                    else -> outcome.message
                }

                // 재완성으로 교체된 이전 합성 이미지 삭제
                if (previousPath != null && previousPath != target.absolutePath) {
                    withContext(Dispatchers.IO) { runCatching { File(previousPath).delete() } }
                }
            } else {
                message = "이미지를 완성하지 못했습니다. 다시 시도해 주세요."
            }
            isBusy = false
        }
    }

    /** 완성 카드를 갤러리에 저장합니다. */
    fun saveCardToGallery(card: CompletedCard) {
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                ImageDecoding.decodeBounded(card.imagePath, CanvasCompositor.OUTPUT_SIZE)
            }
            if (bitmap == null) {
                message = "이미지 파일을 찾을 수 없습니다."
                return@launch
            }
            val fileName = "ColorWalk_${card.date}_${card.colorId}.png"
            val saved = withContext(Dispatchers.IO) {
                MediaExporter.saveToGallery(getApplication(), bitmap, fileName)
            }
            bitmap.recycle()
            message = if (saved) {
                "사진이 갤러리에 저장되었습니다."
            } else {
                "사진을 저장하지 못했습니다."
            }
        }
    }

    /** 완성 카드를 SNS 로 공유합니다. */
    fun shareCard(card: CompletedCard) {
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                ImageDecoding.decodeBounded(card.imagePath, CanvasCompositor.OUTPUT_SIZE)
            }
            if (bitmap == null) {
                message = "이미지 파일을 찾을 수 없습니다."
                return@launch
            }
            val colorName = ColorPalette.byId(card.colorId).name
            val shared = withContext(Dispatchers.IO) {
                MediaExporter.shareBitmap(
                    context = getApplication(),
                    bitmap = bitmap,
                    fileName = "colorwalk_${card.date}_${card.colorId}.png",
                    text = "오늘의 ColorWalk 기록 — $colorName"
                )
            }
            bitmap.recycle()
            if (!shared) {
                message = "공유할 수 있는 앱을 찾지 못했습니다."
            }
        }
    }

    // ------------------------------------------------------------- 테스트 컨트롤

    fun simulateNextDay() {
        state = repository.simulateNextDay(state)
        repository.save(state)
        message = "다음 날(${repository.formatDisplayDate(state.currentDate)})로 이동했습니다."
        screen = ColorWalkScreen.Reveal
    }

    fun unlockAllColors() {
        state = repository.unlockAllColors(state)
        repository.save(state)
        message = "31색과 4×4 프레임이 해금되었습니다!"
    }

    fun addSampleCard() {
        val colorId = state.todayColorId ?: return
        val swatchHex = ColorPalette.byId(colorId).hex
        val colorName = ColorPalette.byId(colorId).name
        viewModelScope.launch {
            val target = withContext(Dispatchers.IO) { imageStore.sampleCompositeFile() }
            val rendered = withContext(Dispatchers.IO) {
                compositor.renderToFile(List(9) { null }, swatchHex, target)
            }
            if (rendered) {
                state = repository.addSampleCard(state, target.absolutePath)
                repository.save(state)
                message = "$colorName 샘플 벽돌 카드가 추가되었습니다."
            } else {
                message = "샘플 카드를 만들지 못했습니다."
            }
        }
    }

    fun resetAll() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { imageStore.clearAll() }
            repository.clearState()
            state = repository.syncDateRollover(repository.freshState())
            selectedPhotobookColorId = null
            detailCard = null
            screen = ColorWalkScreen.Reveal
            message = "초기 상태로 리셋되었습니다."
        }
    }

    companion object {
        const val MIN_ZOOM = 1f
        const val MAX_ZOOM = 2.5f
    }
}
