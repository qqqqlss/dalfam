package com.dwlee.dalfam.domain.cycle.usecase

import com.dwlee.dalfam.domain.common.time.DateProvider
import com.dwlee.dalfam.domain.cycle.CyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.PeriodRepository
import com.dwlee.dalfam.domain.cycle.model.CyclePrediction
import com.dwlee.dalfam.domain.cycle.model.CycleStats
import com.dwlee.dalfam.domain.cycle.model.Period
import com.dwlee.dalfam.domain.cycle.model.PeriodCalendar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/**
 * 기록이나 평소 주기 설정이 바뀔 때마다 달력에 칠할 날짜를 다시 계산해 흘려보낸다.
 *
 * - 기록: 진행 중인 기록(종료일 없음)은 평균 기간만큼 이어진다고 본다.
 *   홈 화면이 "생리 중"을 판단하는 방식([GetCycleStatusUseCase])과 같다.
 * - 예측: 오늘 이전에 시작한 가장 최근 기록부터 [PREDICTED_CYCLES]번의 주기를 내다본다.
 *   주기 하나의 계산은 홈 화면과 같은 [PredictCycleUseCase]를 쓰고, 그 결과의 다음 예정일을
 *   다시 넣어 그다음 주기를 구한다.
 * - 예측은 오늘부터만 담는다. 지난 날은 기록이 사실이고, 지나간 예측은 의미가 없다.
 *   예정일이 지났는데 기록이 없으면(늦어지는 중) 예정 기간 중 남은 날만 보인다.
 */
class ObservePeriodCalendarUseCase(
    private val repository: PeriodRepository,
    private val preferencesRepository: CyclePreferencesRepository,
    private val dateProvider: DateProvider,
    private val calculateStats: CalculateCycleStatsUseCase = CalculateCycleStatsUseCase(),
    private val predictCycle: PredictCycleUseCase = PredictCycleUseCase(),
) {
    operator fun invoke(): Flow<PeriodCalendar> =
        combine(repository.observePeriods(), preferencesRepository.observe()) { periods, preferences ->
            val today = dateProvider.today()
            val stats = calculateStats(periods, preferences)
            val periodDays = periods.flatMapTo(mutableSetOf()) { period ->
                val end = period.endDate ?: period.startDate.plusDays(stats.averagePeriodLength - 1)
                period.startDate..end
            }
            val predictions = predictUpcomingCycles(periods, today, stats)

            PeriodCalendar(
                today = today,
                startDates = periods.mapTo(mutableSetOf()) { it.startDate },
                periodDays = periodDays,
                predictedPeriodDays = predictions
                    .flatMap { it.nextPeriodStart..it.nextPeriodStart.plusDays(stats.averagePeriodLength - 1) }
                    .fromToday(today),
                fertileDays = predictions.flatMap { it.fertileWindow.days() }.fromToday(today),
                ovulationDays = predictions.flatMap { it.ovulationWindow.days() }.fromToday(today),
            )
        }

    private fun predictUpcomingCycles(
        periods: List<Period>,
        today: LocalDate,
        stats: CycleStats,
    ): List<CyclePrediction> {
        val current = periods.filter { it.startDate <= today }.maxByOrNull { it.startDate } ?: return emptyList()
        // 첫 값에서 시작해, 앞 결과로 다음 값을 만드는 수열. 필요한 만큼만(take) 계산한다.
        return generateSequence(predictCycle(current.startDate, stats)) { previous ->
            predictCycle(previous.nextPeriodStart, stats)
        }.take(PREDICTED_CYCLES).toList()
    }

    private fun LocalDate.plusDays(days: Int): LocalDate = plus(days, DateTimeUnit.DAY)

    /** `ClosedRange`는 날짜를 하나씩 돌 수 없어서, 돌 수 있는 `LocalDateRange`(`..`)로 바꾼다. */
    private fun ClosedRange<LocalDate>.days(): Iterable<LocalDate> = start..endInclusive

    private fun List<LocalDate>.fromToday(today: LocalDate): Set<LocalDate> = filterTo(mutableSetOf()) { it >= today }

    companion object {
        /** 달력에 보여 줄 앞으로의 주기 수. 평균 28일이면 약 석 달이다. */
        const val PREDICTED_CYCLES = 3
    }
}
