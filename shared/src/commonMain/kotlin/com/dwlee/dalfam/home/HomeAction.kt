package com.dwlee.dalfam.home

/**
 * 홈 화면에서 사용자가 할 수 있는 행동 전부. ViewModel은 [HomeViewModel.onAction] 하나로 받는다(ADR 0007).
 *
 * 행동이 한 타입에 모여 있어서 "이 화면에서 무슨 일이 일어날 수 있나"를 여기서 한눈에 본다.
 * `sealed`라서 `when`에 새 행동을 빠뜨리면 컴파일 에러가 난다.
 *
 * 기록하는 것은 생리 시작일뿐이다. 종료일은 평균 기간으로 추정한다(예측에는 시작일 간격만 쓴다).
 */
sealed interface HomeAction {
    /** "오늘 기록" 버튼. 오늘을 생리 시작일로 기록한다. */
    data object RecordToday : HomeAction

    /** 스낵바를 보여 준 뒤. 지우지 않으면 화면 회전 때 같은 안내가 또 뜬다. */
    data object MessageShown : HomeAction

    /**
     * "다른 날 기록" 버튼. 달력 화면으로 간다.
     * 화면 이동이라 ViewModel이 아니라 [HomeScreen]이 가로채서 백스택을 가진 App으로 넘긴다.
     */
    data object OpenCalendar : HomeAction

    /** "지난 기록 보기" 버튼. [OpenCalendar]처럼 [HomeScreen]이 가로챈다. ViewModel은 백스택을 모른다. */
    data object OpenHistory : HomeAction

    /** "궁금한 것" 버튼. 여성 건강 상식 Q&A로 간다. [OpenCalendar]처럼 [HomeScreen]이 가로챈다. */
    data object OpenQa : HomeAction

    /** 상단 설정 아이콘. "내 주기 설정"으로 간다. [HomeScreen]이 가로챈다. */
    data object OpenCycleSettings : HomeAction

    /** 상단 종 아이콘. "예정일 알림"으로 간다. [HomeScreen]이 가로챈다. */
    data object OpenReminderSettings : HomeAction

    /** 상태 카드의 "AI 상태 요약 보기". [HomeScreen]이 가로챈다. */
    data object OpenAiStatus : HomeAction
}
