package com.dwlee.dalfam.server.ai

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CycleLengthsTest {

    @Test
    fun `시작일 사이의 일수를 오래된 것부터 센다`() {
        // Haiku가 28, 27, 29일로 잘못 센 날짜다.
        val snapshot = snapshot(starts = listOf("2026-08-22", "2026-09-19", "2026-10-17", "2026-11-15"))

        assertEquals(listOf(28, 28, 29), snapshot.recentCycleLengths())
    }

    @Test
    fun `시작일의 순서가 섞여 있어도 결과가 같다`() {
        val snapshot = snapshot(starts = listOf("2026-11-15", "2026-09-19", "2026-10-17"))

        assertEquals(listOf(28, 29), snapshot.recentCycleLengths())
    }

    @Test
    fun `기록을 빠뜨린 것으로 보이는 간격은 주기로 치지 않는다`() {
        // 28일, 84일(기록 누락), 28일
        val starts = listOf("2026-06-25", "2026-07-23", "2026-10-15", "2026-11-12")
        val snapshot = snapshot(starts, cycleDay = 35)

        assertEquals(listOf(28, 28), snapshot.recentCycleLengths())
        assertEquals(true, snapshot.isLongerThanAllRecorded())
    }

    @Test
    fun `시작일이 하나면 견줄 주기가 없다`() {
        val snapshot = snapshot(starts = listOf("2026-11-15"))

        assertEquals(emptyList(), snapshot.recentCycleLengths())
        assertNull(snapshot.isLongerThanAllRecorded())
    }

    @Test
    fun `오늘 시작해도 가장 긴 주기보다 길 때만 기록을 넘었다고 본다`() {
        // 가장 긴 주기는 29일. 30일째인 오늘 시작하면 이번 주기도 29일이다.
        val starts = listOf("2026-09-19", "2026-10-17", "2026-11-15")

        assertEquals(false, snapshot(starts, cycleDay = 30).isLongerThanAllRecorded())
        assertEquals(true, snapshot(starts, cycleDay = 31).isLongerThanAllRecorded())
    }

    @Test
    fun `예정일은 남은 날과 지난 날로 되짚는다`() {
        val today = LocalDate.parse("2026-12-16")

        // Haiku가 오늘(12월 16일)을 예정일이라고 한 적이 있다.
        val late = testSnapshot().copy(today = today, daysUntilNextPeriod = 0, daysLate = 4)
        assertEquals(LocalDate.parse("2026-12-12"), late.nextPeriodDate())
        val early = testSnapshot().copy(today = today, daysUntilNextPeriod = 5, daysLate = 0)
        assertEquals(LocalDate.parse("2026-12-21"), early.nextPeriodDate())
    }

    private fun snapshot(starts: List<String>, cycleDay: Int = 31) =
        testSnapshot(cycleDay = cycleDay).copy(recentStartDates = starts.map(LocalDate::parse))
}
