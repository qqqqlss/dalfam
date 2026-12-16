package com.dwlee.dalfam.domain.aistatus.usecase

import com.dwlee.dalfam.domain.aistatus.model.CycleSnapshot
import com.dwlee.dalfam.domain.cycle.model.CyclePreferences
import com.dwlee.dalfam.domain.cycle.model.Period
import com.dwlee.dalfam.domain.cycle.usecase.GetCycleStatusUseCase
import kotlinx.datetime.LocalDate

/**
 * 기록에서 AI에 보낼 값만 골라 담는다. 순수 함수다.
 *
 * 며칠째·며칠 지남 같은 숫자는 앱이 계산해 보낸다. AI는 날짜 계산을 틀릴 수 있다(ADR 0013).
 *
 * @return 오늘 이전에 시작한 기록이 하나도 없으면 null.
 */
class GetCycleSnapshotUseCase(
    private val getCycleStatus: GetCycleStatusUseCase = GetCycleStatusUseCase(),
) {
    operator fun invoke(
        periods: List<Period>,
        today: LocalDate,
        preferences: CyclePreferences = CyclePreferences(),
    ): CycleSnapshot? {
        val status = getCycleStatus(periods, today, preferences) ?: return null

        return CycleSnapshot(
            today = today,
            recentStartDates = periods.map { it.startDate }
                .filter { it <= today }
                .sorted()
                .takeLast(CycleSnapshot.MAX_START_DATES),
            cycleDay = status.cycleDay,
            phase = status.phase,
            fertility = status.fertility,
            fertileWindow = status.prediction.fertileWindow,
            daysUntilNextPeriod = status.daysUntilNextPeriod,
            daysLate = status.daysLate,
            averageCycleLength = status.stats.averageCycleLength,
            averagePeriodLength = status.stats.averagePeriodLength,
            recordedCycleCount = status.stats.sampleSize,
            alerts = status.alerts,
        )
    }
}
