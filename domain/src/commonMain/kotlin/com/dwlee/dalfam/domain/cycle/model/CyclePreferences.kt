package com.dwlee.dalfam.domain.cycle.model

/**
 * 사용자가 직접 알려 준 평소 주기.
 *
 * 기록이 모자랄 때(계산할 주기가 하나도 없을 때)만 쓴다. 기록으로 평균을 낼 수 있으면 기록이 우선이다.
 * 실제 기록이 사용자의 기억보다 정확하기 때문이다.
 *
 * @property typicalCycleLength 평소 주기(일). null이면 모름 → [CycleStats.DEFAULT_CYCLE_LENGTH].
 * @property typicalPeriodLength 평소 생리 기간(일). null이면 모름 → [CycleStats.DEFAULT_PERIOD_LENGTH].
 */
data class CyclePreferences(
    val typicalCycleLength: Int? = null,
    val typicalPeriodLength: Int? = null,
)
