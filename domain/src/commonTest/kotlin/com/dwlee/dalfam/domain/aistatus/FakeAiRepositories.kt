package com.dwlee.dalfam.domain.aistatus

import com.dwlee.dalfam.domain.aistatus.model.AiQuota
import com.dwlee.dalfam.domain.aistatus.model.AiRequestKind
import com.dwlee.dalfam.domain.aistatus.model.CycleSnapshot
import com.dwlee.dalfam.domain.aistatus.model.SavedAiStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeAiConsentRepository(agreed: Boolean = false) : AiConsentRepository {
    private val state = MutableStateFlow(agreed)

    val agreed: Boolean get() = state.value

    override fun observe(): Flow<Boolean> = state

    override suspend fun update(agreed: Boolean) {
        state.value = agreed
    }
}

/** 서버 대신 [onRequest]가 답한다. 보낸 값은 [requests]에 남는다. */
class FakeAiStatusRepository(
    saved: SavedAiStatus? = null,
    quota: AiQuota? = null,
    var onRequest: suspend (AiRequestKind, CycleSnapshot) -> AiStatusResponse = { _, _ -> AiStatusResponse.Unavailable },
) : AiStatusRepository {
    private val savedState = MutableStateFlow(saved)
    private val quotaState = MutableStateFlow(quota)

    val requests = mutableListOf<Pair<AiRequestKind, CycleSnapshot>>()
    val saved: SavedAiStatus? get() = savedState.value
    val quota: AiQuota? get() = quotaState.value

    override suspend fun request(kind: AiRequestKind, snapshot: CycleSnapshot): AiStatusResponse {
        requests += kind to snapshot
        return onRequest(kind, snapshot)
    }

    override fun observeSaved(): Flow<SavedAiStatus?> = savedState

    override suspend fun save(status: SavedAiStatus) {
        savedState.value = status
    }

    override fun observeQuota(): Flow<AiQuota?> = quotaState

    override suspend fun saveQuota(quota: AiQuota) {
        quotaState.value = quota
    }

    override suspend fun clear() {
        savedState.value = null
        quotaState.value = null
    }
}
