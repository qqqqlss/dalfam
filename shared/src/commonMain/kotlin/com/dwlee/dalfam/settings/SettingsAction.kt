package com.dwlee.dalfam.settings

/** "설정" 화면에서 할 수 있는 행동. 모두 화면 이동이라 [SettingsScreen]이 가로채 위로 넘긴다. */
sealed interface SettingsAction {
    /** "내 주기 설정"으로 간다. */
    data object OpenCycleSettings : SettingsAction

    /** "예정일 알림"으로 간다. */
    data object OpenReminderSettings : SettingsAction

    /** "테마 색"으로 간다. */
    data object OpenThemeSettings : SettingsAction

    data object Back : SettingsAction
}
