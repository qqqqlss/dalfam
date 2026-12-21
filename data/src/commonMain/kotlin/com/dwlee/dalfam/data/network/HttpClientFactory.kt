package com.dwlee.dalfam.data.network

import com.dwlee.dalfam.data.auth.AuthTokenSource
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** 달팸 서버의 기본 주소. 끝에 `/`를 붙이지 않는다. `PreferencesFile`처럼 다른 문자열과 헷갈리지 않게 감싼다. */
internal class ServerUrl(val value: String)

/**
 * 서버를 부르는 HTTP 클라이언트. Retrofit + OkHttp 자리다.
 *
 * Ktor의 `Logging` 플러그인은 넣지 않는다. 요청·응답 본문에 건강 정보가 들어 있어 로그로 새어 나간다.
 *
 * `expectSuccess`는 기본값(false)으로 둔다. 4xx·5xx도 예외가 아니라 응답으로 받아 상태 코드로 나눈다.
 *
 * [tokens]를 주면 우리 서버([serverUrl])로 가는 요청에 로그인 토큰을 싣는다([installBearerAuth]).
 */
internal fun createHttpClient(
    engine: HttpClientEngine,
    serverUrl: ServerUrl? = null,
    tokens: AuthTokenSource? = null,
): HttpClient = HttpClient(engine) {
    if (serverUrl != null && tokens != null) installBearerAuth(serverUrl, tokens)
    install(ContentNegotiation) {
        // 서버가 필드를 더해도 예전 앱이 깨지지 않게 모르는 필드는 건너뛴다(ADR 0011: 필드는 추가만 한다).
        json(Json { ignoreUnknownKeys = true })
    }
    install(HttpTimeout) {
        connectTimeoutMillis = CONNECT_TIMEOUT_MILLIS
        // 답이 다 만들어질 때까지 아무것도 오지 않으므로 소켓 제한 시간도 함께 늘린다.
        requestTimeoutMillis = REQUEST_TIMEOUT_MILLIS
        socketTimeoutMillis = REQUEST_TIMEOUT_MILLIS
    }
}

private const val CONNECT_TIMEOUT_MILLIS = 10_000L

/**
 * 서버는 AI를 최대 60초씩 두 번 부른다(`dalfam.ai.claude`의 timeout, max-retries). 앱이 먼저 끊으면 서버는 답을
 * 끝까지 만들고 횟수도 쓰므로 그보다 길게 기다린다. 보통은 10초 안에 온다.
 */
private const val REQUEST_TIMEOUT_MILLIS = 130_000L
