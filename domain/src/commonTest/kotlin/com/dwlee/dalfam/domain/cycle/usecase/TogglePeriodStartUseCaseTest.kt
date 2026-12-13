package com.dwlee.dalfam.domain.cycle.usecase

import com.dwlee.dalfam.domain.common.time.DateProvider
import com.dwlee.dalfam.domain.cycle.FakeCyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.FakePeriodRepository
import com.dwlee.dalfam.domain.cycle.date
import com.dwlee.dalfam.domain.cycle.model.Period
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class TogglePeriodStartUseCaseTest {
    private val today = date("2026-02-01")
    private val dateProvider = DateProvider { today }

    private fun toggle(repo: FakePeriodRepository) =
        TogglePeriodStartUseCase(repo, RecordPeriodStartUseCase(repo, FakeCyclePreferencesRepository(), dateProvider))

    @Test
    fun 기록이_없는_날을_누르면_시작일로_기록한다() = runTest {
        val repo = FakePeriodRepository()

        assertEquals(TogglePeriodStartResult.Added, toggle(repo)(date("2026-01-05")))
        assertEquals(listOf(date("2026-01-05")), repo.periods.map { it.startDate })
    }

    @Test
    fun 시작일을_다시_누르면_기록을_지운다() = runTest {
        val repo = FakePeriodRepository(listOf(Period(startDate = date("2026-01-05"), endDate = date("2026-01-09"))))

        assertEquals(TogglePeriodStartResult.Removed, toggle(repo)(date("2026-01-05")))
        assertEquals(emptyList(), repo.periods)
    }

    @Test
    fun 다른_시작일은_그대로_둔다() = runTest {
        val repo = FakePeriodRepository(
            listOf(
                Period(startDate = date("2026-01-01"), endDate = date("2026-01-05")),
                Period(startDate = date("2026-01-29")),
            ),
        )

        toggle(repo)(date("2026-01-29"))

        assertEquals(listOf(date("2026-01-01")), repo.periods.map { it.startDate })
    }

    @Test
    fun 기록_규칙은_RecordPeriodStartUseCase를_따른다() = runTest {
        val repo = FakePeriodRepository(listOf(Period(startDate = date("2026-01-04"), endDate = date("2026-01-08"))))

        assertEquals(TogglePeriodStartResult.FutureDate, toggle(repo)(date("2026-02-02")))
        assertEquals(TogglePeriodStartResult.Overlaps, toggle(repo)(date("2026-01-06")))
        assertEquals(1, repo.periods.size)
    }
}
