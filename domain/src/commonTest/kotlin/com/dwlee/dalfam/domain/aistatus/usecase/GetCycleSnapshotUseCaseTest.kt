package com.dwlee.dalfam.domain.aistatus.usecase

import com.dwlee.dalfam.domain.aistatus.model.CycleSnapshot
import com.dwlee.dalfam.domain.cycle.date
import com.dwlee.dalfam.domain.cycle.model.CycleAlert
import com.dwlee.dalfam.domain.cycle.model.CyclePhase
import com.dwlee.dalfam.domain.cycle.model.Fertility
import com.dwlee.dalfam.domain.cycle.model.Period
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GetCycleSnapshotUseCaseTest {
    private val getCycleSnapshot = GetCycleSnapshotUseCase()

    /** 서버의 요청 예시(`server/src/test/resources/contract/status-request.json`)와 같은 기록이다. */
    @Test
    fun 기록에서_보낼_값을_계산한다() {
        val starts = listOf("2026-07-28", "2026-08-21", "2026-09-22", "2026-10-17", "2026-11-15").map(::date)

        val snapshot = getCycleSnapshot(starts.map { Period(startDate = it) }, today = date("2026-12-15"))

        assertEquals(
            CycleSnapshot(
                today = date("2026-12-15"),
                recentStartDates = starts,
                cycleDay = 31,
                phase = CyclePhase.LUTEAL,
                fertility = Fertility.LOW,
                fertileWindow = date("2026-11-22")..date("2026-12-02"),
                daysUntilNextPeriod = 0,
                daysLate = 2,
                averageCycleLength = 28,
                averagePeriodLength = 5,
                recordedCycleCount = 4,
                alerts = setOf(CycleAlert.IRREGULAR),
            ),
            snapshot,
        )
    }

    @Test
    fun 시작일은_최근_13개만_오래된_것부터_담는다() {
        val starts = List(15) { date("2025-01-01").plus(it * 28, DateTimeUnit.DAY) }

        val snapshot = getCycleSnapshot(starts.reversed().map { Period(startDate = it) }, today = starts.last())

        assertEquals(starts.takeLast(13), snapshot?.recentStartDates)
    }

    @Test
    fun 오늘_이전에_시작한_기록이_없으면_null이다() {
        assertNull(getCycleSnapshot(emptyList(), today = date("2026-12-15")))
        assertNull(getCycleSnapshot(listOf(Period(startDate = date("2026-12-16"))), today = date("2026-12-15")))
    }
}
