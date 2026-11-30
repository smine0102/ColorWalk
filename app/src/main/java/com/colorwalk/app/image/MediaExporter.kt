package com.colorwalk.app.image

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/**
 * 완성 이미지를 갤러리에 저장하거나 SNS 로 공유합니다.
 */
object MediaExporter {

    /** 갤러리(Pictures/ColorWalk)에 PNG 로 저장합니다. */
    fun saveToGallery(context: Context, bitmap: Bitmap, displayName: String): Boolean {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/ColorWalk"
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val collection: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        return try {
            val uri = resolver.insert(collection, values) ?: return false
            resolver.openOutputStream(uri)?.use { output ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
            } ?: return false

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val clear = ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                }
                resolver.update(uri, clear, null, null)
            }
            true
        } catch (t: Throwable) {
            false
        }
    }

    /**
     * FileProvider + Intent.ACTION_SEND 로 이미지를 공유합니다.
     * 앱 컨텍스트에서도 실행할 수 있도록 NEW_TASK 플래그를 사용합니다.
     */
    fun shareBitmap(
        context: Context,
        bitmap: Bitmap,
        fileName: String,
        text: String,
        chooserTitle: String = "ColorWalk 공유"
    ): Boolean {
        return try {
            val dir = File(context.cacheDir, "shared")
            if (!dir.exists()) dir.mkdirs()
            dir.listFiles()?.forEach { it.delete() }

            val file = File(dir, fileName)
            FileOutputStream(file).use { output ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, text)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(chooser)
            true
        } catch (t: Throwable) {
            false
        }
    }
}
