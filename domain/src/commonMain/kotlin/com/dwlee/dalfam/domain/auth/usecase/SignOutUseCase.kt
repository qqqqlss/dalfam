package com.dwlee.dalfam.domain.auth.usecase

import com.dwlee.dalfam.domain.auth.AuthRepository

/** 이 기기에서 로그아웃한다. */
class SignOutUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.signOut()
}
