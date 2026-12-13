package com.dwlee.dalfam.remindersettings

import app.cash.turbine.test
import com.dwlee.dalfam.InMemoryReminderSettingsRepository
import com.dwlee.dalfam.domain.notification.model.ReminderSettings
import com.dwlee.dalfam.domain.notification.usecase.ObserveReminderSettingsUseCase
import com.dwlee.dalfam.domain.notification.usecase.UpdateReminderSettingsUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * `stateIn(WhileSubscribed)`라서 구독해야 값이 흐른다. 그래서 Turbine으로 구독하면서 확인한다.
 * 첫 값은 초기값(로딩 중)이라 `skipItems(1)`로 건너뛴다.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ReminderSettingsViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val repository = InMemoryReminderSettingsRepository()
    // viewModelScope는 만들 때의 Main을 잡는다. 그래서 setMain(@BeforeTest) 뒤에 만들어지도록 lazy로 둔다.
    private val viewModel by lazy {
        ReminderSettingsViewModel(
            observeReminderSettings = ObserveReminderSettingsUseCase(repository),
            updateReminderSettings = UpdateReminderSettingsUseCase(repository),
        )
    }

    @Test
    fun 처음에는_꺼져_있고_2일_전이다() = runTest {
        viewModel.uiState.test {
            val state = expectMostRecentItem()

            assertFalse(state.isLoading)
            assertFalse(state.isEnabled)
            assertEquals(2, state.daysBefore)
            assertEquals(listOf(1, 2, 3), state.daysBeforeOptions)
        }
    }

    @Test
    fun 켜고_날짜를_고르면_바로_저장된다() = runTest {
        viewModel.uiState.test {
            skipItems(1)

            viewModel.onAction(ReminderSettingsAction.SetEnabled(true))
            viewModel.onAction(ReminderSettingsAction.SelectDaysBefore(3))

            val state = expectMostRecentItem()
            assertTrue(state.isEnabled)
            assertEquals(3, state.daysBefore)
            assertEquals(ReminderSettings(isEnabled = true, daysBefore = 3), repository.settings)
        }
    }

    @Test
    fun 권한이_거부되면_꺼진_채로_안내하고_다시_켜면_안내를_지운다() = runTest {
        viewModel.uiState.test {
            skipItems(1)

            viewModel.onAction(ReminderSettingsAction.PermissionDenied)
            expectMostRecentItem().let {
                assertTrue(it.permissionDenied)
                assertFalse(it.isEnabled)
            }

            viewModel.onAction(ReminderSettingsAction.SetEnabled(true))
            expectMostRecentItem().let {
                assertFalse(it.permissionDenied)
                assertTrue(it.isEnabled)
            }
        }
    }
}
