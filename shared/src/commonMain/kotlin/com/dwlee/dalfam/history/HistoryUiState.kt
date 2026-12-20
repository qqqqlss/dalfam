package com.dwlee.dalfam.history

import com.dwlee.dalfam.common.calendar.CalendarDay
import com.dwlee.dalfam.domain.cycle.model.Period
import kotlinx.datetime.YearMonth

/**
 * 지난 기록 화면이 그리는 데 필요한 모든 것.
 *
 * @property isLoading DB에서 첫 값을 받기 전.
 * @property month 달력에서 보고 있는 달. 로딩 중에는 null.
 * @property weeks 일요일부터 시작하는 주 목록. 한 주는 7칸이고, 이 달이 아닌 칸은 null.
 * @property canGoToNextMonth 예측이 있는 마지막 달까지만 갈 수 있다. 예측이 없으면 이번 달까지.
 * @property periods 지난 기록 전부, 최근 것부터. 보고 있는 달과 상관없다.
 */
data class HistoryUiState(
    val isLoading: Boolean = true,
    val month: YearMonth? = null,
    val weeks: List<List<CalendarDay?>> = emptyList(),
    val canGoToNextMonth: Boolean = false,
    val periods: List<Period> = emptyList(),
)
