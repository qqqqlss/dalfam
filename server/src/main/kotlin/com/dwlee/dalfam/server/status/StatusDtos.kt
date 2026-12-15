package com.dwlee.dalfam.server.status

import com.dwlee.dalfam.server.ai.CycleSnapshot
import com.dwlee.dalfam.server.ai.Likelihood
import com.dwlee.dalfam.server.ai.StatusAnalysis
import jakarta.validation.Valid

/** `POST /ai/status` 요청. 스냅샷을 한 겹 감싸 두어, 나중에 다른 항목을 옆에 더할 수 있다. */
data class StatusRequest(
    // @Valid가 있어야 안쪽 객체의 @Min·@Max까지 검사한다.
    @field:Valid
    val snapshot: CycleSnapshot,
)

/** `POST /ai/status` 응답. 남은 횟수는 하루 한도를 만들 때 더한다. */
data class StatusResponse(
    val summary: String,
    val observations: List<String>,
    val possibilities: List<PossibilityResponse>,
    val consultReasons: List<String>,
)

data class PossibilityResponse(
    val title: String,
    val likelihood: Likelihood,
    val reason: String,
)

fun StatusAnalysis.toResponse() = StatusResponse(
    summary = summary,
    observations = observations,
    possibilities = possibilities.map { PossibilityResponse(it.title, it.likelihood, it.reason) },
    consultReasons = consultReasons,
)
