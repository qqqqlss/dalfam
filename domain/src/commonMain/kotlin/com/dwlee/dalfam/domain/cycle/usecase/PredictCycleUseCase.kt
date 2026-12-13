package com.dwlee.dalfam.domain.cycle.usecase

import com.dwlee.dalfam.domain.cycle.model.CyclePrediction
import com.dwlee.dalfam.domain.cycle.model.CycleStats
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/**
 * 현재 주기 시작일과 통계로 다음 예정일·배란 예상 기간·가임기를 추정한다 (달력 계산법).
 *
 * 배란 후 다음 생리까지(황체기)가 사람·달마다 흔들리므로 배란도 기간으로 둔다.
 * 평균 28일 주기면 가임기는 8일차 ~ 18일차(11일)가 된다.
 */
class PredictCycleUseCase {

    operator fun invoke(currentCycleStart: LocalDate, stats: CycleStats): CyclePrediction {
        val nextPeriodStart = currentCycleStart.plus(stats.averageCycleLength, DateTimeUnit.DAY)
        // 황체기가 길수록 배란이 일찍 온다. 그래서 MAX가 기간의 시작, MIN이 끝이다.
        val ovulationStart = nextPeriodStart.minus(LUTEAL_PHASE_MAX_DAYS, DateTimeUnit.DAY)
        val ovulationEnd = nextPeriodStart.minus(LUTEAL_PHASE_MIN_DAYS, DateTimeUnit.DAY)
        val fertileStart = ovulationStart.minus(FERTILE_DAYS_BEFORE_OVULATION, DateTimeUnit.DAY)
        val fertileEnd = ovulationEnd.plus(FERTILE_DAYS_AFTER_OVULATION, DateTimeUnit.DAY)

        return CyclePrediction(
            currentCycleStart = currentCycleStart,
            nextPeriodStart = nextPeriodStart,
            ovulationWindow = ovulationStart..ovulationEnd,
            fertileWindow = fertileStart..fertileEnd,
        )
    }

    companion object {
        /** 배란 후 다음 생리까지는 보통 14일 안팎(12~16일). */
        const val LUTEAL_PHASE_MIN_DAYS = 12
        const val LUTEAL_PHASE_MAX_DAYS = 16

        /** 정자는 몸 안에서 최대 약 5일 산다. */
        const val FERTILE_DAYS_BEFORE_OVULATION = 5

        /** 난자는 배란 후 12~24시간 산다. 넉넉히 하루. */
        const val FERTILE_DAYS_AFTER_OVULATION = 1
    }
}
