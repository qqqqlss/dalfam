package com.dwlee.dalfam.data.network

import com.dwlee.dalfam.data.auth.AuthTokenSource
import com.dwlee.dalfam.data.auth.RefreshTokenRequestDto
import com.dwlee.dalfam.data.auth.TokenResponseDto
import com.dwlee.dalfam.data.auth.toTokens
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.authProvider
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType

/**
 * 우리 서버로 가는 요청에 액세스 토큰을 싣는다(`Authorization: Bearer ...`, ADR 0018). OkHttp의 Interceptor·Authenticator 자리다.
 *
 * - 처음부터 싣는다(`sendWithoutRequest`). 서버가 401로 요구할 때까지 기다리면 요청이 한 번씩 헛돈다.
 *   로그인 주소(`/auth/`)에는 싣지 않는다.
 * - 401이 오면 리프레시 토큰으로 새 토큰을 받아 같은 요청을 다시 보낸다. 서버는 리프레시 토큰을 한 번만 받아 주므로
 *   (회전) 갱신이 동시에 두 번 나가면 안 된다. Ktor가 갱신을 한 번에 하나만 하고 다른 요청은 그 결과를 기다리게 한다.
 * - 갱신도 401이면 서버가 이 기기를 끊은 것이다. 토큰을 지워 로그인 화면으로 돌아가게 한다. 연결 실패나 5xx면
 *   토큰은 그대로 두고 이번 요청만 실패한다.
 */
internal fun HttpClientConfig<*>.installBearerAuth(serverUrl: ServerUrl, tokens: AuthTokenSource) {
    install(Auth) {
        bearer {
            loadTokens {
                tokens.load()?.let { BearerTokens(accessToken = it.accessToken, refreshToken = it.refreshToken) }
            }
            refreshTokens {
                val refreshToken = oldTokens?.refreshToken ?: return@refreshTokens null
                val response = client.post("${serverUrl.value}/auth/refresh") {
                    // 이 요청이 다시 401을 받아도 갱신을 또 시도하지 않게 표시한다.
                    markAsRefreshTokenRequest()
                    contentType(ContentType.Application.Json)
                    setBody(RefreshTokenRequestDto(refreshToken))
                }
                when (response.status) {
                    HttpStatusCode.OK -> {
                        val refreshed = response.body<TokenResponseDto>().toTokens()
                        tokens.save(refreshed)
                        BearerTokens(accessToken = refreshed.accessToken, refreshToken = refreshed.refreshToken)
                    }
                    HttpStatusCode.Unauthorized -> {
                        tokens.clear()
                        null
                    }
                    else -> null
                }
            }
            sendWithoutRequest { request ->
                val url = request.url.build()
                url.toString().startsWith(serverUrl.value) && !url.encodedPath.startsWith("/auth/")
            }
        }
    }
}

/** Ktor가 기억해 둔 토큰을 잊게 한다. 로그인·로그아웃으로 저장소의 토큰이 바뀐 뒤 부른다. */
internal fun HttpClient.forgetCachedTokens() {
    authProvider<BearerAuthProvider>()?.clearToken()
}
