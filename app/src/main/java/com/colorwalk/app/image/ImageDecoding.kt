package com.colorwalk.app.image

import android.graphics.Bitmap
import android.graphics.BitmapFactory

/**
 * 파일에서 메모리를 고려해 비트맵을 디코딩합니다.
 * (inSampleSize 로 큰 사진을 줄인 뒤, 최대 변 길이에 맞춰 스케일)
 */
object ImageDecoding {

    fun decodeBounded(path: String, maxEdge: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        val longest = maxOf(bounds.outWidth, bounds.outHeight)
        while (longest / (sampleSize * 2) >= maxEdge) {
            sampleSize *= 2
        }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeFile(path, options) ?: return null
        return scaleToMax(decoded, maxEdge)
    }

    /** 최대 변 길이에 맞춰 비율 유지 축소 (이미 작으면 그대로 반환) */
    fun scaleToMax(bitmap: Bitmap, maxEdge: Int): Bitmap {
        val longest = maxOf(bitmap.width, bitmap.height)
        if (longest <= maxEdge) return bitmap
        val scale = maxEdge.toFloat() / longest
        val width = (bitmap.width * scale).toInt().coerceAtLeast(1)
        val height = (bitmap.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }
}
