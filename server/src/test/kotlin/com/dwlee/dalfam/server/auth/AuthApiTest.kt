package com.dwlee.dalfam.server.auth

import com.dwlee.dalfam.server.common.TestDatabase
import org.hamcrest.Matchers
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.annotation.Primary
import org.springframework.core.io.ClassPathResource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.test.json.JsonAssert
import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals

/**
 * 서버 전체를 띄워 로그인 → 갱신 → 로그아웃이 설정과 맞물려 도는지, 앱과 약속한 JSON 모양(contract/)을 지키는지 본다.
 * 구글 확인만 가짜로 바꾼다.
 */
@SpringBootTest(
    properties = [
        "dalfam.auth.jwt.secret=$TEST_JWT_SECRET",
        "dalfam.auth.google.client-ids=test-client",
    ],
)
@AutoConfigureMockMvc
@Import(TestDatabase::class)
@ExtendWith(OutputCaptureExtension::class)
class AuthApiTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val jwtDecoder: JwtDecoder,
) {

    @Test
    fun `구글 로그인 요청 예시를 받아 응답 예시 모양으로 토큰을 준다`() {
        val response = post("/auth/google", contract("auth-google-request.json"))
            .andExpect { status { isOk() } }
            .andReturn().response.contentAsString

        // 토큰 값은 매번 달라 예시의 값으로 바꾼 뒤 나머지(필드 이름, 만료 초)를 그대로 비교한다.
        val example = contract("token-response.json")
        val normalized = response
            .replace(Regex(""""accessToken":"[^"]+""""), """"accessToken":"${field(example, "accessToken")}"""")
            .replace(Regex(""""refreshToken":"[^"]+""""), """"refreshToken":"${field(example, "refreshToken")}"""")
        JsonAssert.comparator(JsonCompareMode.STRICT).assertIsMatch(example, normalized)
    }

    @Test
    fun `액세스 토큰에는 우리 서버가 서명한 사용자 ID가 들어 있다`() {
        val first = login("google-user-a")
        val again = login("google-user-a")
        val other = login("google-user-b")

        val userId = jwtDecoder.decode(first.accessToken).subject
        UUID.fromString(userId)
        assertEquals(userId, jwtDecoder.decode(again.accessToken).subject)
        assertNotEquals(userId, jwtDecoder.decode(other.accessToken).subject)
    }

    @Test
    fun `갱신하면 새 토큰을 주고, 쓴 리프레시 토큰은 다시 받지 않는다`() {
        val tokens = login("google-user-c")

        post("/auth/refresh", refreshBody(tokens.refreshToken)).andExpect { status { isOk() } }

        post("/auth/refresh", refreshBody(tokens.refreshToken)).andExpect {
            status { isUnauthorized() }
            content { json(contract("invalid-refresh-token-response.json"), JsonCompareMode.STRICT) }
        }
    }

    @Test
    fun `로그아웃하면 그 리프레시 토큰은 받지 않는다`() {
        val tokens = login("google-user-d")

        post("/auth/logout", refreshBody(tokens.refreshToken)).andExpect { status { isNoContent() } }

        post("/auth/refresh", refreshBody(tokens.refreshToken)).andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `구글 토큰이 맞지 않으면 401로 답한다`() {
        post("/auth/google", """{"idToken": "$INVALID"}""").andExpect {
            status { isUnauthorized() }
            jsonPath("$.code") { value("INVALID_ID_TOKEN") }
        }
    }

    @Test
    fun `구글 공개키를 받아 오지 못하면 503으로 답한다`() {
        post("/auth/google", """{"idToken": "$OFFLINE"}""").andExpect {
            status { isServiceUnavailable() }
            jsonPath("$.code") { value("AUTH_UNAVAILABLE") }
        }
    }

    @Test
    fun `빈 토큰은 요청 오류로 답한다`() {
        post("/auth/google", """{"idToken": ""}""").andExpect {
            status { isBadRequest() }
            content { json(contract("error-response.json"), JsonCompareMode.STRICT) }
        }
    }

    @Test
    fun `토큰 값은 로그에 남지 않는다`(output: CapturedOutput) {
        val tokens = login("google-user-e")
        post("/auth/refresh", refreshBody(tokens.refreshToken))
        post("/auth/refresh", refreshBody(tokens.refreshToken))

        assertFalse("google-user-e" in output.all)
        assertFalse(tokens.refreshToken in output.all)
        assertFalse(tokens.accessToken in output.all)
    }

    @Test
    fun `발급한 액세스 토큰으로 AI 상태 요약을 부를 수 있다`() {
        val tokens = login("google-user-ai")

        mockMvc.post("/ai/status") {
            contentType = MediaType.APPLICATION_JSON
            content = contract("status-request.json")
            header(HttpHeaders.AUTHORIZATION, "Bearer ${tokens.accessToken}")
        }.andExpect { status { isOk() } }
    }

    @Test
    fun `우리 서버가 서명하지 않은 토큰으로는 AI를 부를 수 없다`() {
        val forged = login("google-user-forged").accessToken.dropLast(4) + "AAAA"

        mockMvc.post("/ai/status") {
            contentType = MediaType.APPLICATION_JSON
            content = contract("status-request.json")
            header(HttpHeaders.AUTHORIZATION, "Bearer $forged")
        }.andExpect {
            status { isUnauthorized() }
            header { string(HttpHeaders.WWW_AUTHENTICATE, Matchers.containsString("invalid_token")) }
        }
    }

    private fun login(googleSubject: String): Tokens {
        val body = post("/auth/google", """{"idToken": "$googleSubject"}""")
            .andExpect { status { isOk() } }
            .andReturn().response.contentAsString
        return Tokens(accessToken = field(body, "accessToken"), refreshToken = field(body, "refreshToken"))
    }

    private fun refreshBody(refreshToken: String) = """{"refreshToken": "$refreshToken"}"""

    private fun post(path: String, body: String) = mockMvc.post(path) {
        contentType = MediaType.APPLICATION_JSON
        content = body
    }

    private fun contract(name: String) = ClassPathResource("contract/$name").getContentAsString(Charsets.UTF_8)

    private fun field(json: String, name: String): String =
        checkNotNull(Regex(""""$name"\s*:\s*"([^"]+)"""").find(json)) { "'$name'을 찾지 못했다" }.groupValues[1]

    private data class Tokens(val accessToken: String, val refreshToken: String)

    @TestConfiguration
    class Config {
        /** ID 토큰 문자열을 구글 계정의 sub로 본다. 정해 둔 두 값만 실패를 흉내 낸다. */
        @Bean
        @Primary
        fun fakeGoogleIdTokenVerifier() = GoogleIdTokenVerifier { idToken ->
            when (idToken) {
                INVALID -> throw InvalidIdTokenException()
                OFFLINE -> throw AuthUnavailableException()
                else -> GoogleIdentity(idToken)
            }
        }
    }

    private companion object {
        const val INVALID = "invalid-google-token"
        const val OFFLINE = "google-is-unreachable"
    }
}
