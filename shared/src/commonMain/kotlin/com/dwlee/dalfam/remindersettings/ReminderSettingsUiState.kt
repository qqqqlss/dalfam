package com.dwlee.dalfam.remindersettings

import com.dwlee.dalfam.domain.notification.model.ReminderSettings

/**
 * "예정일 알림" 화면 상태.
 *
 * "내 주기 설정"과 달리 저장 버튼이 없다. 스위치·선택지는 누르는 즉시 저장하는 것이 흔한 모양이라,
 * 화면 상태는 저장된 값(DataStore Flow)을 그대로 비춘다.
 *
 * @property permissionDenied 방금 권한 요청이 거부됐다. 다시 켜려고 하면 지운다.
 */
data class ReminderSettingsUiState(
    val isLoading: Boolean = true,
    val isEnabled: Boolean = false,
    val daysBefore: Int = ReminderSettings.DEFAULT_DAYS_BEFORE,
    val permissionDenied: Boolean = false,
) {
    val daysBeforeOptions: List<Int> = ReminderSettings.DAYS_BEFORE_RANGE.toList()
}
