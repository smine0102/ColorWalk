package com.colorwalk.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.colorwalk.app.R

/**
 * 손글씨 감성 타이틀용 폰트 (Google Fonts — Caveat, OFL 라이선스).
 * 한글 글리프가 없는 글자는 시스템 폰트로 자동 대체됩니다.
 */
val HandFontFamily = FontFamily(
    Font(R.font.caveat, weight = FontWeight.Normal),
    Font(R.font.caveat, weight = FontWeight.Bold)
)

val ColorWalkTypography = Typography()
