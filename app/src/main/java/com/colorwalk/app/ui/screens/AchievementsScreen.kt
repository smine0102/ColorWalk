package com.colorwalk.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.colorwalk.app.ui.theme.InkDark
import com.colorwalk.app.ui.theme.Neutral200
import com.colorwalk.app.ui.theme.Neutral500
import com.colorwalk.app.ui.theme.Neutral800

/**
 * [VIEW D] 업적 — 준비 중 플레이스홀더
 */
@Composable
fun AchievementsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Neutral200.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🏅", fontSize = 26.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "업적",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Neutral800
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "색깔 수집 배지와 달성 기록을 준비하고 있어요. 추후 업데이트될 예정입니다.",
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = Neutral500,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 240.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(InkDark)
                .clickable(onClick = onBack)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Text(
                text = "돌아가기",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}
