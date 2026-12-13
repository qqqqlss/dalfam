package com.dwlee.dalfam.domain.notification.usecase

import com.dwlee.dalfam.domain.cycle.date
import com.dwlee.dalfam.domain.cycle.model.CyclePreferences
import com.dwlee.dalfam.domain.cycle.model.Period
import com.dwlee.dalfam.domain.notification.model.PeriodReminder
import com.dwlee.dalfam.domain.notification.model.ReminderSettings
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GetPeriodReminderUseCaseTest {
    // 1월 4일, 2월 1일 시작 → 주기 28일 → 다음 예정일 3월 1일.
    private val periods = listOf(
        Period(startDate = date("2026-01-04"), endDate = date("2026-01-06")),
        Period(startDate = date("2026-02-01")),
    )
    private val enabled = ReminderSettings(isEnabled = true, daysBefore = 2)

    private val getReminder = GetPeriodReminderUseCase()

    private fun reminder(
        now: String,
        settings: ReminderSettings = enabled,
        periods: List<Period> = this.periods,
        preferences: CyclePreferences = CyclePreferences(),
    ) = getReminder(periods, preferences, settings, LocalDateTime.parse(now))

    @Test
    fun 예정일_며칠_전_오전_9시에_알린다() {
        assertEquals(
            PeriodReminder(triggerAt = LocalDateTime.parse("2026-02-27T09:00"), daysBefore = 2),
            reminder(now = "2026-02-10T20:00"),
        )
        assertEquals(
            LocalDateTime.parse("2026-02-26T09:00"),
            reminder(now = "2026-02-10T20:00", settings = enabled.copy(daysBefore = 3))?.triggerAt,
        )
    }

    @Test
    fun 꺼져_있으면_알리지_않는다() {
        assertNull(reminder(now = "2026-02-10T20:00", settings = enabled.copy(isEnabled = false)))
    }

    @Test
    fun 기록이_없으면_알리지_않는다() {
        assertNull(reminder(now = "2026-02-10T20:00", periods = emptyList()))
    }

    @Test
    fun 알림_시각이_지났으면_알리지_않는다() {
        // 알림 당일 오전 9시 전에는 예약하고, 9시부터는 이미 지난 것으로 본다.
        assertEquals(LocalDateTime.parse("2026-02-27T09:00"), reminder(now = "2026-02-27T08:59")?.triggerAt)
        assertNull(reminder(now = "2026-02-27T09:00"))
        assertNull(reminder(now = "2026-02-28T12:00"))
    }

    @Test
    fun 예정일이_지나도_알리지_않는다() {
        assertNull(reminder(now = "2026-03-05T08:00"))
    }

    @Test
    fun 기록이_하나뿐이면_평소_주기_설정으로_계산한다() {
        // 2월 1일 시작, 평소 주기 30일 → 예정일 3월 3일 → 2일 전 3월 1일.
        assertEquals(
            LocalDateTime.parse("2026-03-01T09:00"),
            reminder(
                now = "2026-02-10T20:00",
                periods = listOf(Period(startDate = date("2026-02-01"))),
                preferences = CyclePreferences(typicalCycleLength = 30),
            )?.triggerAt,
        )
    }
}
