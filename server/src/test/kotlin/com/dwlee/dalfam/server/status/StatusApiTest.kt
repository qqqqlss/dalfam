package com.dwlee.dalfam.server.status

import com.dwlee.dalfam.server.ai.AiClient
import com.dwlee.dalfam.server.ai.AiUnavailableException
import com.dwlee.dalfam.server.ai.CycleAlert
import com.dwlee.dalfam.server.ai.CyclePhase
import com.dwlee.dalfam.server.ai.CycleSnapshot
import com.dwlee.dalfam.server.ai.Fertility
import com.dwlee.dalfam.server.ai.Likelihood
import com.dwlee.dalfam.server.ai.Possibility
import com.dwlee.dalfam.server.ai.StatusAnalysis
import com.dwlee.dalfam.server.common.SecurityConfig
import com.dwlee.dalfam.server.common.TimeConfig
import com.dwlee.dalfam.server.quota.InMemoryQuotaStore
import com.dwlee.dalfam.server.quota.QuotaProperties
import com.dwlee.dalfam.server.quota.QuotaService
import org.hamcrest.Matchers
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.core.io.ClassPathResource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.security.oauth2.jwt.BadJwtException
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt
import org.springframework.test.json.JsonCompareMode
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import java.time.LocalDate
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

/**
 * 앱과 약속한 JSON 모양(contract/)을 지키는지 본다. 앱 쪽 DTO 테스트도 같은 예시를 쓴다(ADR 0011).
 *
 * @WebMvcTest는 웹 계층만 띄운다. 서비스와 AiClient는 자동으로 올라오지 않아 직접 넣는다.
 */
@WebMvcTest(StatusController::class)
@Import(
    StatusService::class,
    QuotaService::class,
    InMemoryQuotaStore::class,
    TimeConfig::class,
    SecurityConfig::class,
    StatusApiTest.Config::class,
)
@EnableConfigurationProperties(QuotaProperties::class)
@ExtendWith(OutputCaptureExtension::class)
class StatusApiTest(
    @Autowired private val mockMvc: MockMvc,
    @Autowired private val aiClient: RecordingAiClient,
) {
    private val requestJson = contract("status-request.json")

    // 횟수 저장소는 테스트끼리 같이 쓴다. 테스트마다 다른 사용자로 보내 서로의 횟수에 영향을 주지 않게 한다.
    private var userId = UUID.randomUUID()

    @BeforeEach
    fun reset() {
        aiClient.received = null
        aiClient.isUnavailable = false
    }

    @Test
    fun `요청 예시를 읽어 AI에 넘기고 응답 예시 모양으로 답한다`() {
        postStatus(requestJson).andExpect {
            status { isOk() }
            content { json(contract("status-response.json"), JsonCompareMode.STRICT) }
        }

        assertEquals(
            CycleSnapshot(
                today = LocalDate.of(2026, 12, 15),
                recentStartDates = listOf(
                    LocalDate.of(2026, 7, 28),
                    LocalDate.of(2026, 8, 21),
                    LocalDate.of(2026, 9, 22),
                    LocalDate.of(2026, 10, 17),
                    LocalDate.of(2026, 11, 15),
                ),
                cycleDay = 31,
                phase = CyclePhase.LUTEAL,
                fertility = Fertility.LOW,
                fertileWindowStart = LocalDate.of(2026, 11, 22),
                fertileWindowEnd = LocalDate.of(2026, 12, 2),
                daysUntilNextPeriod = 0,
                daysLate = 2,
                averageCycleLength = 28,
                averagePeriodLength = 5,
                recordedCycleCount = 4,
                alerts = setOf(CycleAlert.IRREGULAR),
            ),
            aiClient.received,
        )
    }

    @Test
    fun `선택 필드인 alerts가 없으면 빈 목록으로 읽는다`() {
        postStatus(requestJson.replaceOnce(Regex(""",\s*"alerts": \["IRREGULAR"]"""), "")).andExpect {
            status { isOk() }
        }

        assertEquals(emptySet(), aiClient.received?.alerts)
    }

    @Test
    fun `새 버전 앱이 보낸 모르는 필드는 무시한다`() {
        postStatus(requestJson.replaceOnce(Regex("\"cycleDay\""), "\"newField\": true, \"cycleDay\"")).andExpect {
            status { isOk() }
        }
    }

    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource(
        delimiter = '|',
        value = [
            // 허용 범위 밖
            "\"cycleDay\": 31            | \"cycleDay\": 0",
            "\"daysLate\": 2             | \"daysLate\": -1",
            "\"averageCycleLength\": 28  | \"averageCycleLength\": 61",
            "\"averagePeriodLength\": 5  | \"averagePeriodLength\": 15",
            // 모르는 값, 필수 필드 누락
            "\"phase\": \"LUTEAL\"       | \"phase\": \"UNKNOWN\"",
            "\"cycleDay\": 31,           | ''",
            "\"phase\": \"LUTEAL\",      | ''",
            "\"fertility\": \"LOW\",     | ''",
            "\"2026-07-28\"              | \"2026-13-28\"",
            "\"kind\": \"MANUAL\"        | \"kind\": \"FREE\"",
            "\"kind\": \"MANUAL\",       | ''",
        ],
    )
    fun `잘못된 요청은 AI를 부르지 않고 400으로 답한다`(from: String, to: String) {
        postStatus(requestJson.replaceOnce(Regex.fromLiteral(from), to)).andExpect {
            status { isBadRequest() }
            content { json(contract("error-response.json"), JsonCompareMode.STRICT) }
        }

        assertNull(aiClient.received)
    }

    @ParameterizedTest(name = "시작일 {0}개 → {1}")
    @CsvSource("0, 400", "1, 200", "13, 200", "14, 400")
    fun `시작일은 1개부터 13개까지 받는다`(count: Int, expectedStatus: Int) {
        val dates = List(count) { "\"${LocalDate.of(2025, 12, 1).plusDays(28L * it)}\"" }

        postStatus(requestJson.replaceOnce(Regex("""(?<="recentStartDates": \[)[^]]*"""), dates.joinToString())).andExpect {
            status { isEqualTo(expectedStatus) }
        }
    }

    @Test
    fun `하루 한도를 넘으면 AI를 부르지 않고 429로 답한다`() {
        repeat(3) { postStatus(requestJson).andExpect { status { isOk() } } }
        aiClient.received = null

        postStatus(requestJson).andExpect {
            status { isTooManyRequests() }
            content { json(contract("limit-reached-response.json"), JsonCompareMode.STRICT) }
        }

        assertNull(aiClient.received)
    }

    @Test
    fun `잘못된 요청은 횟수를 쓰지 않는다`() {
        val invalid = requestJson.replaceOnce(Regex.fromLiteral("\"cycleDay\": 31"), "\"cycleDay\": 0")
        repeat(3) { postStatus(invalid).andExpect { status { isBadRequest() } } }

        postStatus(requestJson).andExpect {
            status { isOk() }
            jsonPath("$.quota.manual.remaining") { value(2) }
        }
    }

    @Test
    fun `AI가 답하지 못하면 503으로 답하고 횟수를 돌려준다`() {
        aiClient.isUnavailable = true
        repeat(3) {
            postStatus(requestJson).andExpect {
                status { isServiceUnavailable() }
                content { json(contract("ai-unavailable-response.json"), JsonCompareMode.STRICT) }
            }
        }

        aiClient.isUnavailable = false
        postStatus(requestJson).andExpect {
            status { isOk() }
            jsonPath("$.quota.manual.remaining") { value(2) }
        }
    }

    @Test
    fun `잘못된 요청의 건강 정보를 로그에 남기지 않는다`(output: CapturedOutput) {
        postStatus(requestJson.replaceOnce(Regex.fromLiteral("\"averageCycleLength\": 28"), "\"averageCycleLength\": 98765"))
        postStatus(requestJson.replaceOnce(Regex.fromLiteral("\"LUTEAL\""), "\"SECRET_PHASE\""))
        postStatus(requestJson.replaceOnce(Regex.fromLiteral("\"2026-07-28\""), "\"SECRET_DATE\""))

        assertFalse("98765" in output.all)
        assertFalse("SECRET_PHASE" in output.all)
        assertFalse("SECRET_DATE" in output.all)
    }

    @Test
    fun `로그인하지 않으면 AI를 부르지 않고 401과 Bearer 요구로 답한다`() {
        mockMvc.post("/ai/status") {
            contentType = MediaType.APPLICATION_JSON
            content = requestJson
        }.andExpect {
            status { isUnauthorized() }
            header { string(HttpHeaders.WWW_AUTHENTICATE, Matchers.startsWith("Bearer")) }
        }

        assertNull(aiClient.received)
    }

    @Test
    fun `하루 한도는 사용자마다 따로 센다`() {
        repeat(3) { postStatus(requestJson).andExpect { status { isOk() } } }
        postStatus(requestJson).andExpect { status { isTooManyRequests() } }

        userId = UUID.randomUUID()
        postStatus(requestJson).andExpect {
            status { isOk() }
            jsonPath("$.quota.manual.remaining") { value(2) }
        }
    }

    @Test
    fun `예전 앱이 보내던 설치 ID는 받기만 하고 한도에 쓰지 않는다`() {
        val withInstallId = requestJson.replaceOnce(Regex("^\\{"), "{\"installId\": \"${UUID.randomUUID()}\",")
        repeat(3) { postStatus(withInstallId).andExpect { status { isOk() } } }

        // 설치 ID를 바꿔 보내도 같은 사용자라 한도가 그대로다.
        val otherInstall = requestJson.replaceOnce(Regex("^\\{"), "{\"installId\": \"${UUID.randomUUID()}\",")
        postStatus(otherInstall).andExpect { status { isTooManyRequests() } }
    }

    /** 로그인한 사용자([userId])로 보낸다. 토큰 서명 확인은 건너뛰고 인증된 상태만 만든다(서명 확인은 AuthApiTest). */
    private fun postStatus(body: String) = mockMvc.post("/ai/status") {
        contentType = MediaType.APPLICATION_JSON
        content = body
        with(jwt().jwt { it.subject(userId.toString()) })
    }

    private fun contract(name: String) = ClassPathResource("contract/$name").getContentAsString(Charsets.UTF_8)

    /** 예시 JSON이 바뀌어 바꿀 곳을 못 찾으면, 조용히 통과하지 않고 실패하게 한다. */
    private fun String.replaceOnce(from: Regex, to: String): String {
        check(from.findAll(this).count() == 1) { "예시 JSON에서 '$from'을 하나만 찾아야 한다" }
        return replace(from, Regex.escapeReplacement(to))
    }

    /** 받은 스냅샷을 기억하고, 응답 예시와 같은 값을 돌려준다. */
    class RecordingAiClient : AiClient {
        var received: CycleSnapshot? = null
        var isUnavailable = false

        override fun analyzeStatus(snapshot: CycleSnapshot): StatusAnalysis {
            received = snapshot
            if (isUnavailable) throw AiUnavailableException("TEST")
            return StatusAnalysis(
                summary = "예정일이 이틀 지났지만, 지금까지 기록한 주기 안에 있어요.",
                observations = listOf("평균 주기는 28일이에요."),
                possibilities = listOf(
                    Possibility(
                        title = "이번 주기가 조금 길어졌을 가능성",
                        likelihood = Likelihood.LIKELY,
                        reason = "기록한 주기가 24~32일로 달라졌고, 지금은 31일째예요.",
                    ),
                ),
                consultReasons = listOf("최근 주기 길이가 7일 넘게 달라졌어요."),
            )
        }
    }

    @TestConfiguration
    class Config {
        @Bean
        fun aiClient() = RecordingAiClient()

        /** 리소스 서버 설정에 필요하다. 테스트 토큰은 `jwt()`가 만들므로 실제 토큰이 오면 모두 거절한다. */
        @Bean
        fun jwtDecoder() = JwtDecoder { throw BadJwtException("테스트에서는 실제 토큰을 받지 않는다") }
    }
}
