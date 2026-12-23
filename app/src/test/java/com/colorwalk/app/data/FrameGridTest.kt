package com.colorwalk.app.data

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class FrameGridTest {
    @Test fun gridExpansionRequiresUnlock() {
        val locked = ColorWalkState()
        assertEquals(listOf(3), locked.allowedGridSizes)
        assertNull(locked.resizeGrid(4))
        val unlocked = locked.copy(isAllUnlocked = true)
        val expanded = unlocked.resizeGrid(4)!!
        assertEquals(4, expanded.gridSize)
        assertEquals(16, expanded.cells.size)
        assertEquals(listOf(3, 4), expanded.allowedGridSizes)
        assertNull(expanded.resizeGrid(5))
    }

    @Test fun keepsPhotosAndCoordinatesDuringSwitches() {
        val originals = List(9) { CellData("photo$it", zoom = 1.5f) }
        val state = ColorWalkState(isAllUnlocked = true, cells = originals)
        val expanded = state.resizeGrid(4)!!
        assertEquals(originals[4], expanded.cells[5])
        assertEquals(originals[8], expanded.cells[10])
        assertNull(expanded.cells[15])
        assertEquals(state, expanded.resizeGrid(3))
        val moved = expanded.copy(cells = List(16) { i -> if (i == 15) CellData("extra") else null })
        assertEquals(listOf(CellData("extra")), moved.resizeGrid(3)!!.cells.filterNotNull())
        val full = expanded.copy(cells = List(16) { CellData("photo$it") })
        assertNull(full.resizeGrid(3))
    }

    @Test fun partialFrameAchievementWorksForBothSizes() {
        val today = LocalDate.of(2026, 12, 23)
        fun earned(card: CompletedCard) =
            achievements(listOf(card), today).first { it.title == "여백의 미" }.earned
        val full = CompletedCard("day", "crimson-red", today.toString(), "a", 16, 4, false)
        assertNull(earned(full))
        assertEquals(today, earned(full.copy(minPhotoCount = 9, hadPartialFrame = true)))
        assertNull(earned(full.copy(minPhotoCount = 9, hadPartialFrame = false)))
        assertEquals(today, earned(full.copy(minPhotoCount = 8, gridSize = 3, hadPartialFrame = null)))
        assertNull(earned(full.copy(minPhotoCount = 9, gridSize = 3, hadPartialFrame = null)))
    }
}
