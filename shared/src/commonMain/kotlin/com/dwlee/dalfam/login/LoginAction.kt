package com.dwlee.dalfam.login

/** 로그인 화면에서 생기는 일. */
sealed interface LoginAction {
    /** "Google로 로그인"을 눌렀다. 계정 선택 창은 화면이 있어야 띄울 수 있어서 [LoginScreen]이 가로챈다. */
    data object SignInWithGoogle : LoginAction

    /** 계정 선택 창을 띄웠다. */
    data object GoogleSignInStarted : LoginAction

    /** 계정 선택 창이 닫혔다. 성공했으면 받은 ID 토큰으로 서버에 로그인한다. */
    data class GoogleSignInFinished(val result: GoogleIdTokenResult) : LoginAction
}
