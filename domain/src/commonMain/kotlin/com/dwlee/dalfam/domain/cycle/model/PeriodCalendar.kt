package com.dwlee.dalfam.domain.cycle.model

import kotlinx.datetime.LocalDate

/**
 * 달력에 표시할 날짜들.
 *
 * 기록(사실)과 예측(추정)을 나눠 담는다. 한 날짜가 여러 집합에 들 수 있고,
 * 어느 것을 앞에 보일지는 화면이 정한다.
 *
 * @property today 오늘. 이후 날짜는 기록할 수 없다.
 * @property startDates 사용자가 기록한 생리 시작일.
 * @property periodDays 생리 기간에 드는 모든 날(시작일 포함). 종료일은 기록하지 않으므로
 *   평균 기간으로 추정한 날이 대부분이다.
 * @property predictedPeriodDays 앞으로 올 생리 예정 기간. 오늘부터만 담는다.
 * @property fertileDays 앞으로 올 가임기(배란 예상 기간 포함). 오늘부터만 담는다.
 * @property ovulationDays 앞으로 올 배란 예상 기간. 오늘부터만 담는다.
 */
data class PeriodCalendar(
    val today: LocalDate,
    val startDates: Set<LocalDate>,
    val periodDays: Set<LocalDate>,
    val predictedPeriodDays: Set<LocalDate> = emptySet(),
    val fertileDays: Set<LocalDate> = emptySet(),
    val ovulationDays: Set<LocalDate> = emptySet(),
)
