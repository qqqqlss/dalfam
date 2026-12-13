package com.dwlee.dalfam.cyclesettings

import com.dwlee.dalfam.InMemoryCyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.model.CyclePreferences
import com.dwlee.dalfam.domain.cycle.usecase.ObserveCyclePreferencesUseCase
import com.dwlee.dalfam.domain.cycle.usecase.UpdateCyclePreferencesUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 메모리 저장소는 바로 값을 돌려주고 Main은 Unconfined라서, `init`의 읽기와 `Save`의 쓰기가
 * 호출 즉시 끝난다. 그래서 Turbine 없이 `uiState.value`를 바로 확인한다.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CycleSettingsViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(repository: InMemoryCyclePreferencesRepository) = CycleSettingsViewModel(
        observeCyclePreferences = ObserveCyclePreferencesUseCase(repository),
        updateCyclePreferences = UpdateCyclePreferencesUseCase(repository),
    )

    @Test
    fun 저장된_값이_없으면_모름에_기본값이_보인다() {
        val state = createViewModel(InMemoryCyclePreferencesRepository()).uiState.value

        assertFalse(state.isLoading)
        assertTrue(state.cycleLength.isUnknown)
        assertEquals(28, state.cycleLength.value)
        assertTrue(state.periodLength.isUnknown)
        assertEquals(5, state.periodLength.value)
    }

    @Test
    fun 저장된_값을_불러온다() {
        val repository = InMemoryCyclePreferencesRepository(CyclePreferences(typicalCycleLength = 33))

        val state = createViewModel(repository).uiState.value

        assertFalse(state.cycleLength.isUnknown)
        assertEquals(33, state.cycleLength.value)
        assertTrue(state.periodLength.isUnknown)
    }

    @Test
    fun 모름을_풀고_고친_뒤_저장하면_저장소에_들어가고_저장됨이_된다() {
        val repository = InMemoryCyclePreferencesRepository()
        val viewModel = createViewModel(repository)

        viewModel.onAction(CycleSettingsAction.SetCycleUnknown(false))
        viewModel.onAction(CycleSettingsAction.ChangeCycleLength(+1))
        viewModel.onAction(CycleSettingsAction.ChangeCycleLength(+1))
        // 저장 전에는 저장소가 그대로다(초안).
        assertEquals(CyclePreferences(), repository.preferences)

        viewModel.onAction(CycleSettingsAction.Save)

        assertEquals(CyclePreferences(typicalCycleLength = 30), repository.preferences)
        assertTrue(viewModel.uiState.value.isSaved)
    }

    @Test
    fun 모름으로_되돌려_저장하면_값이_지워진다() {
        val repository = InMemoryCyclePreferencesRepository(CyclePreferences(typicalCycleLength = 33, typicalPeriodLength = 6))
        val viewModel = createViewModel(repository)

        viewModel.onAction(CycleSettingsAction.SetCycleUnknown(true))
        viewModel.onAction(CycleSettingsAction.Save)

        assertEquals(CyclePreferences(typicalPeriodLength = 6), repository.preferences)
    }

    @Test
    fun 범위_끝에서는_더_움직이지_않는다() {
        val repository = InMemoryCyclePreferencesRepository(CyclePreferences(typicalPeriodLength = 14))
        val viewModel = createViewModel(repository)

        viewModel.onAction(CycleSettingsAction.ChangePeriodLength(+1))

        val period = viewModel.uiState.value.periodLength
        assertEquals(14, period.value)
        assertFalse(period.canIncrease)
        assertTrue(period.canDecrease)
    }

    @Test
    fun 모름일_때는_더하기_빼기가_꺼진다() {
        val period = createViewModel(InMemoryCyclePreferencesRepository()).uiState.value.periodLength

        assertFalse(period.canIncrease)
        assertFalse(period.canDecrease)
    }
}
