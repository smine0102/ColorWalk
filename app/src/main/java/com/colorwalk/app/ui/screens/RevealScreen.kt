package com.colorwalk.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.colorwalk.app.data.ColorPalette
import com.colorwalk.app.data.ColorWalkState
import com.colorwalk.app.ui.theme.HandFontFamily
import com.colorwalk.app.ui.theme.InkDark
import com.colorwalk.app.ui.theme.Neutral400
import com.colorwalk.app.ui.theme.Neutral500
import com.colorwalk.app.ui.theme.RainbowAmber
import com.colorwalk.app.ui.theme.RainbowBlue
import com.colorwalk.app.ui.theme.RainbowGreen
import com.colorwalk.app.ui.theme.RainbowPink
import com.colorwalk.app.ui.theme.RainbowYellow

/**
 * [VIEW A] 오늘의 컬러 확인 — TODAY's COLOR + Check!
 */
@Composable
fun RevealScreen(
    state: ColorWalkState,
    displayDate: String,
    onCheck: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unlockHint = if (state.isAllUnlocked) {
        "31색과 4×4 프레임이 열렸습니다 · 이번 달 랜덤 컬러를 만나보세요"
    } else {
        "기본 7색 여정 (${state.baseProgress}/${ColorPalette.BASE_JOURNEY_DAYS}일 완료) · 7색 완성 시 31색과 4×4 프레임 해금"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = displayDate,
            fontSize = 11.sp,
            letterSpacing = 2.4.sp,
            fontWeight = FontWeight.SemiBold,
            color = Neutral400,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "TODAY's",
            fontFamily = HandFontFamily,
            fontSize = 48.sp,
            lineHeight = 52.sp,
            fontWeight = FontWeight.Bold,
            color = InkDark
        )

        Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
            val letters = listOf(
                "C" to RainbowPink,
                "O" to RainbowYellow,
                "L" to RainbowGreen,
                "O" to RainbowBlue,
                "R" to RainbowAmber
            )
            letters.forEach { (letter, color) ->
                Text(
                    text = letter,
                    fontFamily = HandFontFamily,
                    fontSize = 62.sp,
                    lineHeight = 66.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = color
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "오늘 산책하며 수집할 색깔을 뽑아보세요.",
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = Neutral500,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 240.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Check! 버튼 (하드 섀도 스타일)
        Box {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(y = 4.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(InkDark)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White)
                    .border(2.dp, InkDark, RoundedCornerShape(18.dp))
                    .clickable(onClick = onCheck)
                    .padding(horizontal = 36.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Check!",
                    fontFamily = HandFontFamily,
                    fontSize = 32.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = unlockHint,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = Neutral400,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
