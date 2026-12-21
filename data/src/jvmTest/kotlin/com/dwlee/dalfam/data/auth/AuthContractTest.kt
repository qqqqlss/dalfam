package com.dwlee.dalfam.data.auth

import com.dwlee.dalfam.data.network.ServerUrl
import com.dwlee.dalfam.data.network.createHttpClient
import com.dwlee.dalfam.domain.auth.SignInResult
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.client.request.get
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * 로그인 요청·응답이 서버와 맞는지 **서버 테스트와 같은 JSON 예시 파일**로 확인하고(ADR 0011),
 * 토큰을 싣고 갱신하는 흐름(Auth 플러그인)을 본다.
 */
class AuthContractTest {
    private val serverUrl = ServerUrl("http://server.test")
    private val tokens = InMemoryTokens()
    private val requests = mutableListOf<HttpRequestData>()

    @Test
    fun 구글_로그인_요청이_서버의_예시와_같은_모양이다() = runTest {
        val client = client { json(contract("token-response.json")) }

        AuthApi(client, serverUrl).loginWithGoogle("id-token")

        val sent = requests.single()
        assertEquals("http://server.test/auth/google", sent.url.toString())
        assertEquals(keys(contract("auth-google-request.json")), keys(sent.bodyText()))
    }

    @Test
    fun 서버의_응답_예시를_읽어_토큰으로_바꾼다() = runTest {
        val client = client { json(contract("token-response.json")) }

        val response = AuthApi(client, serverUrl).loginWithGoogle("id-token")

        assertEquals(
            LoginResponse.Success(
                AuthTokens(
                    accessToken = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIzZjBjNmIxZSJ9.signature",
                    refreshToken = "q8Zk3mV1rT0bW7nYp2cXfH6sLdA9uJ4eGiK5oN8tRwE",
                ),
            ),
            response,
        )
    }

    @Test
    fun 로그인에_성공하면_토큰을_저장하고_이후_요청에_싣는다() = runTest {
        val client = client { request ->
            when (request.url.encodedPath) {
                "/auth/google" -> json(contract("token-response.json"))
                else -> json("{}")
            }
        }
        val repository = repository(client)

        assertEquals(SignInResult.Success, repository.signInWithGoogle("id-token"))
        client.get("http://server.test/ai/status")

        assertEquals(null, requests.first().headers[HttpHeaders.Authorization])
        assertEquals(
            "Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIzZjBjNmIxZSJ9.signature",
            requests.last().headers[HttpHeaders.Authorization],
        )
    }

    @Test
    fun 서버가_구글_토큰을_받지_않으면_거절로_알린다() = runTest {
        val client = client { json("""{"code": "INVALID_ID_TOKEN"}""", HttpStatusCode.Unauthorized) }

        assertEquals(SignInResult.Rejected, repository(client).signInWithGoogle("id-token"))
        assertNull(tokens.stored)
    }

    @Test
    fun 서버에_연결하지_못하면_연결_실패로_알린다() = runTest {
        val client = client { throw IOException("연결 거부") }

        assertEquals(SignInResult.NoConnection, repository(client).signInWithGoogle("id-token"))
    }

    @Test
    fun 액세스_토큰이_만료되면_리프레시_토큰으로_새로_받아_같은_요청을_다시_보낸다() = runTest {
        tokens.stored = AuthTokens(accessToken = "old-access", refreshToken = "old-refresh")
        val client = client { request ->
            when {
                request.url.encodedPath == "/auth/refresh" -> json(contract("token-response.json"))
                request.headers[HttpHeaders.Authorization] == "Bearer old-access" ->
                    json("{}", HttpStatusCode.Unauthorized, bearerChallenge = true)
                else -> json("{}")
            }
        }

        val response = client.get("http://server.test/ai/status")

        assertEquals(HttpStatusCode.OK, response.status)
        val refresh = requests.single { it.url.encodedPath == "/auth/refresh" }
        assertEquals(keys(contract("auth-refresh-request.json")), keys(refresh.bodyText()))
        assertEquals("""{"refreshToken":"old-refresh"}""", refresh.bodyText())
        assertEquals("q8Zk3mV1rT0bW7nYp2cXfH6sLdA9uJ4eGiK5oN8tRwE", tokens.stored?.refreshToken)
    }

    @Test
    fun 갱신도_거절되면_토큰을_지워_로그인_화면으로_돌아가게_한다() = runTest {
        tokens.stored = AuthTokens(accessToken = "old-access", refreshToken = "revoked")
        val client = client { request ->
            when (request.url.encodedPath) {
                "/auth/refresh" -> json(contract("invalid-refresh-token-response.json"), HttpStatusCode.Unauthorized)
                else -> json("{}", HttpStatusCode.Unauthorized, bearerChallenge = true)
            }
        }

        val response = client.get("http://server.test/ai/status")

        assertEquals(HttpStatusCode.Unauthorized, response.status)
        assertNull(tokens.stored)
    }

    @Test
    fun 갱신이_서버_오류로_실패하면_토큰은_그대로_둔다() = runTest {
        val stored = AuthTokens(accessToken = "old-access", refreshToken = "old-refresh")
        tokens.stored = stored
        val client = client { request ->
            when (request.url.encodedPath) {
                "/auth/refresh" -> json("{}", HttpStatusCode.ServiceUnavailable)
                else -> json("{}", HttpStatusCode.Unauthorized, bearerChallenge = true)
            }
        }

        client.get("http://server.test/ai/status")

        assertEquals(stored, tokens.stored)
    }

    @Test
    fun 로그인_주소와_다른_서버로는_토큰을_싣지_않는다() = runTest {
        tokens.stored = AuthTokens(accessToken = "access", refreshToken = "refresh")
        val client = client { json("{}") }

        client.get("http://server.test/auth/logout")
        client.get("http://elsewhere.test/ai/status")

        requests.forEach { assertNull(it.headers[HttpHeaders.Authorization], it.url.toString()) }
    }

    @Test
    fun 로그아웃하면_서버에_알리고_토큰을_지운다() = runTest {
        tokens.stored = AuthTokens(accessToken = "access", refreshToken = "refresh")
        val client = client { respond("", HttpStatusCode.NoContent) }

        repository(client).signOut()

        assertEquals("http://server.test/auth/logout", requests.single().url.toString())
        assertEquals("""{"refreshToken":"refresh"}""", requests.single().bodyText())
        assertNull(tokens.stored)
    }

    @Test
    fun 서버에_알리지_못해도_로그아웃한다() = runTest {
        tokens.stored = AuthTokens(accessToken = "access", refreshToken = "refresh")
        val client = client { throw IOException("연결 거부") }

        repository(client).signOut()

        assertNull(tokens.stored)
    }

    private fun client(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData): HttpClient =
        createHttpClient(
            MockEngine { request ->
                requests += request
                handler(request)
            },
            serverUrl,
            tokens,
        )

    private fun repository(client: HttpClient) = AuthRepositoryImpl(AuthApi(client, serverUrl), tokens, client)

    private fun MockRequestHandleScope.json(
        body: String,
        status: HttpStatusCode = HttpStatusCode.OK,
        bearerChallenge: Boolean = false,
    ): HttpResponseData {
        val headers = buildList {
            add(HttpHeaders.ContentType to listOf(ContentType.Application.Json.toString()))
            if (bearerChallenge) add(HttpHeaders.WWWAuthenticate to listOf("Bearer"))
        }
        return respond(body, status, headersOf(*headers.toTypedArray()))
    }

    private suspend fun HttpRequestData.bodyText(): String = body.toByteArray().decodeToString()

    private fun keys(json: String): Set<String> = Json.parseToJsonElement(json).jsonObject.keys

    private fun contract(name: String): String = File("../server/src/test/resources/contract/$name").readText()
}

/** 테스트용 메모리 토큰 저장소. */
internal class InMemoryTokens : AuthTokenSource {
    private val state = MutableStateFlow<AuthTokens?>(null)

    var stored: AuthTokens?
        get() = state.value
        set(value) {
            state.value = value
        }

    override val tokens: Flow<AuthTokens?> = state

    override suspend fun load(): AuthTokens? = stored

    override suspend fun save(tokens: AuthTokens) {
        stored = tokens
    }

    override suspend fun clear() {
        stored = null
    }
}
