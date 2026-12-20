package com.dwlee.dalfam.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwlee.dalfam.domain.theme.usecase.ObserveThemeColorUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.core.annotation.KoinViewModel

/** "설정" 화면. 항목은 화면 이동뿐이라 `onAction`이 없다. 지금 고른 테마 색만 보여 준다. */
@KoinViewModel
class SettingsViewModel(
    observeThemeColor: ObserveThemeColorUseCase,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> =
        observeThemeColor()
            .map { SettingsUiState(themeColor = it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = SettingsUiState(),
            )
}
