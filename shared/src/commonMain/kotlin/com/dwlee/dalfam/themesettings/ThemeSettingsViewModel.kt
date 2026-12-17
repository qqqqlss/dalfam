package com.dwlee.dalfam.themesettings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwlee.dalfam.domain.theme.usecase.ObserveThemeColorUseCase
import com.dwlee.dalfam.domain.theme.usecase.UpdateThemeColorUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

/**
 * "테마 색" 화면.
 *
 * 고른 색을 저장하기만 한다. 저장하면 같은 Flow를 지켜보는 `AppThemeViewModel`이 앱 전체 색을 바꾼다.
 * 두 ViewModel은 서로를 모른다. 저장소 하나가 "지금 색"의 유일한 기준이다.
 */
@KoinViewModel
class ThemeSettingsViewModel(
    observeThemeColor: ObserveThemeColorUseCase,
    private val updateThemeColor: UpdateThemeColorUseCase,
) : ViewModel() {

    val uiState: StateFlow<ThemeSettingsUiState> =
        observeThemeColor()
            .map { ThemeSettingsUiState(selected = it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = ThemeSettingsUiState(),
            )

    fun onAction(action: ThemeSettingsAction) {
        when (action) {
            is ThemeSettingsAction.SelectColor -> viewModelScope.launch { updateThemeColor(action.color) }
            // 화면 이동은 ThemeSettingsScreen이 가로챈다.
            ThemeSettingsAction.Back -> Unit
        }
    }
}
