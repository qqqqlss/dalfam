package com.dwlee.dalfam.server.ai

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min

/**
 * 앱이 계산해 보내는 주기 요약 값. AI에 넘기는 건강 정보는 이것이 전부다(ADR 0010).
 *
 * 날짜는 받지 않는다. "며칠째", "며칠 지남"만으로 상태를 설명할 수 있어서, 실제 생리 날짜를 기기 밖으로
 * 내보낼 이유가 없다.
 *
 * @property cycleDay 현재 주기의 몇 번째 날인지(시작일 = 1).
 * @property daysUntilNextPeriod 다음 예정일까지 남은 일수. 지났으면 0.
 * @property daysLate 예정일이 지난 일수. 지나지 않았으면 0.
 * @property recordedCycleCount 평균을 내는 데 쓴 주기 수. 0이면 평균이 기록이 아니라 설정값이나 기본값이다.
 * @property alerts 앱이 규칙으로 찾은 진료 상담 신호. AI가 판단하지 않는다.
 */
data class CycleSnapshot(
    @field:Min(1)
    val cycleDay: Int,
    val phase: CyclePhase,
    @field:Min(0)
    val daysUntilNextPeriod: Int,
    @field:Min(0)
    val daysLate: Int,
    // 범위는 앱이 정상 기록으로 보는 범위(주기 15~60일, 기간 1~14일)와 같다.
    @field:Min(15)
    @field:Max(60)
    val averageCycleLength: Int,
    @field:Min(1)
    @field:Max(14)
    val averagePeriodLength: Int,
    @field:Min(0)
    val recordedCycleCount: Int,
    val alerts: Set<CycleAlert> = emptySet(),
)

/** 주기 단계. 앱 domain의 CyclePhase와 이름을 맞춘다. */
enum class CyclePhase { MENSTRUAL, FOLLICULAR, OVULATION, LUTEAL }

/** 진료 상담을 권할 만한 신호. 앱 domain의 CycleAlert와 이름을 맞춘다. */
enum class CycleAlert { SHORT_CYCLE, LONG_CYCLE, IRREGULAR }
