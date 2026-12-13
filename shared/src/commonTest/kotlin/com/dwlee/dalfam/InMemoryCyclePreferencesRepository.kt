package com.dwlee.dalfam

import com.dwlee.dalfam.domain.cycle.CyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.model.CyclePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** 테스트용 메모리 설정 저장소. DataStore처럼 바뀌면 observe가 새 값을 흘린다. */
class InMemoryCyclePreferencesRepository(initial: CyclePreferences = CyclePreferences()) : CyclePreferencesRepository {
    private val state = MutableStateFlow(initial)

    val preferences: CyclePreferences get() = state.value

    override fun observe(): Flow<CyclePreferences> = state

    override suspend fun update(preferences: CyclePreferences) {
        state.value = preferences
    }
}
