package com.dwlee.dalfam.history

import com.dwlee.dalfam.domain.cycle.model.Period

/**
 * 지난 기록 화면에서 사용자가 할 수 있는 행동 전부(ADR 0007).
 *
 * 이 화면은 조회만 한다. 기록을 바꾸는 행동은 일부러 두지 않았다. 바꾸려면 [OpenCalendar]로
 * "다른 날 기록" 화면에 간다. 보다가 실수로 날짜를 눌러 기록이 바뀌는 일을 막기 위해서다.
 */
sealed interface HistoryAction {
    /** 상단 뒤로가기 버튼. 화면 이동이라 [HistoryScreen]이 가로챈다. */
    data object Back : HistoryAction

    /** "다른 날 기록하기" 버튼. 기록을 바꾸는 달력으로 간다. [HistoryScreen]이 가로챈다. */
    data object OpenCalendar : HistoryAction

    data object PreviousMonth : HistoryAction

    data object NextMonth : HistoryAction

    /** 목록의 기록. 달력을 그 기록이 시작된 달로 넘긴다. */
    data class PeriodClicked(val period: Period) : HistoryAction
}
