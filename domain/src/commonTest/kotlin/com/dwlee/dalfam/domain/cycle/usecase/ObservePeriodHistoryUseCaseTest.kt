package com.dwlee.dalfam.domain.cycle.usecase

import com.dwlee.dalfam.domain.cycle.FakePeriodRepository
import com.dwlee.dalfam.domain.cycle.date
import com.dwlee.dalfam.domain.cycle.model.Period
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ObservePeriodHistoryUseCaseTest {

    @Test
    fun 최근_기록부터_흘려보낸다() = runTest {
        val repository = FakePeriodRepository(
            listOf(
                Period(startDate = date("2026-01-03"), endDate = date("2026-01-07")),
                Period(startDate = date("2026-03-01")),
                Period(startDate = date("2026-02-01"), endDate = date("2026-02-05")),
            ),
        )

        val history = ObservePeriodHistoryUseCase(repository)().first()

        assertEquals(
            listOf(date("2026-03-01"), date("2026-02-01"), date("2026-01-03")),
            history.map { it.startDate },
        )
    }

    @Test
    fun 기록이_없으면_빈_목록이다() = runTest {
        val history = ObservePeriodHistoryUseCase(FakePeriodRepository())().first()

        assertEquals(emptyList(), history)
    }
}
