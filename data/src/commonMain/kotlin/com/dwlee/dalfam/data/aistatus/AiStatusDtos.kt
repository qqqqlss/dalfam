package com.dwlee.dalfam.data.aistatus

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

/*
 * `POST /ai/status`에서 주고받는 모양. 서버는 자기 DTO를 따로 갖는다(ADR 0011).
 * 둘이 어긋나지 않았는지는 서버의 JSON 예시(`server/src/test/resources/contract/`)로 검사한다(AiStatusContractTest).
 * enum도 도메인과 따로 둔다. 도메인 enum의 이름을 바꿔도 서버와의 약속은 그대로여야 한다.
 */

/** 누가 보냈는지는 본문이 아니라 액세스 토큰으로 서버가 안다(ADR 0018). 예전에 보내던 설치 ID는 더 보내지 않는다. */
@Serializable
internal data class StatusRequestDto(
    val kind: RequestKindDto,
    val snapshot: SnapshotDto,
)

@Serializable
internal enum class RequestKindDto { AUTO, MANUAL }

@Serializable
internal data class SnapshotDto(
    val today: LocalDate,
    val recentStartDates: List<LocalDate>,
    val cycleDay: Int,
    val phase: PhaseDto,
    val fertility: FertilityDto,
    val fertileWindowStart: LocalDate,
    val fertileWindowEnd: LocalDate,
    val daysUntilNextPeriod: Int,
    val daysLate: Int,
    val averageCycleLength: Int,
    val averagePeriodLength: Int,
    val recordedCycleCount: Int,
    val alerts: List<AlertDto>,
)

@Serializable
internal enum class PhaseDto { MENSTRUAL, FOLLICULAR, OVULATION, LUTEAL }

@Serializable
internal enum class FertilityDto { LOW, HIGH, PEAK }

@Serializable
internal enum class AlertDto { SHORT_CYCLE, LONG_CYCLE, IRREGULAR }

@Serializable
internal data class StatusResponseDto(
    val summary: String,
    val observations: List<String>,
    val possibilities: List<PossibilityDto>,
    val consultReasons: List<String>,
    val quota: QuotaDto,
)

@Serializable
internal data class PossibilityDto(
    val title: String,
    val likelihood: LikelihoodDto,
    val reason: String,
)

@Serializable
internal enum class LikelihoodDto { LIKELY, POSSIBLE, UNLIKELY }

/** 하루 한도를 넘었을 때(429)의 응답. */
@Serializable
internal data class LimitReachedDto(val quota: QuotaDto)

@Serializable
internal data class QuotaDto(val auto: QuotaBalanceDto, val manual: QuotaBalanceDto)

@Serializable
internal data class QuotaBalanceDto(val remaining: Int, val limit: Int)
