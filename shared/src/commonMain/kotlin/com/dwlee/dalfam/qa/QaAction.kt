package com.dwlee.dalfam.qa

/** 여성 건강 상식 Q&A 화면에서 사용자가 할 수 있는 행동 전부(ADR 0007). */
sealed interface QaAction {
    /** 질문을 눌렀다. 접혀 있으면 펼치고, 펼쳐져 있으면 접는다. */
    data class ToggleTopic(val topic: QaTopic) : QaAction

    /** 상단 뒤로가기 버튼. 화면 이동이라 [QaScreen]이 가로채서 백스택을 가진 App으로 넘긴다. */
    data object Back : QaAction
}
