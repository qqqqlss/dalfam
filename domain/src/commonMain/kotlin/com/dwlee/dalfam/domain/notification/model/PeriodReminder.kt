package com.dwlee.dalfam.domain.notification.model

import kotlinx.datetime.LocalDateTime

/**
 * 예약할 알림 하나.
 *
 * 예정일 자체는 담지 않는다. 알림 문구에는 "며칠 남았는지"만 쓰고(ADR 0009),
 * 예약에 필요한 것 이상으로 건강 정보를 들고 다니지 않기 위해서다.
 *
 * @property triggerAt 알림을 띄울 기기 시간대의 날짜·시각.
 * @property daysBefore 알림을 받는 날부터 예정일까지 남은 일수.
 */
data class PeriodReminder(
    val triggerAt: LocalDateTime,
    val daysBefore: Int,
)
