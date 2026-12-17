package com.dwlee.dalfam.themesettings

import com.dwlee.dalfam.domain.theme.model.ThemeColor

/**
 * "테마 색" 화면 상태. "예정일 알림"처럼 저장 버튼 없이 저장된 값을 그대로 비춘다.
 *
 * @property selected 지금 고른 색. 아직 읽지 못했으면 null이고 아무것도 선택되지 않은 채로 보인다.
 */
data class ThemeSettingsUiState(
    val selected: ThemeColor? = null,
) {
    val options: List<ThemeColor> = ThemeColor.entries
}
