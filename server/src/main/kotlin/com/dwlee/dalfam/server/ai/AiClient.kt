package com.dwlee.dalfam.server.ai

/** AI 호출을 감춘다. 나머지 코드는 어떤 AI를 어떻게 부르는지 모른다(ADR 0011). */
interface AiClient {

    /**
     * 주기 기록을 보고 지금 상태를 설명한다. 답이 다 만들어질 때까지 기다린다.
     *
     * 걱정을 덜어 주는 것이 목적이지만 근거 없이 안심시키지 않는다(말하는 방식은 ADR 0013).
     */
    fun analyzeStatus(snapshot: CycleSnapshot): StatusAnalysis
}

/**
 * AI가 만든 상태 설명.
 *
 * @property consultReasons 진료를 권하는 이유. 없으면 빈 목록.
 */
data class StatusAnalysis(
    val summary: String,
    val observations: List<String>,
    val consultReasons: List<String>,
)
