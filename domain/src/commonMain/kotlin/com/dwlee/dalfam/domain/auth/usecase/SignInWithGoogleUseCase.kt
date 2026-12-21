package com.dwlee.dalfam.domain.auth.usecase

import com.dwlee.dalfam.domain.auth.AuthRepository
import com.dwlee.dalfam.domain.auth.SignInResult

/** 구글 계정으로 로그인한다. */
class SignInWithGoogleUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(idToken: String): SignInResult = repository.signInWithGoogle(idToken)
}
