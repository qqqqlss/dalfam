package com.dwlee.dalfam.server.ai

import java.time.LocalDate

/** 예정일이 이틀 지난 가상의 기록. 실제 사람의 기록이 아니다. */
fun testSnapshot(cycleDay: Int = 31, alerts: Set<CycleAlert> = emptySet()) = CycleSnapshot(
    today = LocalDate.of(2026, 12, 15),
    recentStartDates = listOf(LocalDate.of(2026, 10, 17), LocalDate.of(2026, 11, 15)),
    cycleDay = cycleDay,
    phase = CyclePhase.LUTEAL,
    fertility = Fertility.LOW,
    fertileWindowStart = LocalDate.of(2026, 11, 22),
    fertileWindowEnd = LocalDate.of(2026, 12, 2),
    daysUntilNextPeriod = 0,
    daysLate = 2,
    averageCycleLength = 28,
    averagePeriodLength = 5,
    recordedCycleCount = 1,
    alerts = alerts,
)
