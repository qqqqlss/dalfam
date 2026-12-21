package com.dwlee.dalfam.calendar

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.dwlee.dalfam.InMemoryCyclePreferencesRepository
import com.dwlee.dalfam.InMemoryPeriodRepository
import com.dwlee.dalfam.common.calendar.CalendarDay
import com.dwlee.dalfam.domain.common.time.DateProvider
import com.dwlee.dalfam.domain.cycle.model.Period
import com.dwlee.dalfam.domain.cycle.usecase.ObservePeriodCalendarUseCase
import com.dwlee.dalfam.domain.cycle.usecase.RecordPeriodStartUseCase
import com.dwlee.dalfam.domain.cycle.usecase.TogglePeriodStartUseCase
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
class CalendarViewModelTest {
    private val today = LocalDate(2026, 3, 10)
    private val dateProvider = DateProvider { today }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val preferences = InMemoryCyclePreferencesRepository()

    private fun createViewModel(repository: InMemoryPeriodRepository) = CalendarViewModel(
        observePeriodCalendar = ObservePeriodCalendarUseCase(repository, preferences, dateProvider),
        togglePeriodStart = TogglePeriodStartUseCase(
            repository,
            RecordPeriodStartUseCase(repository, preferences, dateProvider),
        ),
    )

    @Test
    fun 처음에는_오늘이_든_달을_보여주고_다음_달로는_못_간다() = runTest {
        createViewModel(InMemoryPeriodRepository()).uiState.test {
            val state = awaitUntil { !it.isLoading }

            assertEquals(YearMonth(2026, 3), state.month)
            assertFalse(state.canGoToNextMonth)
        }
    }

    @Test
    fun 날짜를_누르면_시작일이_되고_다시_누르면_지워진다() = runTest {
        val repository = InMemoryPeriodRepository()
        val viewModel = createViewModel(repository)
        val date = LocalDate(2026, 3, 2)

        viewModel.uiState.test {
            awaitUntil { !it.isLoading }

            viewModel.onAction(CalendarAction.DayClicked(date))
            val added = awaitUntil { it.message == CalendarMessage.PERIOD_STARTED }
            assertTrue(added.day(date).isStart)

            viewModel.onAction(CalendarAction.MessageShown)
            viewModel.onAction(CalendarAction.DayClicked(date))
            val removed = awaitUntil { it.message == CalendarMessage.PERIOD_REMOVED }
            assertFalse(removed.day(date).isStart)
            assertEquals(emptyList(), repository.getPeriods())
        }
    }

    @Test
    fun 이전_달로_갔다가_다시_돌아온다() = runTest {
        val viewModel = createViewModel(InMemoryPeriodRepository())

        viewModel.uiState.test {
            awaitUntil { !it.isLoading }

            viewModel.onAction(CalendarAction.PreviousMonth)
            val previous = awaitUntil { it.month == YearMonth(2026, 2) }
            assertTrue(previous.canGoToNextMonth)

            viewModel.onAction(CalendarAction.NextMonth)
            awaitUntil { it.month == YearMonth(2026, 3) }

            // 이번 달에서는 다음 달로 가지 않는다.
            viewModel.onAction(CalendarAction.NextMonth)
            expectNoEvents()
        }
    }

    @Test
    fun 예측이_있으면_예정일이_든_달까지_넘겨_볼_수_있다() = runTest {
        // 3월 1일 시작, 기본값(주기 28일·기간 5일)으로 예정일은 3/29, 4/26, 5/24.
        val repository = InMemoryPeriodRepository(listOf(Period(id = 1, startDate = LocalDate(2026, 3, 1))))
        val viewModel = createViewModel(repository)

        viewModel.uiState.test {
            val march = awaitUntil { !it.isLoading }
            assertTrue(march.canGoToNextMonth)
            assertTrue(march.day(LocalDate(2026, 3, 29)).isPredictedPeriod)

            viewModel.onAction(CalendarAction.NextMonth)
            awaitUntil { it.month == YearMonth(2026, 4) }
            viewModel.onAction(CalendarAction.NextMonth)
            val may = awaitUntil { it.month == YearMonth(2026, 5) }
            assertTrue(may.day(LocalDate(2026, 5, 28)).isPredictedPeriod)
            assertFalse(may.day(LocalDate(2026, 5, 28)).isSelectable)

            // 마지막 예정 기간(5/24~28)이 든 5월에서 멈춘다.
            assertFalse(may.canGoToNextMonth)
            viewModel.onAction(CalendarAction.NextMonth)
            expectNoEvents()
        }
    }

    @Test
    fun 다른_기록과_겹치는_날을_누르면_안내만_뜬다() = runTest {
        val repository = InMemoryPeriodRepository(
            listOf(Period(id = 1, startDate = LocalDate(2026, 2, 1), endDate = LocalDate(2026, 2, 5))),
        )
        val viewModel = createViewModel(repository)

        viewModel.uiState.test {
            awaitUntil { !it.isLoading }

            viewModel.onAction(CalendarAction.DayClicked(LocalDate(2026, 2, 3)))

            awaitUntil { it.message == CalendarMessage.OVERLAPS }
            assertEquals(1, repository.getPeriods().size)
        }
    }

    private fun CalendarUiState.day(date: LocalDate): CalendarDay =
        weeks.flatten().filterNotNull().first { it.date == date }

    private suspend fun ReceiveTurbine<CalendarUiState>.awaitUntil(
        predicate: (CalendarUiState) -> Boolean,
    ): CalendarUiState {
        while (true) {
            val item = awaitItem()
            if (predicate(item)) return item
        }
    }
}
