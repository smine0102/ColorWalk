package com.colorwalk.app.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.colorwalk.app.data.ColorWalkState
import com.colorwalk.app.data.MonthLayout
import com.colorwalk.app.image.MonthCompositor
import com.colorwalk.app.image.MediaExporter
import com.colorwalk.app.ui.components.rememberGallerySaveAction
import com.colorwalk.app.ui.theme.InkDark
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun MonthScreen(state: ColorWalkState, demo: Boolean, onBack: () -> Unit, onMessage: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val current = YearMonth.from(LocalDate.parse(state.currentDate))
    val earliest = remember(state.completedCards, current) {
        state.completedCards.asSequence().filter { !it.id.startsWith("sample_") }
            .mapNotNull { runCatching { YearMonth.from(LocalDate.parse(it.date)) }.getOrNull() }
            .minOrNull()?.let { minOf(it, current) } ?: current
    }
    var month by remember(current, demo) { mutableStateOf(current) }
    val record = remember(state.completedCards, month) { MonthLayout.records(state.completedCards, month) }
    val days = remember(state.completedCards, month) { MonthLayout.completedDays(state.completedCards, month) }
    var busy by remember { mutableStateOf(false) }
    // Key the entire state by the selection so a previous month's image cannot be exported.
    var artwork by remember(record, month, demo) { mutableStateOf<Bitmap?>(null) }
    var failed by remember(record, month, demo) { mutableStateOf(false) }
    LaunchedEffect(record, month, demo) {
        try {
            artwork = withContext(Dispatchers.IO) { MonthCompositor.render(context, month, record, demo) }
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failed = true
        }
    }

    fun export(image: Bitmap, share: Boolean, label: String) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                val ok = withContext(Dispatchers.IO) {
                    if (share) MediaExporter.shareBitmap(context.applicationContext, image, "colorwalk_month_$label.png", "Months of Color · $label")
                    else MediaExporter.saveToGallery(context, image, "colorwalk_month_$label.png")
                }
                onMessage(if (ok) { if (share) "공유 앱을 열었습니다." else "월간 콜라주를 저장했습니다." }
                    else "이미지를 내보내지 못했습니다.")
            } finally {
                busy = false
            }
        }
    }
    // Preserve the exact artwork selected before the permission prompt.
    var pendingSave by remember { mutableStateOf<Pair<Bitmap, String>?>(null) }
    val save = rememberGallerySaveAction(
        onSave = {
            pendingSave?.let { (image, label) -> export(image, false, label) }
            pendingSave = null
        },
        onDenied = {
            pendingSave = null
            onMessage("사진을 저장하려면 저장 권한이 필요합니다.")
        }
    )

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text(if (demo) "월간 콜라주 미리보기" else "Months of Color", fontSize = 21.sp, color = InkDark)
            TextButton(onClick = onBack) { Text("돌아가기") }
        }
        if (demo) {
            Text("예시 작품 31장 · 실제 기록과 업적에 반영되지 않습니다.", fontSize = 13.sp)
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { month = month.minusMonths(1) }, enabled = month > earliest && !busy) { Text("‹ 이전") }
                Text("${month.year}년 ${month.monthValue}월", fontSize = 17.sp)
                TextButton(onClick = { month = month.plusMonths(1) }, enabled = month < current && !busy) { Text("다음 ›") }
            }
            Text("$days / ${month.lengthOfMonth()}일 기록 · ${record.size} / 31색", fontSize = 13.sp)
        }
        val image = artwork
        if (image != null) {
            Image(bitmap = image.asImageBitmap(), contentDescription = "31색 월간 콜라주",
                modifier = Modifier.fillMaxWidth().aspectRatio(image.width.toFloat() / image.height))
        } else {
            Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                if (failed) Text("콜라주를 불러오지 못했습니다.") else CircularProgressIndicator()
            }
        }
        val label = if (demo) "sample" else month.toString()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { image?.let { pendingSave = it to label; save() } },
                enabled = image != null && !busy && pendingSave == null, modifier = Modifier.weight(1f)) { Text("사진으로 저장") }
            Button(onClick = { image?.let { export(it, true, label) } },
                enabled = image != null && !busy && pendingSave == null, modifier = Modifier.weight(1f)) { Text("SNS에 공유") }
        }
    }
}
