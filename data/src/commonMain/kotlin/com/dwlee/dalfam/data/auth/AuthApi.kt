package com.dwlee.dalfam.data.auth

import com.dwlee.dalfam.data.network.ServerUrl
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import org.koin.core.annotation.Singleton

/** 서버의 로그인 결과. */
internal sealed interface LoginResponse {
    data class Success(val tokens: AuthTokens) : LoginResponse

    /** 401: 구글 토큰을 받아 주지 않았다. */
    data object Rejected : LoginResponse

    /** 그 밖의 실패(503 등). */
    data object Unavailable : LoginResponse
}

/**
 * 달팸 서버의 로그인 주소(`/auth/...`). 토큰 갱신은 HTTP 클라이언트의 Auth 플러그인이 맡는다([installBearerAuth]).
 * 통신 예외(IOException 등)는 그대로 던지고, 부르는 쪽([AuthRepositoryImpl])이 나눈다.
 */
@Singleton
internal class AuthApi(
    private val client: HttpClient,
    private val serverUrl: ServerUrl,
) {
    suspend fun loginWithGoogle(idToken: String): LoginResponse {
        val response = client.post("${serverUrl.value}/auth/google") {
            contentType(ContentType.Application.Json)
            setBody(GoogleLoginRequestDto(idToken))
        }
        return when (response.status) {
            HttpStatusCode.OK -> LoginResponse.Success(response.body<TokenResponseDto>().toTokens())
            HttpStatusCode.Unauthorized -> LoginResponse.Rejected
            else -> LoginResponse.Unavailable
        }
    }

    /** 서버에서 이 리프레시 토큰을 끊는다. 결과는 보지 않는다(모르는 토큰이어도 서버는 204로 답한다). */
    suspend fun logout(refreshToken: String) {
        client.post("${serverUrl.value}/auth/logout") {
            contentType(ContentType.Application.Json)
            setBody(RefreshTokenRequestDto(refreshToken))
        }
    }
}
