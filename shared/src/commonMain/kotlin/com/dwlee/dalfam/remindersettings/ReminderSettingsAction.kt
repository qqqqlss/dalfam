package com.dwlee.dalfam.remindersettings

/** "예정일 알림" 화면에서 할 수 있는 행동. */
sealed interface ReminderSettingsAction {
    /**
     * 알림 켜기/끄기 스위치.
     *
     * 켤 때는 [ReminderSettingsScreen]이 먼저 가로채 알림 권한을 묻는다. 허용되면 `SetEnabled(true)`를,
     * 거부되면 [PermissionDenied]를 ViewModel로 보낸다. 끌 때는 바로 ViewModel로 간다.
     */
    data class SetEnabled(val enabled: Boolean) : ReminderSettingsAction

    /** 며칠 전에 알릴지 고르기. */
    data class SelectDaysBefore(val days: Int) : ReminderSettingsAction

    /** 알림 권한 요청이 거부됐다. 설정은 꺼진 채로 두고 안내만 보여 준다. */
    data object PermissionDenied : ReminderSettingsAction

    /** 화면 이동이라 [ReminderSettingsScreen]이 가로챈다. */
    data object Back : ReminderSettingsAction
}
