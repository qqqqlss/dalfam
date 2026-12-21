package com.dwlee.dalfam.login

/**
 * 로그인 화면 상태.
 *
 * @property isSigningIn 계정 선택 창이 떠 있거나 서버에 로그인하는 중. 버튼을 막고 진행 표시를 보여 준다.
 * @property error 마지막 시도가 실패한 이유. 다시 시도하면 지운다.
 */
data class LoginUiState(
    val isSigningIn: Boolean = false,
    val error: LoginError? = null,
)

enum class LoginError {
    NO_ACCOUNT,
    GOOGLE_FAILED,
    UNSUPPORTED,
    REJECTED,
    NO_CONNECTION,
    UNAVAILABLE,
}
