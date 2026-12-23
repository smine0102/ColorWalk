package com.colorwalk.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.colorwalk.app.data.ColorSpec
import com.colorwalk.app.ui.theme.BorderSoft
import com.colorwalk.app.ui.theme.HandFontFamily
import com.colorwalk.app.ui.theme.InkDark
import com.colorwalk.app.ui.theme.Neutral200
import com.colorwalk.app.ui.theme.Neutral500
import com.colorwalk.app.ui.theme.Neutral700
import com.colorwalk.app.ui.theme.Neutral800
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class DrawerPage { Menu, Colors, Months }

@Composable
fun DrawerContent(
    unlockedColors: List<ColorSpec>,
    cardCount: (String) -> Int,
    months: List<YearMonth>,
    drawerOpen: Boolean,
    onColorClick: (String) -> Unit,
    onAchievements: () -> Unit,
    onMonth: (YearMonth) -> Unit,
    onSettings: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Every new opening starts at the three main categories.
    var page by remember(drawerOpen) { mutableStateOf(DrawerPage.Menu) }
    val heading = when (page) {
        DrawerPage.Menu -> "ColorWalk"
        DrawerPage.Colors -> "My Colors"
        DrawerPage.Months -> "Months of Color"
    }

    Column(modifier = modifier.fillMaxHeight()) {
        Row(
            Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(heading, fontFamily = HandFontFamily, fontSize = 25.sp,
                fontWeight = FontWeight.Bold, color = InkDark, modifier = Modifier.weight(1f))
            IconButton(onClick = onClose) {
                Icon(Icons.Filled.Close, contentDescription = "닫기", tint = Neutral500)
            }
        }
        HorizontalDivider(color = BorderSoft)

        when (page) {
            DrawerPage.Menu -> {
                Column(Modifier.weight(1f).fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    MenuCategory("My Colors", "색상별 모아보기") { page = DrawerPage.Colors }
                    HorizontalDivider(color = BorderSoft)
                    MenuCategory("Months of Color", "월별 콜라주 모아보기") { page = DrawerPage.Months }
                    HorizontalDivider(color = BorderSoft)
                    MenuCategory("Goals", "업적 달성 현황 확인", onClick = onAchievements)
                }
                HorizontalDivider(color = BorderSoft)
                TextButton(onClick = onSettings, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Text("Settings", color = Neutral500, fontSize = 14.sp)
                }
            }
            DrawerPage.Colors -> {
                TextButton(onClick = { page = DrawerPage.Menu }) { Text("‹ 메뉴", color = Neutral700) }
                LazyColumn(Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(items = unlockedColors, key = { it.id }) { spec ->
                        val count = cardCount(spec.id)
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .clickable { onColorClick(spec.id) }.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(14.dp).clip(CircleShape).background(spec.color)
                                .border(1.dp, Color.Black.copy(alpha = 0.15f), CircleShape))
                            Spacer(Modifier.width(10.dp))
                            Text(spec.name, fontFamily = HandFontFamily, fontSize = 20.sp, color = Neutral800,
                                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            if (count > 0) {
                                Text("$count", modifier = Modifier.clip(RoundedCornerShape(50))
                                    .background(Neutral200).padding(horizontal = 8.dp, vertical = 2.dp),
                                    fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Neutral700)
                            }
                        }
                    }
                }
            }
            DrawerPage.Months -> {
                TextButton(onClick = { page = DrawerPage.Menu }) { Text("‹ 메뉴", color = Neutral700) }
                val format = remember { DateTimeFormatter.ofPattern("yyyy MMM", Locale.ENGLISH) }
                LazyColumn(Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                    items(items = months, key = { it.toString() }) { month ->
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .clickable { onMonth(month) }.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(month.format(format), fontFamily = HandFontFamily, fontSize = 23.sp,
                                color = InkDark, modifier = Modifier.weight(1f))
                            Text("›", fontSize = 22.sp, color = Neutral500)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuCategory(label: String, description: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick)
        .padding(horizontal = 10.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, fontFamily = HandFontFamily, fontSize = 25.sp, color = InkDark)
            Text(description, fontSize = 12.sp, color = Neutral500)
        }
        Text("›", color = Neutral500, fontSize = 24.sp)
    }
}
