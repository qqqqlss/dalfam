package com.dwlee.dalfam.domain.auth

import kotlinx.coroutines.flow.Flow

/**
 * 달팸 계정 로그인(ADR 0018). 앱은 로그인해야 쓸 수 있다.
 *
 * 구글 계정을 고르는 화면은 플랫폼 기능이라 화면 쪽이 맡고, 여기에는 그 결과(구글 ID 토큰)만 들어온다.
 */
interface AuthRepository {

    /** 로그인해 있는지. 로그아웃하거나 서버가 토큰을 더 받아 주지 않으면 false로 바뀐다. */
    fun observeSignedIn(): Flow<Boolean>

    /** 구글 ID 토큰을 서버에 보내 달팸 계정으로 로그인한다. */
    suspend fun signInWithGoogle(idToken: String): SignInResult

    /** 이 기기에서 로그아웃한다. 서버에 알리지 못해도 기기의 토큰은 지운다. */
    suspend fun signOut()
}

/** 로그인 결과. */
sealed interface SignInResult {
    data object Success : SignInResult

    /** 서버가 구글 계정을 받아 주지 않았다(테스트 사용자가 아니거나 토큰이 맞지 않음). */
    data object Rejected : SignInResult

    /** 서버가 지금 로그인을 처리하지 못한다. 잠시 뒤 다시 하면 된다. */
    data object Unavailable : SignInResult

    /** 서버에 연결하지 못했다. */
    data object NoConnection : SignInResult
}
