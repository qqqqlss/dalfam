package com.dwlee.dalfam.common.calendar

import com.dwlee.dalfam.domain.cycle.model.PeriodCalendar
import kotlinx.datetime.YearMonth
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.onDay
import kotlinx.datetime.yearMonth

/**
 * 한 달을 달력 모양(일요일부터 7칸씩)으로 나눈다.
 *
 * 첫 주 앞과 마지막 주 뒤의 빈칸은 null로 채워 모든 주가 7칸이 되게 한다.
 * Compose와 무관한 순수 함수라 화면 없이 테스트할 수 있다.
 */
fun buildMonthGrid(month: YearMonth, calendar: PeriodCalendar): List<List<CalendarDay?>> {
    // isoDayNumber: 월=1 … 일=7. 일요일을 0으로 바꾸면 "첫날 앞 빈칸 수"가 된다.
    val leadingBlanks = month.firstDay.dayOfWeek.isoDayNumber % DAYS_IN_WEEK

    val days = (1..month.numberOfDays).map { day ->
        val date = month.onDay(day)
        CalendarDay(
            date = date,
            isStart = date in calendar.startDates,
            isPeriod = date in calendar.periodDays,
            isToday = date == calendar.today,
            isSelectable = date <= calendar.today,
            isPredictedPeriod = date in calendar.predictedPeriodDays,
            isFertile = date in calendar.fertileDays,
            isOvulation = date in calendar.ovulationDays,
        )
    }

    val cells = List(leadingBlanks) { null } + days
    val trailingBlanks = (DAYS_IN_WEEK - cells.size % DAYS_IN_WEEK) % DAYS_IN_WEEK
    return (cells + List(trailingBlanks) { null }).chunked(DAYS_IN_WEEK)
}

/**
 * 달력에서 넘겨 볼 수 있는 마지막 달. 미래 달은 예정일을 보러 가는 곳이라,
 * 볼 예측이 남아 있는 달까지만 간다. 예측이 없으면 이번 달까지.
 */
fun PeriodCalendar.lastViewableMonth(): YearMonth {
    val currentMonth = today.yearMonth
    return predictedPeriodDays.maxOrNull()?.yearMonth?.let { maxOf(it, currentMonth) } ?: currentMonth
}

private const val DAYS_IN_WEEK = 7
