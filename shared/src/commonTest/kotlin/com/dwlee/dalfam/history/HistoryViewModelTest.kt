package com.dwlee.dalfam.history

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.dwlee.dalfam.InMemoryCyclePreferencesRepository
import com.dwlee.dalfam.InMemoryPeriodRepository
import com.dwlee.dalfam.common.calendar.CalendarDay
import com.dwlee.dalfam.domain.common.time.DateProvider
import com.dwlee.dalfam.domain.cycle.model.Period
import com.dwlee.dalfam.domain.cycle.usecase.ObservePeriodCalendarUseCase
import com.dwlee.dalfam.domain.cycle.usecase.ObservePeriodHistoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {
    private val today = LocalDate(2026, 3, 10)
    private val january = Period(id = 1, startDate = LocalDate(2026, 1, 5), endDate = LocalDate(2026, 1, 9))
    private val march = Period(id = 2, startDate = LocalDate(2026, 3, 1))

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(vararg periods: Period): HistoryViewModel {
        val repository = InMemoryPeriodRepository(periods.toList())
        return HistoryViewModel(
            observePeriodHistory = ObservePeriodHistoryUseCase(repository),
            observePeriodCalendar = ObservePeriodCalendarUseCase(
                repository,
                InMemoryCyclePreferencesRepository(),
                DateProvider { today },
            ),
        )
    }

    @Test
    fun 처음에는_로딩_상태다() {
        assertEquals(HistoryUiState(isLoading = true), createViewModel().uiState.value)
    }

    @Test
    fun 기록을_최근_것부터_보여준다() = runTest {
        createViewModel(january, march).uiState.test {
            assertEquals(listOf(march, january), awaitUntil { !it.isLoading }.periods)
        }
    }

    @Test
    fun 처음에는_오늘이_든_달의_달력에_기록을_칠한다() = runTest {
        createViewModel(january, march).uiState.test {
            val state = awaitUntil { !it.isLoading }

            assertEquals(YearMonth(2026, 3), state.month)
            assertTrue(state.day(march.startDate).isStart)
            assertTrue(state.day(LocalDate(2026, 3, 2)).isPeriod)
        }
    }

    @Test
    fun 기록을_누르면_달력이_그_달로_넘어간다() = runTest {
        val viewModel = createViewModel(january, march)

        viewModel.uiState.test {
            awaitUntil { !it.isLoading }

            viewModel.onAction(HistoryAction.PeriodClicked(january))

            val state = awaitUntil { it.month == YearMonth(2026, 1) }
            assertTrue(state.day(january.startDate).isStart)
            // 달력만 넘어가고 목록은 그대로다.
            assertEquals(listOf(march, january), state.periods)
        }
    }

    @Test
    fun 이전_달로_갔다가_돌아오고_이번_달_뒤로는_못_간다() = runTest {
        // 기록이 없으면 예측도 없어서 이번 달이 마지막이다.
        val viewModel = createViewModel()

        viewModel.uiState.test {
            awaitUntil { !it.isLoading }

            viewModel.onAction(HistoryAction.PreviousMonth)
            assertTrue(awaitUntil { it.month == YearMonth(2026, 2) }.canGoToNextMonth)

            viewModel.onAction(HistoryAction.NextMonth)
            assertFalse(awaitUntil { it.month == YearMonth(2026, 3) }.canGoToNextMonth)

            viewModel.onAction(HistoryAction.NextMonth)
            expectNoEvents()
        }
    }

    private fun HistoryUiState.day(date: LocalDate): CalendarDay =
        weeks.flatten().filterNotNull().first { it.date == date }

    private suspend fun ReceiveTurbine<HistoryUiState>.awaitUntil(
        predicate: (HistoryUiState) -> Boolean,
    ): HistoryUiState {
        while (true) {
            val item = awaitItem()
            if (predicate(item)) return item
        }
    }
}
