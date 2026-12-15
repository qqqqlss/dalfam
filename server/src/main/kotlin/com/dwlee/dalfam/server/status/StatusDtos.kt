package com.dwlee.dalfam.server.status

import com.dwlee.dalfam.server.ai.CycleSnapshot
import com.dwlee.dalfam.server.ai.Likelihood
import com.dwlee.dalfam.server.quota.QuotaKind
import com.dwlee.dalfam.server.quota.QuotaResponse
import com.dwlee.dalfam.server.quota.toResponse
import jakarta.validation.Valid
import java.util.UUID

/**
 * `POST /ai/status` 요청.
 *
 * @property installId 앱이 처음 실행될 때 만든 무작위 ID. 하루 횟수를 세는 데만 쓴다.
 */
data class StatusRequest(
    val installId: UUID,
    val kind: QuotaKind,
    // @Valid가 있어야 안쪽 객체의 @Min·@Max까지 검사한다.
    @field:Valid
    val snapshot: CycleSnapshot,
)

/** `POST /ai/status` 응답. */
data class StatusResponse(
    val summary: String,
    val observations: List<String>,
    val possibilities: List<PossibilityResponse>,
    val consultReasons: List<String>,
    val quota: QuotaResponse,
)

data class PossibilityResponse(
    val title: String,
    val likelihood: Likelihood,
    val reason: String,
)

fun StatusResult.toResponse() = StatusResponse(
    summary = analysis.summary,
    observations = analysis.observations,
    possibilities = analysis.possibilities.map { PossibilityResponse(it.title, it.likelihood, it.reason) },
    consultReasons = analysis.consultReasons,
    quota = quota.toResponse(),
)
