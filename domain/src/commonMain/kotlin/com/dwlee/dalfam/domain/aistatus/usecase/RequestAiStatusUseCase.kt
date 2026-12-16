package com.dwlee.dalfam.domain.aistatus.usecase

import com.dwlee.dalfam.domain.aistatus.AiConsentRepository
import com.dwlee.dalfam.domain.aistatus.AiStatusRepository
import com.dwlee.dalfam.domain.aistatus.AiStatusResponse
import com.dwlee.dalfam.domain.aistatus.model.AiRequestKind
import com.dwlee.dalfam.domain.aistatus.model.SavedAiStatus
import com.dwlee.dalfam.domain.common.time.DateProvider
import com.dwlee.dalfam.domain.cycle.CyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.PeriodRepository
import kotlinx.coroutines.flow.first

sealed interface RequestAiStatusResult {
    /** 답을 받아 저장했다. 화면은 [ObserveAiStatusUseCase]로 새 답을 받는다. */
    data object Success : RequestAiStatusResult

    /** 동의하지 않아 아무것도 보내지 않았다. */
    data object ConsentRequired : RequestAiStatusResult

    /** 기록이 없어 아무것도 보내지 않았다. */
    data object NoRecords : RequestAiStatusResult

    data object LimitReached : RequestAiStatusResult

    data object NoConnection : RequestAiStatusResult

    data object Unavailable : RequestAiStatusResult
}

/**
 * 지금 기록을 AI에 보내고 답을 저장한다.
 *
 * 동의를 화면이 아니라 여기서 확인한다. 화면이 늘거나 바뀌어도 동의 없이 나가는 길이 생기지 않는다.
 */
class RequestAiStatusUseCase(
    private val consentRepository: AiConsentRepository,
    private val statusRepository: AiStatusRepository,
    private val periodRepository: PeriodRepository,
    private val preferencesRepository: CyclePreferencesRepository,
    private val dateProvider: DateProvider,
    private val getCycleSnapshot: GetCycleSnapshotUseCase = GetCycleSnapshotUseCase(),
) {
    suspend operator fun invoke(kind: AiRequestKind): RequestAiStatusResult {
        if (!isAgreed()) return RequestAiStatusResult.ConsentRequired

        val snapshot = getCycleSnapshot(
            periods = periodRepository.getPeriods(),
            today = dateProvider.today(),
            preferences = preferencesRepository.observe().first(),
        ) ?: return RequestAiStatusResult.NoRecords

        val response = statusRepository.request(kind, snapshot)

        // 답을 기다리는 동안 동의를 철회했으면 받은 답도 남기지 않는다.
        if (!isAgreed()) return RequestAiStatusResult.ConsentRequired

        return when (response) {
            is AiStatusResponse.Success -> {
                statusRepository.save(SavedAiStatus(snapshot, response.report))
                statusRepository.saveQuota(response.quota)
                RequestAiStatusResult.Success
            }
            is AiStatusResponse.LimitReached -> {
                statusRepository.saveQuota(response.quota)
                RequestAiStatusResult.LimitReached
            }
            AiStatusResponse.NoConnection -> RequestAiStatusResult.NoConnection
            AiStatusResponse.Unavailable -> RequestAiStatusResult.Unavailable
        }
    }

    private suspend fun isAgreed(): Boolean = consentRepository.observe().first()
}
