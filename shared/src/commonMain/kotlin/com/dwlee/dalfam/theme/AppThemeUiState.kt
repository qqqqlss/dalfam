package com.dwlee.dalfam.theme

import com.dwlee.dalfam.domain.theme.model.ThemeColor

/**
 * 앱 전체 테마 상태.
 *
 * @property themeColor 저장된 색을 아직 읽지 못했으면 null. 이때 분홍으로 먼저 그리면 다른 색을 고른 사람에게는
 *   앱을 켤 때마다 분홍이 번쩍인다. 그래서 "아직 모름"을 기본 색과 구분한다.
 */
data class AppThemeUiState(
    val themeColor: ThemeColor? = null,
)
