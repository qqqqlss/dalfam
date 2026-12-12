package com.dwlee.dalfam.domain.cycle.model

import kotlinx.datetime.LocalDate

/**
 * 달력에 표시할 날짜들.
 *
 * @property today 오늘. 이후 날짜는 기록할 수 없다.
 * @property startDates 사용자가 기록한 생리 시작일.
 * @property periodDays 생리 기간에 드는 모든 날(시작일 포함). 종료일은 기록하지 않으므로
 *   평균 기간으로 추정한 날이 대부분이다.
 */
data class PeriodCalendar(
    val today: LocalDate,
    val startDates: Set<LocalDate>,
    val periodDays: Set<LocalDate>,
)
