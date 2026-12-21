package com.dwlee.dalfam.server.auth

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Duration

/** 구글 로그인 요청. 구글 ID 토큰은 보통 1~2KB다. */
data class GoogleLoginRequest(
    @field:NotBlank @field:Size(max = 8192) val idToken: String,
)

/** 토큰 갱신·로그아웃 요청. 우리 리프레시 토큰은 43자다. */
data class RefreshTokenRequest(
    @field:NotBlank @field:Size(max = 256) val refreshToken: String,
)

/**
 * 발급한 토큰. 만료는 기기 시계가 틀려도 맞도록 시각이 아니라 남은 초로 보낸다.
 * 앱은 액세스 토큰을 `Authorization: Bearer`로 보낸다.
 */
data class TokenResponse(
    val tokenType: String,
    val accessToken: String,
    val accessTokenExpiresIn: Long,
    val refreshToken: String,
    val refreshTokenExpiresIn: Long,
)

fun TokenPair.toResponse() = TokenResponse(
    tokenType = "Bearer",
    accessToken = accessToken,
    accessTokenExpiresIn = Duration.between(issuedAt, accessTokenExpiresAt).seconds,
    refreshToken = refreshToken,
    refreshTokenExpiresIn = Duration.between(issuedAt, refreshTokenExpiresAt).seconds,
)
