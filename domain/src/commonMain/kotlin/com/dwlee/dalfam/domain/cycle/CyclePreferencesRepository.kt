package com.dwlee.dalfam.domain.cycle

import com.dwlee.dalfam.domain.cycle.model.CyclePreferences
import kotlinx.coroutines.flow.Flow

/**
 * 평소 주기 설정 저장소. 구현은 data 모듈(DataStore)에 있다.
 *
 * 설정이 바뀌면 [observe]가 새 값을 흘려보내므로, 예측 화면은 다시 계산된다.
 */
interface CyclePreferencesRepository {
    /** 저장된 값이 없으면 빈 [CyclePreferences](모두 null)를 흘려보낸다. */
    fun observe(): Flow<CyclePreferences>

    suspend fun update(preferences: CyclePreferences)
}
