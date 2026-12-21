package com.dwlee.dalfam.data.auth

import kotlinx.serialization.Serializable

/** `POST /auth/google` 요청. 서버의 `GoogleLoginRequest`와 짝이다(contract/auth-google-request.json). */
@Serializable
internal data class GoogleLoginRequestDto(val idToken: String)

/** `POST /auth/refresh`·`/auth/logout` 요청(contract/auth-refresh-request.json). */
@Serializable
internal data class RefreshTokenRequestDto(val refreshToken: String)

/** 서버가 발급한 토큰(contract/token-response.json). 만료는 남은 초다. */
@Serializable
internal data class TokenResponseDto(
    val tokenType: String,
    val accessToken: String,
    val accessTokenExpiresIn: Long,
    val refreshToken: String,
    val refreshTokenExpiresIn: Long,
)

internal fun TokenResponseDto.toTokens() = AuthTokens(accessToken = accessToken, refreshToken = refreshToken)
