package com.dwlee.dalfam.common.calendar

import kotlinx.datetime.LocalDate

/**
 * 달력 한 칸.
 *
 * @property isStart 생리 시작일로 기록된 날.
 * @property isPeriod 생리 기간(추정 포함)에 드는 날.
 * @property isPredictedPeriod 생리 예정 기간에 드는 날.
 * @property isFertile 가임기에 드는 날(배란 예상 기간 포함).
 * @property isOvulation 배란 예상 기간에 드는 날.
 * @property isSelectable 기록할 수 있는 날(오늘까지). 조회만 하는 달력은 이 값과 상관없이 누를 수 없다.
 */
data class CalendarDay(
    val date: LocalDate,
    val isStart: Boolean,
    val isPeriod: Boolean,
    val isToday: Boolean,
    val isSelectable: Boolean,
    val isPredictedPeriod: Boolean = false,
    val isFertile: Boolean = false,
    val isOvulation: Boolean = false,
)
