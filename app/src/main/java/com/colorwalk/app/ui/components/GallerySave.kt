package com.colorwalk.app.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * 갤러리 저장 액션.
 * Android 10(Q) 이상은 권한이 필요 없고, Android 8~9 에서만 저장 권한을 요청합니다.
 */
@Composable
fun rememberGallerySaveAction(
    onSave: () -> Unit,
    onDenied: () -> Unit
): () -> Unit {
    val context = LocalContext.current
    val currentOnSave by rememberUpdatedState(onSave)
    val currentOnDenied by rememberUpdatedState(onDenied)
    var pending by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (pending) {
            pending = false
            if (granted) currentOnSave() else currentOnDenied()
        }
    }

    return remember(context) {
        {
            val needsPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) != PackageManager.PERMISSION_GRANTED

            if (needsPermission) {
                pending = true
                launcher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            } else {
                currentOnSave()
            }
        }
    }
}
