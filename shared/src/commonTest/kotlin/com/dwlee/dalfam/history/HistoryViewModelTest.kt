package com.dwlee.dalfam.history

import app.cash.turbine.test
import com.dwlee.dalfam.InMemoryPeriodRepository
import com.dwlee.dalfam.domain.cycle.model.Period
import com.dwlee.dalfam.domain.cycle.usecase.ObservePeriodHistoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun 처음에는_로딩_상태다() {
        val viewModel = HistoryViewModel(ObservePeriodHistoryUseCase(InMemoryPeriodRepository()))

        assertEquals(HistoryUiState(isLoading = true), viewModel.uiState.value)
    }

    @Test
    fun 기록을_최근_것부터_보여준다() = runTest {
        val older = Period(id = 1, startDate = LocalDate(2026, 2, 1), endDate = LocalDate(2026, 2, 5))
        val newer = Period(id = 2, startDate = LocalDate(2026, 3, 1))
        val viewModel = HistoryViewModel(ObservePeriodHistoryUseCase(InMemoryPeriodRepository(listOf(older, newer))))

        viewModel.uiState.test {
            var state = awaitItem()
            while (state.isLoading) state = awaitItem()

            assertEquals(listOf(newer, older), state.periods)
        }
    }
}
