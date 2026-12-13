package com.dwlee.dalfam.domain.cycle.model

import kotlinx.datetime.LocalDate

/**
 * 현재 주기에 대한 예측. 모든 날짜는 달력 계산법 기반 추정치다.
 *
 * - 배란 예상 기간 = 다음 생리 예정일 − 16일 ~ − 12일 (황체기 14 ± 2일)
 * - 가임기 = 배란 예상 기간 시작 − 5일 ~ 끝 + 1일
 *
 * 배란일을 하루로 콕 집지 않는다. 날짜 기록만으로는 그만큼 정확히 알 수 없다.
 */
data class CyclePrediction(
    val currentCycleStart: LocalDate,
    val nextPeriodStart: LocalDate,
    val ovulationWindow: ClosedRange<LocalDate>,
    val fertileWindow: ClosedRange<LocalDate>,
)
