package com.dwlee.dalfam.domain.aistatus.usecase

import com.dwlee.dalfam.domain.aistatus.AiConsentRepository
import com.dwlee.dalfam.domain.aistatus.AiStatusRepository

/** AI에 기록을 보내는 데 동의하거나 철회한다. 철회하면 받아 둔 답도 지운다. */
class UpdateAiConsentUseCase(
    private val consentRepository: AiConsentRepository,
    private val statusRepository: AiStatusRepository,
) {
    suspend operator fun invoke(agreed: Boolean) {
        consentRepository.update(agreed)
        if (!agreed) statusRepository.clear()
    }
}
