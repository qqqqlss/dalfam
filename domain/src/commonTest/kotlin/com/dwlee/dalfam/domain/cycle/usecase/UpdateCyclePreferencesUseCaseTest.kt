package com.dwlee.dalfam.domain.cycle.usecase

import com.dwlee.dalfam.domain.cycle.FakeCyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.model.CyclePreferences
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class UpdateCyclePreferencesUseCaseTest {
    private val repository = FakeCyclePreferencesRepository()
    private val update = UpdateCyclePreferencesUseCase(repository)

    @Test
    fun 범위_안의_값은_저장한다() = runTest {
        val preferences = CyclePreferences(typicalCycleLength = 32, typicalPeriodLength = 6)

        assertEquals(UpdateCyclePreferencesResult.Saved, update(preferences))
        assertEquals(preferences, repository.preferences)
    }

    @Test
    fun 모름으로_되돌리면_null로_저장한다() = runTest {
        repository.update(CyclePreferences(typicalCycleLength = 32))

        assertEquals(UpdateCyclePreferencesResult.Saved, update(CyclePreferences()))
        assertEquals(CyclePreferences(), repository.preferences)
    }

    @Test
    fun 범위_밖의_값은_저장하지_않는다() = runTest {
        assertEquals(UpdateCyclePreferencesResult.OutOfRange, update(CyclePreferences(typicalCycleLength = 90)))
        assertEquals(UpdateCyclePreferencesResult.OutOfRange, update(CyclePreferences(typicalPeriodLength = 0)))
        assertEquals(CyclePreferences(), repository.preferences)
    }
}
