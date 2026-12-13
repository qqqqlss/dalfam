package com.dwlee.dalfam.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwlee.dalfam.domain.cycle.usecase.ObservePeriodCalendarUseCase
import com.dwlee.dalfam.domain.cycle.usecase.TogglePeriodStartResult
import com.dwlee.dalfam.domain.cycle.usecase.TogglePeriodStartUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.minusMonth
import kotlinx.datetime.plusMonth
import kotlinx.datetime.yearMonth
import org.koin.core.annotation.KoinViewModel

/**
 * 달력 화면. 날짜를 누르면 바로 저장하고(다시 누르면 삭제), 바뀐 기록은 DB Flow를 타고 돌아와 다시 그려진다.
 *
 * 화면은 "누른 날짜"만 알리고, 추가할지 지울지는 [TogglePeriodStartUseCase]가 정한다.
 * 저장 후 화면을 직접 고치지 않는 것이 핵심이다. DB가 유일한 원본(single source of truth)이라
 * 화면과 DB가 어긋날 일이 없다.
 */
@KoinViewModel
class CalendarViewModel(
    observePeriodCalendar: ObservePeriodCalendarUseCase,
    private val togglePeriodStart: TogglePeriodStartUseCase,
) : ViewModel() {

    /** 사용자가 넘겨 본 달. null이면 오늘이 든 달(오늘은 UseCase가 알려 줘서 처음엔 모른다). */
    private val selectedMonth = MutableStateFlow<YearMonth?>(null)
    private val message = MutableStateFlow<CalendarMessage?>(null)

    val uiState: StateFlow<CalendarUiState> =
        combine(observePeriodCalendar(), selectedMonth, message) { calendar, selected, message ->
            val currentMonth = calendar.today.yearMonth
            val month = selected ?: currentMonth
            // 미래 달은 예정일을 보러 가는 곳이다. 볼 예측이 남아 있는 달까지만 넘길 수 있다.
            val lastMonth = calendar.predictedPeriodDays.maxOrNull()?.yearMonth?.let { maxOf(it, currentMonth) }
                ?: currentMonth
            CalendarUiState(
                isLoading = false,
                month = month,
                weeks = buildMonthGrid(month, calendar),
                canGoToNextMonth = month < lastMonth,
                message = message,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CalendarUiState(),
        )

    fun onAction(action: CalendarAction) {
        when (action) {
            is CalendarAction.DayClicked -> toggle(action.date)
            CalendarAction.PreviousMonth -> moveMonth(forward = false)
            CalendarAction.NextMonth -> moveMonth(forward = true)
            CalendarAction.MessageShown -> message.value = null
            // 화면 이동은 CalendarScreen이 가로채므로 여기까지 오지 않는다.
            CalendarAction.Back -> Unit
        }
    }

    private fun moveMonth(forward: Boolean) {
        val state = uiState.value
        val month = state.month ?: return
        if (forward && !state.canGoToNextMonth) return
        selectedMonth.value = if (forward) month.plusMonth() else month.minusMonth()
    }

    private fun toggle(date: LocalDate) {
        viewModelScope.launch {
            message.value = when (togglePeriodStart(date)) {
                TogglePeriodStartResult.Added -> CalendarMessage.PERIOD_STARTED
                TogglePeriodStartResult.Removed -> CalendarMessage.PERIOD_REMOVED
                TogglePeriodStartResult.AlreadyOngoing -> CalendarMessage.ALREADY_ONGOING
                TogglePeriodStartResult.Overlaps -> CalendarMessage.OVERLAPS
                TogglePeriodStartResult.FutureDate -> CalendarMessage.FUTURE_DATE
            }
        }
    }
}
