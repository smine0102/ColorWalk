package com.colorwalk.app.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import com.colorwalk.app.data.ColorPalette
import com.colorwalk.app.data.CompletedCard
import com.colorwalk.app.data.MonthLayout
import java.time.YearMonth

/** One renderer for screen preview and PNG export, with bounded image decoding. */
object MonthCompositor {
    fun render(context: Context, month: YearMonth, records: Map<String, CompletedCard>, demo: Boolean): Bitmap {
        val bitmap = Bitmap.createBitmap(MonthLayout.WIDTH, MonthLayout.HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawColor(Color.rgb(253, 251, 248))

        paint.color = Color.rgb(47, 43, 40)
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create("serif", Typeface.ITALIC)
        paint.textSize = 48f
        canvas.drawText("Months of Color", MonthLayout.WIDTH / 2f, 53f, paint)
        paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        paint.textSize = 24f
        canvas.drawText(if (demo) "Sample collection" else month.toString(), MonthLayout.WIDTH / 2f, 86f, paint)

        fun swatch(square: MonthLayout.Square) {
            paint.color = Color.parseColor(ColorPalette.byId(square.colorId).hex)
            canvas.drawRect(square.x.toFloat(), square.y.toFloat(),
                (square.x + square.size).toFloat(), (square.y + square.size).toFloat(), paint)
        }
        val atlas = if (demo) context.assets.open("month_preview.jpg").use { BitmapFactory.decodeStream(it) } else null
        try {
            MonthLayout.swatches.forEach(::swatch)
            MonthLayout.photos.forEachIndexed { index, square ->
                swatch(square)
                val dest = Rect(square.x, square.y, square.x + square.size, square.y + square.size)
                if (atlas != null) {
                    val tile = atlas.width / 6
                    val left = index % 6 * tile
                    val top = index / 6 * tile
                    canvas.drawBitmap(atlas, Rect(left, top, left + tile, top + tile), dest, paint)
                } else {
                    val card = records[square.colorId]
                    if (card != null) {
                        val photo = runCatching { ImageDecoding.decodeBounded(card.imagePath, square.size * 2) }.getOrNull()
                        if (photo != null) {
                            canvas.drawBitmap(photo, null, dest, paint)
                            photo.recycle()
                        }
                    }
                }
            }
        } finally {
            atlas?.recycle()
        }
        return bitmap
    }
}
