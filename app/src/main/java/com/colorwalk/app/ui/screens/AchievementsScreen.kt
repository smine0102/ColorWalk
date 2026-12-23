package com.colorwalk.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.colorwalk.app.data.ColorWalkState
import com.colorwalk.app.data.achievements
import com.colorwalk.app.ui.theme.InkDark
import com.colorwalk.app.ui.theme.Neutral200
import com.colorwalk.app.ui.theme.Neutral800
import java.time.LocalDate

@Composable
fun AchievementsScreen(state: ColorWalkState, onBack: () -> Unit) {
    val badges = remember(state.completedCards, state.currentDate) {
        achievements(state.completedCards, LocalDate.parse(state.currentDate))
    }
    val accents = listOf(
        0xFFC64545, 0xFFCD5C27, 0xFFAB7809, 0xFF36845B, 0xFF137B84,
        0xFF356ABE, 0xFF614DB2, 0xFF923F87, 0xFF565F6B
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Goals", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = InkDark)
                    Text("최종 달성  ${badges.count { it.earned != null }} / ${badges.size}",
                        fontSize = 14.sp, color = Neutral800)
                }
                TextButton(onClick = onBack) { Text("오늘로 돌아가기", color = InkDark) }
            }
        }
        itemsIndexed(badges) { index, badge ->
            val accent = Color(accents[index])
            val progress = badge.count.coerceAtMost(badge.goal)
            Column(
                Modifier.fillMaxWidth().background(accent.copy(alpha = 0.065f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GoalStar(earned = badge.earned != null)
                    Spacer(Modifier.width(9.dp))
                    Text(badge.title, Modifier.weight(1f), color = InkDark,
                        fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(if (badge.earned != null) "✓ 달성" else "$progress / ${badge.goal}",
                        color = Neutral800, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
                Text(badge.description, fontSize = 14.sp, color = Neutral800)
                Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Neutral200)) {
                    Box(Modifier.fillMaxWidth(progress.toFloat() / badge.goal).fillMaxHeight().background(accent))
                }
                if (badge.stages.isNotEmpty()) {
                    badge.stages.forEach { (goal, date) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GoalStar(earned = date != null, size = 18)
                            Spacer(Modifier.width(6.dp))
                            Text(if (date == null) "${goal}개" else "${goal}개   $date",
                                fontSize = 13.sp, color = Neutral800)
                        }
                    }
                } else if (badge.earned != null) {
                    Text("첫 달성  ${badge.earned}", color = Neutral800, fontSize = 13.sp)
                }
            }
        }
        item {
            Text("‘여백의 미’는 업데이트 후 완성한 작품부터 기록돼요. 샘플 작품은 업적에 포함되지 않아요.",
                color = Neutral800, fontSize = 13.sp, lineHeight = 20.sp)
        }
    }
}

@Composable
private fun GoalStar(earned: Boolean, size: Int = 30) {
    Box(Modifier.size(size.dp), contentAlignment = Alignment.Center) {
        if (earned) {
            Icon(Icons.Filled.Star, contentDescription = null,
                tint = Color(0xFFFFD965), modifier = Modifier.fillMaxSize())
        }
        Icon(Icons.Filled.StarBorder,
            contentDescription = if (earned) "달성한 업적" else "미달성 업적",
            tint = InkDark, modifier = Modifier.fillMaxSize())
    }
}
