package com.dwlee.dalfam.themesettings

import app.cash.turbine.test
import app.cash.turbine.turbineScope
import com.dwlee.dalfam.InMemoryAuthRepository
import com.dwlee.dalfam.InMemoryThemeColorRepository
import com.dwlee.dalfam.domain.auth.usecase.SignOutUseCase
import com.dwlee.dalfam.domain.theme.model.ThemeColor
import com.dwlee.dalfam.domain.theme.usecase.ObserveThemeColorUseCase
import com.dwlee.dalfam.domain.theme.usecase.UpdateThemeColorUseCase
import com.dwlee.dalfam.settings.SettingsUiState
import com.dwlee.dalfam.settings.SettingsViewModel
import com.dwlee.dalfam.theme.AppThemeUiState
import com.dwlee.dalfam.theme.AppThemeViewModel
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
import kotlin.test.assertNull

/** `stateIn(WhileSubscribed)`라서 구독해야 값이 흐른다(ReminderSettingsViewModelTest 참고). */
@OptIn(ExperimentalCoroutinesApi::class)
class ThemeSettingsViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val repository = InMemoryThemeColorRepository()
    private val observe = ObserveThemeColorUseCase(repository)

    // viewModelScope는 만들 때의 Main을 잡는다. 그래서 setMain(@BeforeTest) 뒤에 만들어지도록 lazy로 둔다.
    private val viewModel by lazy { ThemeSettingsViewModel(observe, UpdateThemeColorUseCase(repository)) }
    private val appThemeViewModel by lazy { AppThemeViewModel(observe) }
    private val settingsViewModel by lazy { SettingsViewModel(observe, SignOutUseCase(InMemoryAuthRepository())) }

    @Test
    fun 처음에는_분홍이_골라져_있고_선택지는_모든_색이다() = runTest {
        viewModel.uiState.test {
            val state = expectMostRecentItem()

            assertEquals(ThemeColor.PINK, state.selected)
            assertEquals(ThemeColor.entries.toList(), state.options)
        }
    }

    @Test
    fun 고르면_바로_저장되고_선택이_옮겨간다() = runTest {
        viewModel.uiState.test {
            viewModel.onAction(ThemeSettingsAction.SelectColor(ThemeColor.MINT))

            assertEquals(ThemeColor.MINT, expectMostRecentItem().selected)
            assertEquals(ThemeColor.MINT, repository.color)
        }
    }

    @Test
    fun 고르면_앱_전체_테마와_설정_목록도_바로_바뀐다() = runTest {
        turbineScope {
            val appTheme = appThemeViewModel.uiState.testIn(backgroundScope)
            val settings = settingsViewModel.uiState.testIn(backgroundScope)

            viewModel.onAction(ThemeSettingsAction.SelectColor(ThemeColor.SKY))

            assertEquals(AppThemeUiState(ThemeColor.SKY), appTheme.expectMostRecentItem())
            assertEquals(SettingsUiState(ThemeColor.SKY), settings.expectMostRecentItem())
        }
    }

    @Test
    fun 저장된_색을_읽기_전에는_앱_테마_색을_모른다() {
        // 구독 전의 초기값. 기본 분홍이 아니라 null이어야 앱을 켤 때 분홍이 번쩍이지 않는다.
        assertNull(appThemeViewModel.uiState.value.themeColor)
    }
}
