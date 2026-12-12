package com.dwlee.dalfam.domain.cycle.usecase

import com.dwlee.dalfam.domain.common.time.DateProvider
import com.dwlee.dalfam.domain.cycle.FakePeriodRepository
import com.dwlee.dalfam.domain.cycle.date
import com.dwlee.dalfam.domain.cycle.model.Period
import com.dwlee.dalfam.domain.cycle.model.PeriodCalendar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ObservePeriodCalendarUseCaseTest {
    private val today = date("2026-02-03")
    private val dateProvider = DateProvider { today }

    @Test
    fun 시작일과_생리_기간을_흘려보낸다() = runTest {
        val repo = FakePeriodRepository(
            listOf(
                Period(startDate = date("2026-01-04"), endDate = date("2026-01-06")),
                // 진행 중: 평균 기간(위 기록 하나로 3일)만큼 이어진다고 본다.
                Period(startDate = date("2026-02-01")),
            ),
        )

        val calendar = ObservePeriodCalendarUseCase(repo, dateProvider)().first()

        assertEquals(
            PeriodCalendar(
                today = today,
                startDates = setOf(date("2026-01-04"), date("2026-02-01")),
                periodDays = setOf(
                    date("2026-01-04"), date("2026-01-05"), date("2026-01-06"),
                    date("2026-02-01"), date("2026-02-02"), date("2026-02-03"),
                ),
            ),
            calendar,
        )
    }

    @Test
    fun 기록이_없으면_빈_달력이다() = runTest {
        val calendar = ObservePeriodCalendarUseCase(FakePeriodRepository(), dateProvider)().first()

        assertEquals(PeriodCalendar(today = today, startDates = emptySet(), periodDays = emptySet()), calendar)
    }
}
