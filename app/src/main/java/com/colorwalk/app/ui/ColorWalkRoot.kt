package com.colorwalk.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.colorwalk.app.data.ColorPalette
import com.colorwalk.app.data.MonthLayout
import com.colorwalk.app.data.CompletedCard
import com.colorwalk.app.ui.components.CardDetailDialog
import com.colorwalk.app.ui.components.DrawerContent
import com.colorwalk.app.ui.components.ToastPill
import com.colorwalk.app.ui.components.rememberGallerySaveAction
import com.colorwalk.app.ui.screens.AchievementsScreen
import com.colorwalk.app.ui.screens.FrameScreen
import com.colorwalk.app.ui.screens.MonthScreen
import com.colorwalk.app.ui.screens.MyColorsScreen
import com.colorwalk.app.ui.screens.RevealScreen
import com.colorwalk.app.ui.screens.SettingsScreen
import com.colorwalk.app.ui.theme.BorderSoft
import com.colorwalk.app.ui.theme.HandFontFamily
import com.colorwalk.app.ui.theme.InkDark
import com.colorwalk.app.ui.theme.Neutral200
import com.colorwalk.app.ui.theme.Neutral700
import com.colorwalk.app.ui.theme.Paper
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * 앱 전체 루트: 상단 앱바 + 좌측 드로어 + 5개 뷰 + 토스트 + 상세 모달
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorWalkRoot(viewModel: ColorWalkViewModel = viewModel()) {
    val state = viewModel.state
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // 앱이 다시 활성화되면 날짜 경계(YYYY-MM-DD)를 다시 확인합니다.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshDate()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // 뒤로가기: 메인 화면이 아니면 오늘 화면으로
    BackHandler(
        enabled = viewModel.screen != ColorWalkScreen.Reveal &&
            viewModel.screen != ColorWalkScreen.Frame
    ) {
        if (viewModel.screen == ColorWalkScreen.MonthPreview) viewModel.openSettings()
        else viewModel.goHome()
    }

    // 상세 모달의 갤러리 저장 (Android 8~9 권한 처리 포함)
    var pendingSaveCard by remember { mutableStateOf<CompletedCard?>(null) }
    val detailSaveAction = rememberGallerySaveAction(
        onSave = { pendingSaveCard?.let { viewModel.saveCardToGallery(it) } },
        onDenied = { viewModel.showMessage("사진을 저장하려면 저장 권한이 필요합니다.") }
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(270.dp),
                drawerShape = RoundedCornerShape(0.dp),
                drawerContainerColor = Paper
            ) {
                DrawerContent(
                    unlockedColors = viewModel.unlockedColors,
                    months = remember(state.completedCards, state.currentDate) {
                        MonthLayout.availableMonths(state.completedCards, YearMonth.from(LocalDate.parse(state.currentDate)))
                    },
                    drawerOpen = drawerState.isOpen,
                    cardCount = { colorId -> viewModel.cardCount(colorId) },
                    onColorClick = { colorId ->
                        viewModel.openMyColors(colorId)
                        scope.launch { drawerState.close() }
                    },
                    onMonth = { month ->
                        viewModel.openMonth(month = month)
                        scope.launch { drawerState.close() }
                    },
                    onAchievements = {
                        viewModel.openAchievements()
                        scope.launch { drawerState.close() }
                    },
                    onSettings = {
                        viewModel.openSettings()
                        scope.launch { drawerState.close() }
                    },
                    onClose = { scope.launch { drawerState.close() } }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    TopAppBar(
                        title = {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "ColorWalk",
                                    fontFamily = HandFontFamily,
                                    fontSize = 28.sp,
                                    letterSpacing = 1.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkDark,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { viewModel.goHome() }
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(
                                    imageVector = Icons.Filled.Menu,
                                    contentDescription = "메뉴 열기",
                                    tint = Neutral700
                                )
                            }
                        },
                        actions = {
                            DateBadge(date = state.currentDate)
                            Spacer(modifier = Modifier.width(12.dp))
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Paper,
                            titleContentColor = InkDark
                        )
                    )
                    HorizontalDivider(color = BorderSoft)
                }
            },
            containerColor = Paper
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (viewModel.screen) {
                    ColorWalkScreen.Reveal -> RevealScreen(
                        state = state,
                        displayDate = viewModel.displayDate,
                        onCheck = { viewModel.checkToday() }
                    )

                    ColorWalkScreen.Frame -> FrameScreen(
                        state = state,
                        colorSpec = viewModel.todayColor,
                        displayDate = viewModel.displayDate,
                        isBusy = viewModel.isBusy,
                        onCreateCaptureFile = { viewModel.createCaptureFile() },
                        onGalleryPicked = { index, uri -> viewModel.onGalleryPicked(index, uri) },
                        onCameraCaptured = { index, file -> viewModel.onCameraCaptured(index, file) },
                        onApplyEdit = { index, zoom, offsetX, offsetY ->
                            viewModel.applyEdit(index, zoom, offsetX, offsetY)
                        },
                        onClearCell = { index -> viewModel.clearCell(index) },
                        onSelectGridSize = { viewModel.selectGridSize(it) },
                        onComplete = { viewModel.completeToday() },
                        onSaveToday = { viewModel.todayCard?.let { viewModel.saveCardToGallery(it) } },
                        onShareToday = { viewModel.todayCard?.let { viewModel.shareCard(it) } },
                        onMessage = { text -> viewModel.showMessage(text) }
                    )

                    ColorWalkScreen.MyColors -> MyColorsScreen(
                        unlockedColors = viewModel.unlockedColors,
                        selectedColor = viewModel.photobookColor,
                        cards = state.completedCards.filter {
                            it.colorId == viewModel.photobookColor.id
                        },
                        formatDate = { date -> viewModel.formatDate(date) },
                        onSelectColor = { colorId -> viewModel.selectPhotobookColor(colorId) },
                        onOpenCard = { card -> viewModel.openDetail(card) },
                        onBackToToday = { viewModel.goHome() }
                    )

                    ColorWalkScreen.Achievements -> AchievementsScreen(
                        state = state,
                        onBack = { viewModel.goHome() }
                    )

                    ColorWalkScreen.Month, ColorWalkScreen.MonthPreview -> MonthScreen(
                        state = state,
                        demo = viewModel.screen == ColorWalkScreen.MonthPreview,
                        initialMonth = viewModel.selectedMonth,
                        onBack = { if (viewModel.screen == ColorWalkScreen.MonthPreview) viewModel.openSettings() else viewModel.goHome() },
                        onMessage = { viewModel.showMessage(it) }
                    )

                    ColorWalkScreen.Settings -> SettingsScreen(
                        state = state,
                        displayDate = viewModel.displayDate,
                        onNextDay = { viewModel.simulateNextDay() },
                        onUnlockAll = { viewModel.unlockAllColors() },
                        onAddSample = { viewModel.addSampleCard() },
                        onPreviewMonth = { viewModel.openMonth(preview = true) },
                        onReset = { viewModel.resetAll() }
                    )
                }

                ToastPill(
                    message = viewModel.message,
                    onTimeout = { viewModel.clearMessage() },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp)
                )
            }
        }
    }

    // 포토북 카드 상세 모달
    val detail = viewModel.detailCard
    if (detail != null) {
        CardDetailDialog(
            imagePath = detail.imagePath,
            dateLabel = viewModel.formatDate(detail.date),
            colorSpec = ColorPalette.byId(detail.colorId),
            onDismiss = { viewModel.closeDetail() },
            onSave = {
                pendingSaveCard = detail
                detailSaveAction()
            },
            onShare = { viewModel.shareCard(detail) }
        )
    }
}

/** 상단 우측 날짜 배지 */
@Composable
private fun DateBadge(date: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Neutral200.copy(alpha = 0.8f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = LocalDate.parse(date).format(DateTimeFormatter.ofPattern("yy.MM.dd", Locale.ROOT)),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Neutral700
        )
    }
}
