package com.dwlee.dalfam.themesettings

import com.dwlee.dalfam.domain.theme.model.ThemeColor

/** "테마 색" 화면에서 할 수 있는 행동. */
sealed interface ThemeSettingsAction {
    /** 색 고르기. 누르는 즉시 저장하고 앱 전체에 반영한다. */
    data class SelectColor(val color: ThemeColor) : ThemeSettingsAction

    /** 화면 이동이라 [ThemeSettingsScreen]이 가로챈다. */
    data object Back : ThemeSettingsAction
}
