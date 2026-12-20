package com.dwlee.dalfam.settings

import com.dwlee.dalfam.domain.theme.model.ThemeColor

/**
 * "설정" 화면 상태.
 *
 * @property themeColor 지금 고른 색. 테마 색 항목에 이름으로 보여 준다. 아직 읽지 못했으면 null이고 이름을 비워 둔다.
 */
data class SettingsUiState(
    val themeColor: ThemeColor? = null,
)
