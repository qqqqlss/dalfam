package com.dwlee.dalfam.domain.notification.model

import kotlinx.datetime.LocalTime

/**
 * 예정일 알림 설정.
 *
 * @property isEnabled 알림을 받을지. 처음에는 꺼져 있다. 알림 권한을 요청하려면 사용자가 직접 켜야 한다.
 * @property daysBefore 다음 예정일 며칠 전에 알릴지. [DAYS_BEFORE_RANGE] 안의 값이다.
 */
data class ReminderSettings(
    val isEnabled: Boolean = false,
    val daysBefore: Int = DEFAULT_DAYS_BEFORE,
) {
    companion object {
        const val DEFAULT_DAYS_BEFORE = 2
        val DAYS_BEFORE_RANGE = 1..3

        /** 알림 시각. 처음 범위에서는 고정이다(ADR 0009). */
        val REMINDER_TIME = LocalTime(hour = 9, minute = 0)
    }
}
