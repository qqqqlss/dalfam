package com.dwlee.dalfam.server.status

import com.dwlee.dalfam.server.ai.AiClient
import com.dwlee.dalfam.server.ai.CycleSnapshot
import com.dwlee.dalfam.server.ai.StatusAnalysis
import com.dwlee.dalfam.server.quota.QuotaKind
import com.dwlee.dalfam.server.quota.QuotaService
import com.dwlee.dalfam.server.quota.QuotaStatus
import org.springframework.stereotype.Service
import java.util.UUID

/** 상태 요약의 업무 규칙. 하루 한도 안에서만 AI를 부른다(ADR 0010). */
@Service
class StatusService(
    private val aiClient: AiClient,
    private val quotaService: QuotaService,
) {
    fun analyze(installId: UUID, kind: QuotaKind, snapshot: CycleSnapshot): StatusResult {
        val analysis = quotaService.withQuota(installId, kind) { aiClient.analyzeStatus(snapshot) }
        return StatusResult(analysis = analysis, quota = quotaService.status(installId))
    }
}

data class StatusResult(val analysis: StatusAnalysis, val quota: QuotaStatus)
