package com.dwlee.dalfam.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwlee.dalfam.domain.auth.usecase.SignOutUseCase
import com.dwlee.dalfam.domain.theme.usecase.ObserveThemeColorUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

/** "설정" 화면. 지금 고른 테마 색을 보여 주고, 로그아웃을 한다. 화면 이동은 화면이 맡는다. */
@KoinViewModel
class SettingsViewModel(
    observeThemeColor: ObserveThemeColorUseCase,
    private val signOut: SignOutUseCase,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> =
        observeThemeColor()
            .map { SettingsUiState(themeColor = it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = SettingsUiState(),
            )

    fun onAction(action: SettingsAction) {
        when (action) {
            SettingsAction.SignOut -> viewModelScope.launch { signOut() }
            // 화면 이동은 SettingsScreen이 가로챈다.
            SettingsAction.Back,
            SettingsAction.OpenCycleSettings,
            SettingsAction.OpenReminderSettings,
            SettingsAction.OpenThemeSettings,
            -> Unit
        }
    }
}
