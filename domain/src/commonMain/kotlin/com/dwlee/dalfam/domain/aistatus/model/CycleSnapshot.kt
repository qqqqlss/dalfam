package com.dwlee.dalfam.domain.aistatus.model

import com.dwlee.dalfam.domain.cycle.model.CycleAlert
import com.dwlee.dalfam.domain.cycle.model.CyclePhase
import com.dwlee.dalfam.domain.cycle.model.Fertility
import kotlinx.datetime.LocalDate

/**
 * AI에 보내는 건강 정보의 전부(ADR 0010·0013). 사용자가 동의했을 때만 기기 밖으로 나간다.
 *
 * 여기에 값을 더하면 나가는 정보가 는다. 동의 화면 문구를 함께 고치고 동의를 다시 받아야 한다.
 * 메모나 이름처럼 사용자가 쓴 글은 넣지 않는다.
 *
 * 값이 같으면 AI의 답도 다시 받을 필요가 없다. 그래서 저장해 둔 답이 최신인지도 이 값을 비교해서 안다.
 *
 * @property recentStartDates 생리 시작일 중 최근 것. 오래된 것부터, 최대 [MAX_START_DATES]개.
 * @property recordedCycleCount 평균을 내는 데 쓴 주기 수. 0이면 평균이 기록이 아니라 설정값이나 기본값이다.
 */
data class CycleSnapshot(
    val today: LocalDate,
    val recentStartDates: List<LocalDate>,
    val cycleDay: Int,
    val phase: CyclePhase,
    val fertility: Fertility,
    val fertileWindow: ClosedRange<LocalDate>,
    val daysUntilNextPeriod: Int,
    val daysLate: Int,
    val averageCycleLength: Int,
    val averagePeriodLength: Int,
    val recordedCycleCount: Int,
    val alerts: Set<CycleAlert>,
) {
    companion object {
        /** 시작일 13개면 주기 12번, 약 1년이다. 서버도 이보다 많으면 받지 않는다. */
        const val MAX_START_DATES = 13
    }
}
