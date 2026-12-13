package com.dwlee.dalfam.qa

/**
 * 여성 건강 상식 Q&A 화면이 그리는 데 필요한 모든 것.
 *
 * @property topics 보여 줄 질문, 위에서부터 차례대로.
 * @property expanded 답이 펼쳐진 질문. 여러 개를 함께 펼칠 수 있다.
 */
data class QaUiState(
    val topics: List<QaTopic> = QaTopic.entries,
    val expanded: Set<QaTopic> = emptySet(),
)

/**
 * 질문 하나. 질문·답 문구는 화면이 문자열 리소스에서 고른다(ViewModel은 문자열을 모른다).
 * [com.dwlee.dalfam.home.HomeMessage]와 같은 방식이다.
 *
 * 선언 순서가 화면에 보이는 순서다. 질문을 추가하면 [QaScreen]의 `questionRes()`·`answerRes()`에서
 * `when`이 빠진 곳을 컴파일러가 알려 준다.
 */
enum class QaTopic {
    /** 가임기는 어떻게 계산하나요? */
    FERTILE_WINDOW_CALCULATION,

    /** 배란일을 정확히 알 수 있나요? */
    OVULATION_SIGNS,

    /** 가임기에는 왜 임신 가능성이 높나요? */
    WHY_FERTILE_WINDOW,

    /** 가임기가 아닌 날엔 임신이 안 되나요? */
    OUTSIDE_FERTILE_WINDOW,

    /** 주기가 불규칙하면 어떻게 하나요? */
    IRREGULAR_CYCLE,
}
