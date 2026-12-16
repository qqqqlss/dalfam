package com.dwlee.dalfam

import com.dwlee.dalfam.domain.aistatus.AiConsentRepository
import com.dwlee.dalfam.domain.aistatus.AiStatusRepository
import com.dwlee.dalfam.domain.aistatus.AiStatusResponse
import com.dwlee.dalfam.domain.aistatus.model.AiQuota
import com.dwlee.dalfam.domain.aistatus.model.AiRequestKind
import com.dwlee.dalfam.domain.aistatus.model.CycleSnapshot
import com.dwlee.dalfam.domain.aistatus.model.SavedAiStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** 테스트용 메모리 동의 저장소. */
class InMemoryAiConsentRepository(agreed: Boolean = false) : AiConsentRepository {
    private val state = MutableStateFlow(agreed)

    override fun observe(): Flow<Boolean> = state

    override suspend fun update(agreed: Boolean) {
        state.value = agreed
    }
}

/** 테스트용 AI 상태 저장소. 서버 대신 [onRequest]가 답하고, 부른 계기는 [requests]에 남는다. */
class InMemoryAiStatusRepository(
    var onRequest: suspend () -> AiStatusResponse = { AiStatusResponse.Unavailable },
) : AiStatusRepository {
    private val saved = MutableStateFlow<SavedAiStatus?>(null)
    private val quota = MutableStateFlow<AiQuota?>(null)

    val requests = mutableListOf<AiRequestKind>()

    override suspend fun request(kind: AiRequestKind, snapshot: CycleSnapshot): AiStatusResponse {
        requests += kind
        return onRequest()
    }

    override fun observeSaved(): Flow<SavedAiStatus?> = saved

    override suspend fun save(status: SavedAiStatus) {
        saved.value = status
    }

    override fun observeQuota(): Flow<AiQuota?> = quota

    override suspend fun saveQuota(quota: AiQuota) {
        this.quota.value = quota
    }

    override suspend fun clear() {
        saved.value = null
        quota.value = null
    }
}
