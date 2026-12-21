package com.dwlee.dalfam

import com.dwlee.dalfam.domain.auth.AuthRepository
import com.dwlee.dalfam.domain.auth.SignInResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** 테스트용 로그인 저장소. [signInResult]로 서버의 답을 정하고, 받은 ID 토큰은 [receivedIdTokens]에 남긴다. */
class InMemoryAuthRepository(signedIn: Boolean = false) : AuthRepository {
    val signedIn = MutableStateFlow(signedIn)
    var signInResult: SignInResult = SignInResult.Success
    val receivedIdTokens = mutableListOf<String>()

    override fun observeSignedIn(): Flow<Boolean> = signedIn

    override suspend fun signInWithGoogle(idToken: String): SignInResult {
        receivedIdTokens += idToken
        if (signInResult == SignInResult.Success) signedIn.value = true
        return signInResult
    }

    override suspend fun signOut() {
        signedIn.value = false
    }
}
