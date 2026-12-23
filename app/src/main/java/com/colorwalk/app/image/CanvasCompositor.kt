package com.colorwalk.app.image

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.colorwalk.app.data.CellData
import java.io.File
import java.io.FileOutputStream

/**
 * 3×3 또는 4×4 프레임(사진 칸 + 단색 견본 칸)을 한 장의 1080x1080 PNG 로 합성합니다.
 *
 * 프로토타입의 CANVAS_COMPOSITOR 와 동일한 좌표/비율 계산을 사용합니다.
 *  - 출력 1080x1080, 외곽 여백 24px, 칸 간격 12px, 모서리 반경 16px
 *  - 빈 칸은 오늘의 견본 색(단색)
 *  - 사진 칸은 object-cover 방식 + 확대(zoom) + 위치 이동(offset) 그대로 드로잉
 */
class CanvasCompositor {

    fun render(cells: List<CellData?>, swatchHex: String, size: Int = OUTPUT_SIZE): Bitmap {
        val padding = 24f
        val gap = 12f
        val gridSize = when (cells.size) {
            9 -> 3
            16 -> 4
            else -> error("Unsupported frame size: ${cells.size}")
        }
        val cellSize = (size - padding * 2 - gap * (gridSize - 1)) / gridSize

        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        val swatchColor = runCatching { Color.parseColor(swatchHex) }.getOrDefault(Color.LTGRAY)
        val clipPath = Path()
        val destination = RectF()

        for (index in cells.indices) {
            val row = index / gridSize
            val col = index % gridSize
            val x = padding + col * (cellSize + gap)
            val y = padding + row * (cellSize + gap)

            clipPath.reset()
            clipPath.addRoundRect(
                RectF(x, y, x + cellSize, y + cellSize),
                CORNER_RADIUS,
                CORNER_RADIUS,
                Path.Direction.CW
            )

            canvas.save()
            canvas.clipPath(clipPath)

            val cell = cells.getOrNull(index)
            val photo = cell?.let { ImageDecoding.decodeBounded(it.imagePath, ImageStore.MAX_PHOTO_EDGE) }

            if (cell == null || photo == null) {
                // 사진이 없는 칸은 오늘의 견본 색(단색)으로 채움
                paint.color = swatchColor
                paint.style = Paint.Style.FILL
                canvas.drawRect(x, y, x + cellSize, y + cellSize, paint)
            } else {
                val imageRatio = photo.width.toFloat() / photo.height.toFloat()
                var drawWidth = cellSize
                var drawHeight = cellSize
                if (imageRatio > 1f) {
                    drawWidth = cellSize * imageRatio
                } else {
                    drawHeight = cellSize / imageRatio
                }

                drawWidth *= cell.zoom
                drawHeight *= cell.zoom

                val drawX = x + (cellSize - drawWidth) / 2f + cell.offsetX * cellSize
                val drawY = y + (cellSize - drawHeight) / 2f + cell.offsetY * cellSize

                destination.set(drawX, drawY, drawX + drawWidth, drawY + drawHeight)
                canvas.drawBitmap(photo, null, destination, paint)
                photo.recycle()
            }

            canvas.restore()
        }

        return bitmap
    }

    /** 합성 후 바로 PNG 파일로 저장합니다. */
    fun renderToFile(cells: List<CellData?>, swatchHex: String, target: File): Boolean {
        val bitmap = render(cells, swatchHex)
        return try {
            target.parentFile?.mkdirs()
            FileOutputStream(target).use { output ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
            }
            true
        } catch (t: Throwable) {
            false
        } finally {
            bitmap.recycle()
        }
    }

    companion object {
        /** 출력 이미지 해상도 (1080x1080) */
        const val OUTPUT_SIZE = 1080
        private const val CORNER_RADIUS = 16f
    }
}
