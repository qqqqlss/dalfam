package com.dwlee.dalfam.common.calendar

import com.dwlee.dalfam.domain.cycle.model.PeriodCalendar
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MonthGridTest {
    private val today = LocalDate(2026, 12, 12)
    private val emptyCalendar = PeriodCalendar(today = today, startDates = emptySet(), periodDays = emptySet())

    @Test
    fun 일요일부터_7칸씩_나누고_앞뒤를_빈칸으로_채운다() {
        // 2026-12-01은 화요일이다. 첫 주는 일·월 두 칸이 비고, 31일(목) 뒤로 금·토 두 칸이 빈다.
        val weeks = buildMonthGrid(YearMonth(2026, 12), emptyCalendar)

        assertEquals(5, weeks.size)
        assertTrue(weeks.all { it.size == 7 })
        assertEquals(listOf(null, null), weeks.first().take(2))
        assertEquals(1, weeks.first()[2]?.date?.day)
        assertEquals(31, weeks.last()[4]?.date?.day)
        assertEquals(listOf(null, null), weeks.last().takeLast(2))
    }

    @Test
    fun 일요일에_시작하는_달은_앞_빈칸이_없다() {
        // 2026-11-01은 일요일이다.
        val weeks = buildMonthGrid(YearMonth(2026, 11), emptyCalendar)

        assertEquals(1, weeks.first().first()?.date?.day)
    }

    @Test
    fun 시작일_기간_오늘_미래를_표시한다() {
        val calendar = emptyCalendar.copy(
            startDates = setOf(LocalDate(2026, 12, 3)),
            periodDays = setOf(LocalDate(2026, 12, 3), LocalDate(2026, 12, 4)),
        )
        val days = buildMonthGrid(YearMonth(2026, 12), calendar).flatten().filterNotNull().associateBy { it.date.day }

        assertEquals(CalendarDay(LocalDate(2026, 12, 3), isStart = true, isPeriod = true, isToday = false, isSelectable = true), days[3])
        assertEquals(CalendarDay(LocalDate(2026, 12, 4), isStart = false, isPeriod = true, isToday = false, isSelectable = true), days[4])
        assertEquals(CalendarDay(today, isStart = false, isPeriod = false, isToday = true, isSelectable = true), days[12])
        assertEquals(false, days[13]?.isSelectable)
    }

    @Test
    fun 예정_기간_가임기_배란일을_표시한다() {
        val calendar = emptyCalendar.copy(
            predictedPeriodDays = setOf(LocalDate(2026, 12, 30)),
            fertileDays = setOf(LocalDate(2026, 12, 15), LocalDate(2026, 12, 16)),
            ovulationDays = setOf(LocalDate(2026, 12, 16)),
        )
        val days = buildMonthGrid(YearMonth(2026, 12), calendar).flatten().filterNotNull().associateBy { it.date.day }

        assertTrue(days.getValue(30).isPredictedPeriod)
        assertTrue(days.getValue(15).isFertile)
        assertEquals(false, days.getValue(15).isOvulation)
        assertTrue(days.getValue(16).isFertile && days.getValue(16).isOvulation)
    }
}
