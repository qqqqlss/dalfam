package com.dwlee.dalfam.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwlee.dalfam.domain.auth.SignInResult
import com.dwlee.dalfam.domain.auth.usecase.SignInWithGoogleUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

/**
 * 로그인 화면. 서버 로그인은 viewModelScope에서 해서 화면이 회전해도 끊기지 않는다.
 *
 * 성공해도 여기서 화면을 옮기지 않는다. 토큰이 저장되면 [AppSessionViewModel]이 보고 앱이 홈으로 바뀐다.
 */
@KoinViewModel
class LoginViewModel(
    private val signInWithGoogle: SignInWithGoogleUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            LoginAction.SignInWithGoogle -> Unit
            LoginAction.GoogleSignInStarted -> _uiState.update { it.copy(isSigningIn = true, error = null) }
            is LoginAction.GoogleSignInFinished -> onGoogleSignInFinished(action.result)
        }
    }

    private fun onGoogleSignInFinished(result: GoogleIdTokenResult) {
        val error = when (result) {
            is GoogleIdTokenResult.Success -> {
                signIn(result.idToken)
                return
            }
            GoogleIdTokenResult.Cancelled -> null
            GoogleIdTokenResult.NoAccount -> LoginError.NO_ACCOUNT
            GoogleIdTokenResult.Failed -> LoginError.GOOGLE_FAILED
            GoogleIdTokenResult.Unsupported -> LoginError.UNSUPPORTED
        }
        _uiState.update { it.copy(isSigningIn = false, error = error) }
    }

    private fun signIn(idToken: String) {
        _uiState.update { it.copy(isSigningIn = true, error = null) }
        viewModelScope.launch {
            val error = when (signInWithGoogle(idToken)) {
                SignInResult.Success -> null
                SignInResult.Rejected -> LoginError.REJECTED
                SignInResult.NoConnection -> LoginError.NO_CONNECTION
                SignInResult.Unavailable -> LoginError.UNAVAILABLE
            }
            _uiState.update { it.copy(isSigningIn = false, error = error) }
        }
    }
}
