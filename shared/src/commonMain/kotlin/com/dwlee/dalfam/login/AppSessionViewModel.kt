package com.dwlee.dalfam.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwlee.dalfam.domain.auth.usecase.ObserveSignedInUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.core.annotation.KoinViewModel

/**
 * 앱 최상위 상태: 로그인해 있는지.
 *
 * @property isSignedIn 아직 읽지 못했으면 null. 그동안은 아무것도 그리지 않아 로그인 화면이 번쩍이지 않게 한다.
 */
data class AppSessionUiState(
    val isSignedIn: Boolean? = null,
)

/**
 * 앱 최상위([com.dwlee.dalfam.App])에서 로그인 상태를 지켜본다(ADR 0018: 앱을 처음 열 때 로그인).
 * 로그인하면 홈으로, 로그아웃하거나 서버가 토큰 갱신을 거절하면 로그인 화면으로 바뀐다.
 */
@KoinViewModel
class AppSessionViewModel(
    observeSignedIn: ObserveSignedInUseCase,
) : ViewModel() {

    val uiState: StateFlow<AppSessionUiState> =
        observeSignedIn()
            .map { AppSessionUiState(isSignedIn = it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = AppSessionUiState(),
            )
}
