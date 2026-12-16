package com.dwlee.dalfam.domain.aistatus.model

import kotlinx.datetime.LocalDate

/**
 * AI가 기록을 보고 설명한 지금 상태.
 *
 * @property possibilities 지금 상태를 설명하는 가능성. 그럴듯한 것부터.
 * @property consultReasons 진료 상담이 도움이 될 만한 이유. AI가 아니라 서버가 규칙으로 만든다. 대부분 비어 있다.
 */
data class AiStatusReport(
    val summary: String,
    val observations: List<String>,
    val possibilities: List<Possibility>,
    val consultReasons: List<String>,
)

data class Possibility(
    val title: String,
    val likelihood: Likelihood,
    val reason: String,
)

/** 얼마나 그럴듯한지. 날짜 기록만으로는 확률을 낼 수 없어서 퍼센트로 말하지 않는다(ADR 0013). */
enum class Likelihood { LIKELY, POSSIBLE, UNLIKELY }

/** 기기에 저장해 둔 답. [snapshot]은 그 답을 받을 때 보낸 값이다. */
data class SavedAiStatus(
    val snapshot: CycleSnapshot,
    val report: AiStatusReport,
)

/** AI를 부른 계기. 서버가 하루 횟수를 따로 센다(ADR 0010). */
enum class AiRequestKind {
    /** 화면에 들어왔을 때 앱이 스스로 하는 요청. 사용자에게 보이는 횟수를 쓰지 않는다. */
    AUTO,

    /** 사용자가 새로고침을 눌러 하는 요청. */
    MANUAL,
}

/**
 * 오늘 새로고침할 수 있는 횟수. 앱은 세지 않고 서버가 알려 준 값을 보여 주기만 한다.
 *
 * @property date 서버에서 이 값을 받은 날. 날이 바뀌면 횟수도 새로 채워지므로 지난 값은 쓰지 않는다.
 */
data class AiQuota(
    val date: LocalDate,
    val remaining: Int,
    val limit: Int,
)
