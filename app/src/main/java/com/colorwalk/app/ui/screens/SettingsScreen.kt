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
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.colorwalk.app.data.ColorPalette
import com.colorwalk.app.data.ColorWalkState
import com.colorwalk.app.ui.theme.BorderSoft
import com.colorwalk.app.ui.theme.HandFontFamily
import com.colorwalk.app.ui.theme.InkDark
import com.colorwalk.app.ui.theme.Neutral100
import com.colorwalk.app.ui.theme.Neutral200
import com.colorwalk.app.ui.theme.Neutral300
import com.colorwalk.app.ui.theme.Neutral500
import com.colorwalk.app.ui.theme.Neutral600
import com.colorwalk.app.ui.theme.Neutral700
import com.colorwalk.app.ui.theme.Neutral800

/**
 * [VIEW E] Settings — 진행 상태 요약 + 개발/테스트 컨트롤
 */
@Composable
fun SettingsScreen(
    state: ColorWalkState,
    displayDate: String,
    onNextDay: () -> Unit,
    onUnlockAll: () -> Unit,
    onAddSample: () -> Unit,
    onPreviewMonth: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayColorName = ColorPalette.byId(state.todayColorId).name
    val summary = buildString {
        append("• 시뮬레이션 기준 날짜: ${displayDate}\n")
        append("• 오늘의 컬러: $todayColorName\n")
        append(
            "• 7일 기본색 달성: ${state.baseProgress} / ${ColorPalette.BASE_JOURNEY_DAYS}일 " +
                "(${if (state.isAllUnlocked) "31색 및 4×4 해금 완료" else "해금 진행 중"})\n"
        )
        append("• 이번 달(${state.monthlyMonthKey}) 등장 색 수: ${state.monthlyUsedColorIds.size}개\n")
        append("• 누적 완성 프레임 수: ${state.completedCards.size}장")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Settings",
            fontFamily = HandFontFamily,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = InkDark
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "앱 설정은 추후 업데이트될 예정입니다.",
            fontSize = 12.sp,
            color = Neutral500
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 현재 진행 상태
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .border(1.dp, BorderSoft, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Text(
                text = "현재 진행 상태",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Neutral800
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = summary,
                fontSize = 12.sp,
                lineHeight = 20.sp,
                color = Neutral500
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 개발자 / 테스트 패널
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Neutral100)
                .border(1.dp, Neutral300, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🛠 Developer / Test Controls",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Neutral700
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Neutral200)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "GitHub Dev",
                        fontSize = 10.sp,
                        color = Neutral600
                    )
                }
            }

            Text(
                text = "7일 해금 로직과 31색 월간 랜덤 순환을 날짜 변경 없이 바로 테스트할 수 있습니다.",
                fontSize = 11.sp,
                lineHeight = 17.sp,
                color = Neutral500
            )

            Spacer(modifier = Modifier.height(2.dp))

            DevButton(label = "월간 콜라주 미리보기 (31장)", trailing = "보기", onClick = onPreviewMonth)

            DevButton(
                label = "⏭ 다음 날로 시뮬레이션 (+1일)",
                trailing = "→",
                onClick = onNextDay
            )
            DevButton(
                label = "🔓 31색 + 4×4 즉시 해금하기",
                trailing = "4×4",
                onClick = onUnlockAll
            )
            DevButton(
                label = "🧱 현재 색상에 샘플 벽돌 카드 추가",
                trailing = "+Card",
                onClick = onAddSample
            )
            DevButton(
                label = "🗑 모든 데이터 초기화 (첫 실행 상태)",
                trailing = "Reset",
                onClick = onReset,
                danger = true
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun DevButton(
    label: String,
    trailing: String,
    onClick: () -> Unit,
    danger: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (danger) Color(0xFFFEF2F2) else Color.White)
            .border(
                width = 1.dp,
                color = if (danger) Color(0xFFFECACA) else Neutral300,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (danger) Color(0xFFDC2626) else Neutral800,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = trailing,
            fontSize = 11.sp,
            color = if (danger) Color(0xFFDC2626) else Neutral500
        )
    }
}
