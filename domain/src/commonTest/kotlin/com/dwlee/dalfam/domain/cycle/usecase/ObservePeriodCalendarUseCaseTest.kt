package com.dwlee.dalfam.domain.cycle.usecase

import com.dwlee.dalfam.domain.common.time.DateProvider
import com.dwlee.dalfam.domain.cycle.FakeCyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.FakePeriodRepository
import com.dwlee.dalfam.domain.cycle.date
import com.dwlee.dalfam.domain.cycle.model.CyclePreferences
import com.dwlee.dalfam.domain.cycle.model.Period
import com.dwlee.dalfam.domain.cycle.model.PeriodCalendar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class ObservePeriodCalendarUseCaseTest {
    // 1월 4일~6일(3일), 2월 1일 시작(진행 중). 주기 28일, 평균 기간 3일.
    private val periods = listOf(
        Period(startDate = date("2026-01-04"), endDate = date("2026-01-06")),
        Period(startDate = date("2026-02-01")),
    )

    private suspend fun observe(today: String, periods: List<Period> = this.periods): PeriodCalendar =
        ObservePeriodCalendarUseCase(
            FakePeriodRepository(periods),
            FakeCyclePreferencesRepository(),
            DateProvider { date(today) },
        )().first()

    @Test
    fun 시작일과_생리_기간을_흘려보낸다() = runTest {
        val calendar = observe(today = "2026-02-03")

        assertEquals(setOf(date("2026-01-04"), date("2026-02-01")), calendar.startDates)
        assertEquals(
            // 진행 중인 기록은 평균 기간(3일)만큼 이어진다고 본다.
            days("2026-01-04", "2026-01-06") + days("2026-02-01", "2026-02-03"),
            calendar.periodDays,
        )
    }

    @Test
    fun 앞으로_세_주기의_예정일_가임기_배란일을_흘려보낸다() = runTest {
        val calendar = observe(today = "2026-02-03")

        // 예정일 = 2/1 + 28일 = 3/1, 그다음은 28일씩. 기간은 평균 3일.
        assertEquals(
            days("2026-03-01", "2026-03-03") + days("2026-03-29", "2026-03-31") + days("2026-04-26", "2026-04-28"),
            calendar.predictedPeriodDays,
        )
        // 배란 예상 기간 = 예정일 − 16일 ~ − 12일, 가임기 = 그 시작 − 5일 ~ 끝 + 1일.
        assertEquals(
            days("2026-02-13", "2026-02-17") + days("2026-03-13", "2026-03-17") + days("2026-04-10", "2026-04-14"),
            calendar.ovulationDays,
        )
        assertEquals(
            days("2026-02-08", "2026-02-18") + days("2026-03-08", "2026-03-18") + days("2026-04-05", "2026-04-15"),
            calendar.fertileDays,
        )
    }

    @Test
    fun 예정일이_지났으면_오늘부터의_예측만_남는다() = runTest {
        // 예정일(3/1)이 지났는데 새 기록이 없다. 예측은 여전히 2/1 기준이다.
        val calendar = observe(today = "2026-03-03")

        assertEquals(
            setOf(date("2026-03-03")) + days("2026-03-29", "2026-03-31") + days("2026-04-26", "2026-04-28"),
            calendar.predictedPeriodDays,
        )
        assertEquals(days("2026-03-13", "2026-03-17") + days("2026-04-10", "2026-04-14"), calendar.ovulationDays)
    }

    @Test
    fun 기록이_모자랄_때_평소_주기를_바꾸면_예정일이_다시_계산된다() = runTest {
        // 기록이 하나뿐이라 주기를 계산할 수 없다 → 설정값(없으면 28일)을 쓴다.
        val preferences = FakeCyclePreferencesRepository()
        val useCase = ObservePeriodCalendarUseCase(
            FakePeriodRepository(listOf(Period(startDate = date("2026-02-01")))),
            preferences,
            DateProvider { date("2026-02-03") },
        )

        assertEquals(true, date("2026-03-01") in useCase().first().predictedPeriodDays) // 기본 28일

        preferences.update(CyclePreferences(typicalCycleLength = 35))

        val calendar = useCase().first()
        assertEquals(false, date("2026-03-01") in calendar.predictedPeriodDays)
        assertEquals(true, date("2026-03-08") in calendar.predictedPeriodDays) // 2/1 + 35일
    }

    @Test
    fun 기록이_없으면_빈_달력이다() = runTest {
        val calendar = observe(today = "2026-02-03", periods = emptyList())

        assertEquals(PeriodCalendar(today = date("2026-02-03"), startDates = emptySet(), periodDays = emptySet()), calendar)
    }

    private fun days(from: String, to: String): Set<LocalDate> =(date(from)..date(to)).toSet()
}
