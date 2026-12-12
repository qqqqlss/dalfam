package com.dwlee.dalfam.calendar

import kotlinx.datetime.LocalDate

/** 달력 화면에서 사용자가 할 수 있는 행동 전부(ADR 0007). */
sealed interface CalendarAction {
    /** 날짜 칸. 시작일이면 지우고, 아니면 시작일로 기록한다. */
    data class DayClicked(val date: LocalDate) : CalendarAction

    data object PreviousMonth : CalendarAction

    data object NextMonth : CalendarAction

    /** 스낵바를 보여 준 뒤. */
    data object MessageShown : CalendarAction

    /** 상단 뒤로가기 버튼. 화면 이동이라 [CalendarScreen]이 가로챈다. */
    data object Back : CalendarAction
}
