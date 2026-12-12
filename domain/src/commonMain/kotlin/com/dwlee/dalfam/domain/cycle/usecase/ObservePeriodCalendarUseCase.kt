package com.dwlee.dalfam.domain.cycle.usecase

import com.dwlee.dalfam.domain.common.time.DateProvider
import com.dwlee.dalfam.domain.cycle.PeriodRepository
import com.dwlee.dalfam.domain.cycle.model.PeriodCalendar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus

/**
 * 기록이 바뀔 때마다 달력에 칠할 날짜를 다시 계산해 흘려보낸다.
 *
 * 진행 중인 기록(종료일 없음)은 평균 기간만큼 이어진다고 본다.
 * 홈 화면이 "생리 중"을 판단하는 방식([GetCycleStatusUseCase])과 같다.
 */
class ObservePeriodCalendarUseCase(
    private val repository: PeriodRepository,
    private val dateProvider: DateProvider,
    private val calculateStats: CalculateCycleStatsUseCase = CalculateCycleStatsUseCase(),
) {
    operator fun invoke(): Flow<PeriodCalendar> =
        repository.observePeriods().map { periods ->
            val averagePeriodLength = calculateStats(periods).averagePeriodLength
            val periodDays = periods.flatMapTo(mutableSetOf()) { period ->
                val end = period.endDate ?: period.startDate.plus(averagePeriodLength - 1, DateTimeUnit.DAY)
                period.startDate..end
            }
            PeriodCalendar(
                today = dateProvider.today(),
                startDates = periods.mapTo(mutableSetOf()) { it.startDate },
                periodDays = periodDays,
            )
        }
}
