package com.dwlee.dalfam.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwlee.dalfam.domain.theme.usecase.ObserveThemeColorUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.core.annotation.KoinViewModel

/** 앱 최상위([com.dwlee.dalfam.App])에서 고른 색을 지켜본다. 색을 바꾸는 일은 테마 색 화면이 한다. */
@KoinViewModel
class AppThemeViewModel(
    observeThemeColor: ObserveThemeColorUseCase,
) : ViewModel() {

    val uiState: StateFlow<AppThemeUiState> =
        observeThemeColor()
            .map { AppThemeUiState(themeColor = it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = AppThemeUiState(),
            )
}
