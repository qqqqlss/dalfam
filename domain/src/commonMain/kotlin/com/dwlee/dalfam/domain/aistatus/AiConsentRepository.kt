package com.dwlee.dalfam.domain.aistatus

import kotlinx.coroutines.flow.Flow

/** 기록을 AI에 보내도 된다는 동의. 구현은 data 모듈(DataStore)에 있다. */
interface AiConsentRepository {
    /** 동의한 적이 없거나 철회했으면 false. */
    fun observe(): Flow<Boolean>

    suspend fun update(agreed: Boolean)
}
