package com.dwlee.dalfam.domain.cycle

import com.dwlee.dalfam.domain.cycle.model.CyclePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeCyclePreferencesRepository(initial: CyclePreferences = CyclePreferences()) : CyclePreferencesRepository {
    private val state = MutableStateFlow(initial)

    val preferences: CyclePreferences get() = state.value

    override fun observe(): Flow<CyclePreferences> = state

    override suspend fun update(preferences: CyclePreferences) {
        state.value = preferences
    }
}
