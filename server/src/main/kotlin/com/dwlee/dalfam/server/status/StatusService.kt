package com.dwlee.dalfam.server.status

import com.dwlee.dalfam.server.ai.AiClient
import com.dwlee.dalfam.server.ai.CycleSnapshot
import com.dwlee.dalfam.server.ai.StatusAnalysis
import org.springframework.stereotype.Service

/** 상태 요약의 업무 규칙. 하루 한도 판정이 여기에 들어온다(ADR 0010). */
@Service
class StatusService(
    private val aiClient: AiClient,
) {
    fun analyze(snapshot: CycleSnapshot): StatusAnalysis = aiClient.analyzeStatus(snapshot)
}
