package com.dwlee.dalfam.server.ai

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Size
import java.time.LocalDate

/**
 * AI가 현재 상태를 볼 때 쓰는 값. AI에 넘기는 건강 정보는 이것이 전부다(ADR 0013).
 *
 * 기록한 날짜와, 그 날짜로 앱이 계산한 값을 함께 받는다. AI는 날짜에서 흐름을 읽고, 며칠째·며칠 지남 같은
 * 숫자는 직접 세지 않고 앱이 계산한 값을 쓴다. AI는 날짜 계산을 틀릴 수 있다. 주기 길이와 예정일은 서버가
 * 계산해 더한다([recentCycleLengths], [nextPeriodDate]).
 *
 * @property today 사용자 기기의 오늘 날짜.
 * @property recentStartDates 기록한 생리 시작일 중 최근 것. 최대 [MAX_START_DATES]개.
 * @property cycleDay 현재 주기의 몇 번째 날인지(시작일 = 1).
 * @property daysUntilNextPeriod 다음 예정일까지 남은 일수. 지났으면 0.
 * @property daysLate 예정일이 지난 일수. 지나지 않았으면 0.
 * @property fertility 오늘 임신될 가능성의 추정치. 이미 임신했는지는 알려 주지 않는다. LOW도 임신이 안 된다는
 *   뜻이 아니다.
 * @property fertileWindowStart 이번 주기의 예상 가임기 시작일. 예정일이 지났을 때 이미 임신했을 가능성을 따지는 데 쓴다.
 * @property fertileWindowEnd 이번 주기의 예상 가임기 마지막 날.
 * @property recordedCycleCount 평균을 내는 데 쓴 주기 수. 0이면 평균이 기록이 아니라 설정값이나 기본값이다.
 * @property alerts 앱이 규칙으로 찾은 진료 상담 신호. AI가 판단하지 않는다.
 */
data class CycleSnapshot(
    val today: LocalDate,
    @field:Size(min = 1, max = MAX_START_DATES)
    val recentStartDates: List<LocalDate>,
    @field:Min(1)
    val cycleDay: Int,
    val phase: CyclePhase,
    val fertility: Fertility,
    val fertileWindowStart: LocalDate,
    val fertileWindowEnd: LocalDate,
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
) {
    companion object {
        /** 시작일 13개면 주기 12번, 약 1년이다. */
        const val MAX_START_DATES = 13
    }
}

/** 주기 단계. 앱 domain의 CyclePhase와 이름을 맞춘다. */
enum class CyclePhase { MENSTRUAL, FOLLICULAR, OVULATION, LUTEAL }

/** 오늘 임신될 가능성의 추정치. 앱 domain의 Fertility와 이름을 맞춘다. */
enum class Fertility { LOW, HIGH, PEAK }

/** 진료 상담을 권할 만한 신호. 앱 domain의 CycleAlert와 이름을 맞춘다. */
enum class CycleAlert { SHORT_CYCLE, LONG_CYCLE, IRREGULAR }
