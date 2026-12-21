package com.dwlee.dalfam.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwlee.dalfam.common.calendar.buildMonthGrid
import com.dwlee.dalfam.common.calendar.lastViewableMonth
import com.dwlee.dalfam.domain.cycle.usecase.ObservePeriodCalendarUseCase
import com.dwlee.dalfam.domain.cycle.usecase.ObservePeriodHistoryUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.YearMonth
import kotlinx.datetime.minusMonth
import kotlinx.datetime.plusMonth
import kotlinx.datetime.yearMonth
import org.koin.core.annotation.KoinViewModel

/**
 * 지난 기록 화면의 상태. 달력과 목록을 함께 보여 준다.
 *
 * 조회하는 UseCase만 주입받는다. 기록을 바꾸는 UseCase가 없으니 이 화면에서는 기록이 바뀔 수 없다.
 *
 * Navigation 3에서 이 ViewModel은 백스택의 `Route.History` 항목 하나에 묶인다
 * (App의 `rememberViewModelStoreNavEntryDecorator()`). 뒤로가기로 항목이 빠지면 함께 버려지고,
 * 다시 들어오면 새로 만들어진다. Fragment의 `by viewModels()`와 같은 범위다.
 * "다른 날 기록" 화면에 다녀오는 동안에는 항목이 백스택에 남아 있어 보던 달이 유지된다.
 */
@KoinViewModel
class HistoryViewModel(
    observePeriodHistory: ObservePeriodHistoryUseCase,
    observePeriodCalendar: ObservePeriodCalendarUseCase,
) : ViewModel() {

    /** 사용자가 넘겨 본 달. null이면 오늘이 든 달. */
    private val selectedMonth = MutableStateFlow<YearMonth?>(null)

    val uiState: StateFlow<HistoryUiState> =
        combine(observePeriodHistory(), observePeriodCalendar(), selectedMonth) { periods, calendar, selected ->
            val month = selected ?: calendar.today.yearMonth
            HistoryUiState(
                isLoading = false,
                month = month,
                weeks = buildMonthGrid(month, calendar),
                canGoToNextMonth = month < calendar.lastViewableMonth(),
                periods = periods,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HistoryUiState(),
        )

    fun onAction(action: HistoryAction) {
        when (action) {
            HistoryAction.PreviousMonth -> moveMonth(forward = false)
            HistoryAction.NextMonth -> moveMonth(forward = true)
            is HistoryAction.PeriodClicked -> selectedMonth.value = action.period.startDate.yearMonth
            // 화면 이동은 HistoryScreen이 가로채므로 여기까지 오지 않는다.
            HistoryAction.Back, HistoryAction.OpenCalendar -> Unit
        }
    }

    private fun moveMonth(forward: Boolean) {
        val state = uiState.value
        val month = state.month ?: return
        if (forward && !state.canGoToNextMonth) return
        selectedMonth.value = if (forward) month.plusMonth() else month.minusMonth()
    }
}
