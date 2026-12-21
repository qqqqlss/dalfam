package com.dwlee.dalfam.server.status

import com.dwlee.dalfam.server.ai.CycleSnapshot
import com.dwlee.dalfam.server.ai.Likelihood
import com.dwlee.dalfam.server.quota.QuotaKind
import com.dwlee.dalfam.server.quota.QuotaResponse
import com.dwlee.dalfam.server.quota.toResponse
import jakarta.validation.Valid
import java.util.UUID

/**
 * `POST /ai/status` 요청. 누가 보냈는지는 본문이 아니라 액세스 토큰으로 안다(ADR 0018).
 *
 * @property installId 더 쓰지 않는다. 예전 앱은 하루 횟수를 이 값으로 셌다(ADR 0010). 지금은 로그인한 사용자로 센다(ADR 0018).
 *   DTO 필드는 지우지 않는 규칙이라 받기만 하고 버린다.
 */
data class StatusRequest(
    val installId: UUID? = null,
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
