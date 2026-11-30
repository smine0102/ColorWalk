package com.colorwalk.app.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.FileOutputStream

/**
 * 앱 내부 저장소의 이미지 파일을 관리합니다.
 *
 * - photos/     : 3x3 프레임 칸에 들어가는 사용자 사진
 * - composites/ : 완성된 1080x1080 합성 이미지
 *
 * 프로토타입이 localStorage에 base64 문자열을 넣었던 부분을 파일 경로로 대체했습니다.
 */
class ImageStore(private val context: Context) {

    private val photosDir: File
        get() = ensureDir(File(context.filesDir, DIR_PHOTOS))

    private val compositesDir: File
        get() = ensureDir(File(context.filesDir, DIR_COMPOSITES))

    private fun ensureDir(dir: File): File {
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /** 카메라 앱이 결과를 기록할 임시 파일 (FileProvider 경유) */
    fun createCaptureFile(): File {
        val dir = ensureDir(File(context.cacheDir, "camera"))
        return File(dir, "capture_${System.currentTimeMillis()}.jpg")
    }

    /** SNS 공유용 임시 파일 (cache/shared) */
    fun createShareFile(fileName: String): File {
        val dir = ensureDir(File(context.cacheDir, "shared"))
        dir.listFiles()?.forEach { it.delete() }
        return File(dir, fileName)
    }

    /** 완성 이미지 파일 경로 (재완성 시에도 항상 새 파일 — 이미지 캐시가 섞이지 않도록) */
    fun compositeFile(date: String, colorId: String): File =
        File(compositesDir, "${date}_${colorId}_${System.currentTimeMillis()}.png")

    /** 테스트용 샘플 카드 파일 */
    fun sampleCompositeFile(): File =
        File(compositesDir, "sample_${System.currentTimeMillis()}.png")

    /** 갤러리에서 고른 Uri 를 내부 사진 파일로 가져옵니다. */
    fun importFromUri(uri: Uri): String? {
        val temp = File(ensureDir(context.cacheDir), "import_${System.currentTimeMillis()}.jpg")
        return try {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            input.use { source ->
                FileOutputStream(temp).use { output -> source.copyTo(output) }
            }
            importFromFile(temp, deleteSource = true)
        } catch (t: Throwable) {
            null
        } finally {
            if (temp.exists()) temp.delete()
        }
    }

    /**
     * 사진 파일을 내부 저장소로 복사합니다. (EXIF 회전 보정 + 최대 1440px 축소)
     *
     * @param deleteSource true면 원본 임시 파일을 복사 후 삭제합니다.
     */
    fun importFromFile(source: File, deleteSource: Boolean = false): String? {
        return try {
            val decoded = ImageDecoding.decodeBounded(source.absolutePath, MAX_PHOTO_EDGE) ?: return null
            val rotated = applyExifRotation(decoded, source.absolutePath)
            if (rotated !== decoded) decoded.recycle()
            val scaled = ImageDecoding.scaleToMax(rotated, MAX_PHOTO_EDGE)
            if (scaled !== rotated) rotated.recycle()

            val target = File(photosDir, "photo_${System.currentTimeMillis()}_${(100..999).random()}.jpg")
            FileOutputStream(target).use { output ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 92, output)
            }
            scaled.recycle()
            target.absolutePath
        } catch (t: Throwable) {
            null
        } finally {
            if (deleteSource && source.exists()) source.delete()
        }
    }

    /** 앱이 만든 이미지 파일을 모두 삭제합니다. (초기화용) */
    fun clearAll() {
        photosDir.listFiles()?.forEach { it.delete() }
        compositesDir.listFiles()?.forEach { it.delete() }
        File(context.cacheDir, "camera").deleteRecursively()
        File(context.cacheDir, "shared").deleteRecursively()
    }

    private fun applyExifRotation(bitmap: Bitmap, path: String): Bitmap {
        val orientation = try {
            ExifInterface(path).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } catch (t: Throwable) {
            ExifInterface.ORIENTATION_NORMAL
        }

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            else -> return bitmap
        }

        return try {
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (t: Throwable) {
            bitmap
        }
    }

    companion object {
        private const val DIR_PHOTOS = "photos"
        private const val DIR_COMPOSITES = "composites"

        /** 프레임 칸에 들어가는 사진의 최대 변 길이 */
        const val MAX_PHOTO_EDGE = 1440
    }
}
