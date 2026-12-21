package com.dwlee.dalfam.settings

/** "설정" 화면에서 할 수 있는 행동. 화면 이동은 [SettingsScreen]이 가로채 위로 넘기고, 로그아웃만 ViewModel이 한다. */
sealed interface SettingsAction {
    /** "내 주기 설정"으로 간다. */
    data object OpenCycleSettings : SettingsAction

    /** "예정일 알림"으로 간다. */
    data object OpenReminderSettings : SettingsAction

    /** "테마 색"으로 간다. */
    data object OpenThemeSettings : SettingsAction

    /** 이 기기에서 로그아웃한다. 토큰이 지워지면 앱이 로그인 화면으로 바뀐다. */
    data object SignOut : SettingsAction

    data object Back : SettingsAction
}
