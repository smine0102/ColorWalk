package com.colorwalk.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.colorwalk.app.data.ColorSpec
import com.colorwalk.app.data.CompletedCard
import com.colorwalk.app.ui.components.FileImage
import com.colorwalk.app.ui.theme.BorderSoft
import com.colorwalk.app.ui.theme.HandFontFamily
import com.colorwalk.app.ui.theme.InkDark
import com.colorwalk.app.ui.theme.Neutral200
import com.colorwalk.app.ui.theme.Neutral300
import com.colorwalk.app.ui.theme.Neutral400
import com.colorwalk.app.ui.theme.Neutral500
import com.colorwalk.app.ui.theme.Neutral700
import com.colorwalk.app.ui.theme.Neutral800

/**
 * [VIEW C] My Colors 포토북
 * 좌측 세로 스펙트럼 레일 + 우측 벽돌 쌓기형 콜라주
 */
@Composable
fun MyColorsScreen(
    unlockedColors: List<ColorSpec>,
    selectedColor: ColorSpec,
    cards: List<CompletedCard>,
    formatDate: (String) -> String,
    onSelectColor: (String) -> Unit,
    onOpenCard: (CompletedCard) -> Unit,
    onBackToToday: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // 헤더
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PHOTOBOOK",
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Neutral400
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(selectedColor.color)
                            .border(1.dp, Color.Black.copy(alpha = 0.15f), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = selectedColor.name,
                        fontFamily = HandFontFamily,
                        fontSize = 30.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkDark
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Neutral200.copy(alpha = 0.8f))
                    .clickable(onClick = onBackToToday)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "오늘의 프레임",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Neutral700
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 세로 스펙트럼 레일
            Column(
                modifier = Modifier
                    .width(36.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(1.dp, BorderSoft, RoundedCornerShape(16.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                unlockedColors.forEach { spec ->
                    val selected = spec.id == selectedColor.id
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(spec.color)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) InkDark else Color.Black.copy(alpha = 0.15f),
                                shape = CircleShape
                            )
                            .clickable { onSelectColor(spec.id) }
                    )
                }
            }

            // 벽돌 콜라주
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(top = 4.dp, bottom = 32.dp)
            ) {
                if (cards.isEmpty()) {
                    item {
                        EmptyCollage(color = selectedColor)
                    }
                } else {
                    itemsIndexed(
                        items = cards,
                        key = { _, card -> card.id }
                    ) { index, card ->
                        val cardAlignment = if (index % 2 == 0) {
                            Alignment.CenterStart
                        } else {
                            Alignment.CenterEnd
                        }
                        val rotation = if (index % 2 == 0) -0.6f else 0.6f
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = cardAlignment
                        ) {
                            BrickCard(
                                card = card,
                                colorSpec = selectedColor,
                                dateLabel = formatDate(card.date),
                                rotation = rotation,
                                onClick = { onOpenCard(card) },
                                modifier = Modifier.fillMaxWidth(0.78f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrickCard(
    card: CompletedCard,
    colorSpec: ColorSpec,
    dateLabel: String,
    rotation: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .rotate(rotation)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, BorderSoft, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(10.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            FileImage(
                path = card.imagePath,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Neutral500
                )
                Text(
                    text = colorSpec.name,
                    fontFamily = HandFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Neutral800
                )
            }
        }
    }
}

@Composable
private fun EmptyCollage(color: ColorSpec) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.5f))
            .border(1.dp, Neutral300, RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color.color)
                .border(1.dp, Color.Black.copy(alpha = 0.15f), CircleShape)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "아직 완성된 ${color.name} 프레임이 없어요",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Neutral700,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "이 색상이 오늘의 컬러로 등장한 날 프레임을 완성하면\n이곳에 벽돌처럼 차곡차곡 쌓입니다.",
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = Neutral400,
            textAlign = TextAlign.Center
        )
    }
}
