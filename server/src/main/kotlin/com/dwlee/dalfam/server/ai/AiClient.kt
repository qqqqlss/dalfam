package com.dwlee.dalfam.server.ai

/** AI 호출을 감춘다. 나머지 코드는 어떤 AI를 어떻게 부르는지 모른다(ADR 0011). */
interface AiClient {

    /**
     * 주기 기록을 보고 지금 상태를 설명한다. 답이 다 만들어질 때까지 기다린다.
     *
     * 기록을 근거로 가능성을 따져 걱정을 덜어 준다. 근거 없이 안심시키거나 진료만 권하지 않는다(ADR 0013).
     *
     * @throws AiUnavailableException 답을 받지 못했거나 쓸 수 없는 답일 때.
     */
    fun analyzeStatus(snapshot: CycleSnapshot): StatusAnalysis
}

/**
 * AI가 만든 상태 설명.
 *
 * @property possibilities 지금 상태를 설명하는 가능성. 그럴듯한 것부터.
 * @property consultReasons 상담이 도움이 될 만한 이유. 대부분 빈 목록이다.
 */
data class StatusAnalysis(
    val summary: String,
    val observations: List<String>,
    val possibilities: List<Possibility>,
    val consultReasons: List<String>,
)

/**
 * 지금 상태를 설명하는 가능성 하나.
 *
 * @property reason 그렇게 본 근거. 이 사람의 기록에서 나온 것이어야 한다.
 */
data class Possibility(
    val title: String,
    val likelihood: Likelihood,
    val reason: String,
)

/** 얼마나 그럴듯한지. 날짜만으로는 확률을 낼 수 없으므로 퍼센트로 말하지 않는다. */
enum class Likelihood { LIKELY, POSSIBLE, UNLIKELY }

/**
 * AI의 답을 쓸 수 없다. 사용자가 잠시 뒤 다시 해 볼 수 있다.
 *
 * @property result 로그에 남길 결과 코드. 주고받은 내용은 넣지 않는다.
 */
class AiUnavailableException(val result: String) : RuntimeException("AI 답을 받지 못했다: $result")
