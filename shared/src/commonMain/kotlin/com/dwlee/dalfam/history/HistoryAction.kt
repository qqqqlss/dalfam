package com.dwlee.dalfam.history

/**
 * 기록 목록 화면에서 사용자가 할 수 있는 행동 전부(ADR 0007).
 *
 * 지금은 화면 이동 하나뿐이라 ViewModel이 받을 행동은 없다. 이동은 백스택을 가진
 * [com.dwlee.dalfam.App]의 몫이라 [HistoryScreen]이 가로채서 위로 넘긴다.
 * 기록 삭제처럼 데이터를 바꾸는 행동이 생기면 여기에 추가하고 ViewModel의 `onAction`에서 받는다.
 */
sealed interface HistoryAction {
    /** 상단 뒤로가기 버튼. */
    data object Back : HistoryAction
}
