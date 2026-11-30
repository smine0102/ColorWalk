package com.colorwalk.app.ui.components

import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.colorwalk.app.image.ImageDecoding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 파일 경로 기반 이미지 캐시.
 * (Coil 같은 외부 라이브러리 없이 BitmapFactory 로만 디코딩 — 의존성 최소화)
 */
private object BitmapCache {

    private val cache = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun get(path: String, maxEdge: Int): Bitmap? {
        val key = "$path#$maxEdge"
        cache.get(key)?.let { return it }
        val decoded = ImageDecoding.decodeBounded(path, maxEdge) ?: return null
        cache.put(key, decoded)
        return decoded
    }

    fun clear() {
        cache.evictAll()
    }
}

/** 경로의 이미지를 비동기로 디코딩해 ImageBitmap 으로 돌려줍니다. */
@Composable
fun rememberFileBitmap(path: String?, maxEdge: Int = 1080): ImageBitmap? {
    val bitmap by produceState<ImageBitmap?>(
        initialValue = null,
        path,
        maxEdge
    ) {
        value = if (path == null) {
            null
        } else {
            withContext(Dispatchers.IO) {
                BitmapCache.get(path, maxEdge)?.asImageBitmap()
            }
        }
    }
    return bitmap
}

/** 로컬 파일 이미지를 그리는 간단한 컴포저블 */
@Composable
fun FileImage(
    path: String,
    contentScale: ContentScale = ContentScale.Crop,
    maxEdge: Int = 1080,
    modifier: Modifier = Modifier
) {
    val bitmap = rememberFileBitmap(path, maxEdge)
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(modifier.background(Color(0xFFEFEFEF)))
    }
}
