package com.dwlee.dalfam.domain.auth.usecase

import com.dwlee.dalfam.domain.auth.AuthRepository
import kotlinx.coroutines.flow.Flow

/** 로그인해 있는지 지켜본다. 앱 첫 화면(로그인 화면 또는 홈)을 고른다. */
class ObserveSignedInUseCase(private val repository: AuthRepository) {
    operator fun invoke(): Flow<Boolean> = repository.observeSignedIn()
}
