package com.dwlee.dalfam.calendar

import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth

/**
 * 달력 화면이 그리는 데 필요한 모든 것.
 *
 * 날짜 칸을 어떻게 칠할지는 ViewModel이 미리 계산해 [weeks]에 담는다. 화면은 계산 없이 그리기만 한다.
 *
 * @property isLoading DB에서 첫 값을 받기 전.
 * @property month 보고 있는 달. 로딩 중에는 null.
 * @property weeks 일요일부터 시작하는 주 목록. 한 주는 7칸이고, 이 달이 아닌 칸은 null.
 * @property canGoToNextMonth 예측이 있는 마지막 달까지만 갈 수 있다. 예측이 없으면 이번 달까지.
 * @property message 한 번만 보여 줄 안내(스낵바).
 */
data class CalendarUiState(
    val isLoading: Boolean = true,
    val month: YearMonth? = null,
    val weeks: List<List<CalendarDay?>> = emptyList(),
    val canGoToNextMonth: Boolean = false,
    val message: CalendarMessage? = null,
)

/**
 * 달력 한 칸.
 *
 * @property isStart 생리 시작일로 기록된 날. 누르면 지워진다.
 * @property isPeriod 생리 기간(추정 포함)에 드는 날.
 * @property isPredictedPeriod 생리 예정 기간에 드는 날.
 * @property isFertile 가임기에 드는 날(배란 예상 기간 포함).
 * @property isOvulation 배란 예상 기간에 드는 날.
 * @property isSelectable 누를 수 있는 날. 오늘 이후는 누를 수 없다.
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

/** 날짜를 눌렀을 때의 결과 안내. 문구는 화면이 정한다. */
enum class CalendarMessage {
    PERIOD_STARTED,
    PERIOD_REMOVED,
    ALREADY_ONGOING,
    OVERLAPS,
    FUTURE_DATE,
}
