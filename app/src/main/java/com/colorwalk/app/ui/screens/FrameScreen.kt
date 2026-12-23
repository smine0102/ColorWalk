package com.colorwalk.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.colorwalk.app.data.CellData
import com.colorwalk.app.data.ColorSpec
import com.colorwalk.app.data.ColorWalkState
import com.colorwalk.app.ui.components.FileImage
import com.colorwalk.app.ui.components.rememberGallerySaveAction
import com.colorwalk.app.ui.theme.BorderSoft
import com.colorwalk.app.ui.theme.HandFontFamily
import com.colorwalk.app.ui.theme.InkDark
import com.colorwalk.app.ui.theme.Neutral200
import com.colorwalk.app.ui.theme.Neutral300
import com.colorwalk.app.ui.theme.Neutral400
import com.colorwalk.app.ui.theme.Neutral500
import com.colorwalk.app.ui.theme.Neutral600
import com.colorwalk.app.ui.theme.Neutral700
import com.colorwalk.app.ui.theme.Paper
import java.io.File
import java.util.Locale

/**
 * [VIEW B] 3×3 / 4×4 프레임 촬영 및 완성 화면
 */
@Composable
fun FrameScreen(
    state: ColorWalkState,
    colorSpec: ColorSpec,
    displayDate: String,
    isBusy: Boolean,
    onCreateCaptureFile: () -> File,
    onGalleryPicked: (Int, Uri) -> Unit,
    onCameraCaptured: (Int, File) -> Unit,
    onApplyEdit: (Int, Float, Float, Float) -> Unit,
    onClearCell: (Int) -> Unit,
    onSelectGridSize: (Int) -> Unit,
    onComplete: () -> Unit,
    onSaveToday: () -> Unit,
    onShareToday: () -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var pendingIndex by remember { mutableStateOf<Int?>(null) }
    var showSourceChooser by remember { mutableStateOf(false) }
    var editIndex by remember { mutableStateOf<Int?>(null) }
    var cameraIndex by remember { mutableStateOf<Int?>(null) }
    var cameraFile by remember { mutableStateOf<File?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        val index = pendingIndex
        pendingIndex = null
        if (uri != null && index != null) onGalleryPicked(index, uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val file = cameraFile
        val index = cameraIndex
        cameraFile = null
        cameraIndex = null
        if (file != null) {
            if (success && index != null) {
                onCameraCaptured(index, file)
            } else {
                file.delete()
            }
        }
    }

    fun openCamera(index: Int) {
        val file = onCreateCaptureFile()
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            cameraFile = file
            cameraIndex = index
            cameraLauncher.launch(uri)
        } catch (t: Throwable) {
            file.delete()
            cameraFile = null
            cameraIndex = null
            onMessage("카메라 앱을 실행할 수 없습니다.")
        }
    }

    fun onCellTap(index: Int) {
        if (isBusy) return
        pendingIndex = index
        if (state.cells.getOrNull(index) == null) {
            showSourceChooser = true
        } else {
            editIndex = index
        }
    }

    val saveAction = rememberGallerySaveAction(
        onSave = onSaveToday,
        onDenied = { onMessage("사진을 저장하려면 저장 권한이 필요합니다.") }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // 날짜 + 상태 배지
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = displayDate,
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Medium,
                color = Neutral400
            )
            StatusPill(completed = state.isTodayCompleted)
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 오늘의 컬러
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(colorSpec.color)
                    .border(1.dp, Color.Black.copy(alpha = 0.15f), CircleShape)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = colorSpec.name,
                fontFamily = HandFontFamily,
                fontSize = 36.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Bold,
                color = InkDark
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Layout choice is available immediately after collecting the seven base colors.
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (size in listOf(3, 4)) {
                val selected = state.gridSize == size
                OutlinedButton(
                    onClick = { onSelectGridSize(size) },
                    enabled = !isBusy && !selected && size in state.allowedGridSizes,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = InkDark,
                        disabledContainerColor = if (selected) InkDark else Color.Transparent,
                        disabledContentColor = if (selected) Color.White else Neutral400
                    )
                ) {
                    Text(if (size == 4 && !state.isAllUnlocked) "4×4 🔒" else "${size}×$size",
                        fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        if (!state.isAllUnlocked) {
            Text("기본 7색 완성 시 4×4 프레임 해금 (${state.baseProgress}/7)",
                fontSize = 12.sp, color = Neutral500)
        }
        Spacer(modifier = Modifier.height(10.dp))

        // 선택한 프레임
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp)
                .align(Alignment.CenterHorizontally)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .border(1.5.dp, Color(0xFF222222), RoundedCornerShape(12.dp))
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (row in 0 until state.gridSize) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (col in 0 until state.gridSize) {
                            val index = row * state.gridSize + col
                            FrameCellView(
                                cell = state.cells.getOrNull(index),
                                color = colorSpec.color,
                                onClick = { onCellTap(index) },
                                showAddIndicator = !state.isTodayCompleted,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "빈 색깔 칸을 눌러 촬영하거나, 찍은 칸을 눌러 편집하세요",
                fontSize = 12.sp,
                color = Neutral400,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 완성 버튼
        Button(
            onClick = onComplete,
            enabled = !isBusy,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = InkDark,
                contentColor = Color.White,
                disabledContainerColor = Neutral300,
                disabledContentColor = Color.White
            )
        ) {
            Text(
                text = if (state.isTodayCompleted) {
                    "다시 완성하기 (업데이트)"
                } else {
                    "완성"
                },
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // 완성 후 저장/공유
        if (state.isTodayCompleted) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { saveAction() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, InkDark),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Color.White,
                        contentColor = InkDark
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "사진으로 저장", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = onShareToday,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = InkDark,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "SNS에 공유", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    // ---------------------------------------------------------- 사진 가져오기 선택
    if (showSourceChooser) {
        SourceChooserDialog(
            onDismiss = { showSourceChooser = false },
            onCamera = {
                showSourceChooser = false
                pendingIndex?.let { openCamera(it) }
            },
            onGallery = {
                showSourceChooser = false
                galleryLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }
        )
    }

    // ---------------------------------------------------------------- 칸 편집 모달
    val editingIndex = editIndex
    val editingCell = editingIndex?.let { state.cells.getOrNull(it) }
    if (editingIndex != null && editingCell != null) {
        CellEditDialog(
            imagePath = editingCell.imagePath,
            swatchColor = colorSpec.color,
            initialZoom = editingCell.zoom,
            initialOffsetX = editingCell.offsetX,
            initialOffsetY = editingCell.offsetY,
            onDismiss = { editIndex = null },
            onRetake = {
                editIndex = null
                pendingIndex = editingIndex
                showSourceChooser = true
            },
            onClear = {
                onClearCell(editingIndex)
                editIndex = null
            },
            onApply = { zoom, offsetX, offsetY ->
                onApplyEdit(editingIndex, zoom, offsetX, offsetY)
                editIndex = null
            }
        )
    }
}

// ---------------------------------------------------------------------------- 부품

@Composable
private fun StatusPill(completed: Boolean) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (completed) InkDark else Neutral200.copy(alpha = 0.7f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = if (completed) "오늘 완성됨 ✓" else "수집 중",
            fontSize = 11.sp,
            fontWeight = if (completed) FontWeight.SemiBold else FontWeight.Medium,
            color = if (completed) Color.White else Neutral600
        )
    }
}

@Composable
private fun FrameCellView(
    cell: CellData?,
    color: Color,
    onClick: () -> Unit,
    showAddIndicator: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color)
            .border(1.dp, Color.Black.copy(alpha = 0.10f), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
    ) {
        if (cell != null) {
            FileImage(
                path = cell.imagePath,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = cell.zoom
                        scaleY = cell.zoom
                        translationX = cell.offsetX * size.width
                        translationY = cell.offsetY * size.height
                    }
            )
        } else if (showAddIndicator) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White.copy(alpha = 0.75f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark.copy(alpha = 0.55f)
                )
            }
        }
    }
}

@Composable
private fun SourceChooserDialog(
    onDismiss: () -> Unit,
    onCamera: () -> Unit,
    onGallery: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.88f),
            shape = RoundedCornerShape(24.dp),
            color = Paper,
            border = BorderStroke(1.dp, BorderSoft)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "사진 채우기",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
                Text(
                    text = "빈 칸에 넣을 사진을 가져올 방법을 선택하세요.",
                    fontSize = 12.sp,
                    color = Neutral500
                )

                ChooserRow(text = "📷  카메라로 촬영", onClick = onCamera)
                ChooserRow(text = "🖼  갤러리에서 선택", onClick = onGallery)

                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "취소", fontSize = 13.sp, color = Neutral500)
                }
            }
        }
    }
}

@Composable
private fun ChooserRow(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(1.dp, Neutral300, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp)
    ) {
        Text(text = text, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Neutral700)
    }
}

@Composable
private fun CellEditDialog(
    imagePath: String,
    swatchColor: Color,
    initialZoom: Float,
    initialOffsetX: Float,
    initialOffsetY: Float,
    onDismiss: () -> Unit,
    onRetake: () -> Unit,
    onClear: () -> Unit,
    onApply: (Float, Float, Float) -> Unit
) {
    var zoom by remember { mutableFloatStateOf(initialZoom) }
    var offsetX by remember { mutableFloatStateOf(initialOffsetX) }
    var offsetY by remember { mutableFloatStateOf(initialOffsetY) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.9f),
            shape = RoundedCornerShape(24.dp),
            color = Paper,
            border = BorderStroke(1.dp, BorderSoft)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "칸 편집",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkDark,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "닫기",
                            tint = Neutral400
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 정사각형 크롭 미리보기 (드래그로 위치 이동)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(swatchColor)
                        .border(2.dp, InkDark, RoundedCornerShape(16.dp))
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val width = size.width.toFloat().coerceAtLeast(1f)
                                val height = size.height.toFloat().coerceAtLeast(1f)
                                offsetX = (offsetX + dragAmount.x / width).coerceIn(-0.5f, 0.5f)
                                offsetY = (offsetY + dragAmount.y / height).coerceIn(-0.5f, 0.5f)
                            }
                        }
                ) {
                    FileImage(
                        path = imagePath,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = zoom
                                scaleY = zoom
                                translationX = offsetX * size.width
                                translationY = offsetY * size.height
                            }
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "드래그하여 위치 이동",
                            fontSize = 10.sp,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 확대 슬라이더
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "확대 (Zoom)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Neutral600
                    )
                    Text(
                        text = String.format(Locale.US, "%.2fx", zoom),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Neutral600
                    )
                }
                Slider(
                    value = zoom,
                    onValueChange = { zoom = it },
                    valueRange = 1f..2.5f,
                    steps = 29,
                    colors = SliderDefaults.colors(
                        thumbColor = InkDark,
                        activeTrackColor = InkDark,
                        inactiveTrackColor = Neutral200
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 재촬영 / 비우기
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onRetake,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Neutral300),
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Neutral700
                        )
                    ) {
                        Text(
                            text = "📷 재촬영 / 변경",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    OutlinedButton(
                        onClick = onClear,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFFECACA)),
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFFFEF2F2),
                            contentColor = Color(0xFFDC2626)
                        )
                    ) {
                        Text(
                            text = "단색으로 비우기",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { onApply(zoom, offsetX, offsetY) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = InkDark,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "편집 완료",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
