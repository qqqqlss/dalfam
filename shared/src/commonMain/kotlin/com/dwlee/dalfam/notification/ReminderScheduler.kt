package com.dwlee.dalfam.notification

import com.dwlee.dalfam.domain.notification.model.PeriodReminder

/**
 * 플랫폼 알림 예약. Android는 AlarmManager, iOS는 UNUserNotificationCenter로 구현한다(ADR 0009).
 *
 * 예약은 늘 하나뿐이다. [schedule]을 다시 부르면 이전 예약을 덮어쓴다.
 * 그래서 "몇 번 불렀는지"를 신경 쓰지 않고 최신 계산 결과를 그대로 넘기면 된다.
 */
interface ReminderScheduler {
    suspend fun schedule(reminder: PeriodReminder)

    /** 예약이 없어도 부를 수 있다. */
    suspend fun cancel()
}
