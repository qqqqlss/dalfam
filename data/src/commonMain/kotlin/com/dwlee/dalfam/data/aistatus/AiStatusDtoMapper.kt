package com.dwlee.dalfam.data.aistatus

import com.dwlee.dalfam.domain.aistatus.model.AiQuota
import com.dwlee.dalfam.domain.aistatus.model.AiRequestKind
import com.dwlee.dalfam.domain.aistatus.model.AiStatusReport
import com.dwlee.dalfam.domain.aistatus.model.CycleSnapshot
import com.dwlee.dalfam.domain.aistatus.model.Likelihood
import com.dwlee.dalfam.domain.aistatus.model.Possibility
import com.dwlee.dalfam.domain.cycle.model.CycleAlert
import com.dwlee.dalfam.domain.cycle.model.CyclePhase
import com.dwlee.dalfam.domain.cycle.model.Fertility
import kotlinx.datetime.LocalDate

internal fun AiRequestKind.toDto(): RequestKindDto = when (this) {
    AiRequestKind.AUTO -> RequestKindDto.AUTO
    AiRequestKind.MANUAL -> RequestKindDto.MANUAL
}

internal fun CycleSnapshot.toDto() = SnapshotDto(
    today = today,
    recentStartDates = recentStartDates,
    cycleDay = cycleDay,
    phase = when (phase) {
        CyclePhase.MENSTRUAL -> PhaseDto.MENSTRUAL
        CyclePhase.FOLLICULAR -> PhaseDto.FOLLICULAR
        CyclePhase.OVULATION -> PhaseDto.OVULATION
        CyclePhase.LUTEAL -> PhaseDto.LUTEAL
    },
    fertility = when (fertility) {
        Fertility.LOW -> FertilityDto.LOW
        Fertility.HIGH -> FertilityDto.HIGH
        Fertility.PEAK -> FertilityDto.PEAK
    },
    fertileWindowStart = fertileWindow.start,
    fertileWindowEnd = fertileWindow.endInclusive,
    daysUntilNextPeriod = daysUntilNextPeriod,
    daysLate = daysLate,
    averageCycleLength = averageCycleLength,
    averagePeriodLength = averagePeriodLength,
    recordedCycleCount = recordedCycleCount,
    alerts = alerts.map { alert ->
        when (alert) {
            CycleAlert.SHORT_CYCLE -> AlertDto.SHORT_CYCLE
            CycleAlert.LONG_CYCLE -> AlertDto.LONG_CYCLE
            CycleAlert.IRREGULAR -> AlertDto.IRREGULAR
        }
    },
)

internal fun StatusResponseDto.toReport() = AiStatusReport(
    summary = summary,
    observations = observations,
    possibilities = possibilities.map { possibility ->
        Possibility(
            title = possibility.title,
            likelihood = when (possibility.likelihood) {
                LikelihoodDto.LIKELY -> Likelihood.LIKELY
                LikelihoodDto.POSSIBLE -> Likelihood.POSSIBLE
                LikelihoodDto.UNLIKELY -> Likelihood.UNLIKELY
            },
            reason = possibility.reason,
        )
    },
    consultReasons = consultReasons,
)

/** 화면에 보이는 횟수는 새로고침(manual)뿐이다. 자동 분석(auto)은 서버가 알아서 막는다. */
internal fun QuotaDto.toDomain(date: LocalDate) =
    AiQuota(date = date, remaining = manual.remaining, limit = manual.limit)
