package com.dwlee.dalfam.server.ai

import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.dwlee.dalfam.server.common.TimeConfig
import com.dwlee.dalfam.server.quota.InMemoryQuotaStore
import com.dwlee.dalfam.server.quota.PlanLimits
import com.dwlee.dalfam.server.quota.QuotaKind
import com.dwlee.dalfam.server.quota.QuotaProperties
import com.dwlee.dalfam.server.quota.QuotaService
import com.dwlee.dalfam.server.status.StatusService
import com.sun.net.httpserver.HttpServer
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.math.BigDecimal
import java.net.InetAddress
import java.net.InetSocketAddress
import java.time.Duration
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 실제 API 대신 이 PC에 띄운 가짜 HTTP 서버를 부른다. SDK가 만든 요청 JSON과, 답을 읽는 과정을 그대로 확인할 수 있다.
 */
@ExtendWith(OutputCaptureExtension::class)
class ClaudeAiClientTest {

    private val jsonMapper = JsonMapper()
    private var receivedBody: JsonNode? = null
    private var responseStatus = 200
    private var responseBody = ""
    private val requestCount = AtomicInteger()

    // 시간 초과 테스트에서만 닫아 둔다. 열려 있으면 바로 답한다.
    private var responseGate = CountDownLatch(0)

    private val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0).apply {
        createContext("/v1/messages") { exchange ->
            requestCount.incrementAndGet()
            receivedBody = jsonMapper.readTree(exchange.requestBody.readBytes())
            responseGate.await()
            val bytes = responseBody.toByteArray()
            exchange.responseHeaders.add("content-type", "application/json")
            exchange.sendResponseHeaders(responseStatus, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        // 요청마다 스레드를 써서, 답이 늦은 요청이 다음 요청을 막지 않게 한다.
        executor = Executors.newVirtualThreadPerTaskExecutor()
        start()
    }

    private val clock = TimeConfig().clock()
    private val spendStore = InMemoryAiSpendStore()
    private val client = claudeClient(testAiProperties())

    private fun claudeClient(properties: AiProperties) = ClaudeAiClient(
        client = AnthropicOkHttpClient.builder()
            .apiKey("test-key")
            .baseUrl("http://127.0.0.1:${server.address.port}")
            .timeout(properties.claude.timeout)
            .maxRetries(properties.claude.maxRetries)
            .build(),
        jsonMapper = jsonMapper,
        properties = properties.claude,
        price = properties.claudePrice,
        budget = AiBudget(spendStore, clock, properties),
    )

    @AfterEach
    fun stopServer() {
        responseGate.countDown()
        server.stop(0)
    }

    @Test
    fun `답을 읽어 상태 설명으로 바꾼다`() {
        responseBody = message(text = ANSWER)

        assertEquals(
            StatusAnalysis(
                summary = "SECRET_SUMMARY",
                observations = listOf("관찰"),
                possibilities = listOf(Possibility("임신 가능성", Likelihood.POSSIBLE, "근거")),
                consultReasons = listOf("최근 주기 길이가 7일 넘게 달라졌어요."),
            ),
            client.analyzeStatus(testSnapshot(alerts = setOf(CycleAlert.IRREGULAR))),
        )
    }

    @Test
    fun `설정한 모델과 지시문, 스냅샷을 보낸다`() {
        responseBody = message(text = ANSWER)

        client.analyzeStatus(testSnapshot())

        val body = checkNotNull(receivedBody)
        assertEquals("claude-haiku-5-5", body["model"].stringValue())
        assertEquals("low", body["output_config"]["effort"].stringValue())
        assertTrue("달팸" in body["system"].stringValue())

        val snapshot = jsonMapper.readTree(body["messages"].single()["content"].stringValue())
        assertEquals("2026-12-15", snapshot["today"].stringValue())
        assertEquals("2026-10-17", snapshot["recentStartDates"][0].stringValue())
        // 보내면 "지금은 가능성이 낮은 시기"라고 말해 "안전한 날"로 읽힌다.
        assertFalse(snapshot.has("fertility"))
    }

    @Test
    fun `지금 상황에 맞는 지시문만 보낸다`() {
        responseBody = message(text = ANSWER)
        val late = testSnapshot()
        val afterFertile = late.copy(daysLate = 0, daysUntilNextPeriod = 3)
        val firstFertileDay = afterFertile.copy(fertileWindowStart = late.today)
        val beforeFertile = afterFertile.copy(fertileWindowStart = late.today.plusDays(1))

        fun situationsSentFor(snapshot: CycleSnapshot): List<String> {
            client.analyzeStatus(snapshot)
            return checkNotNull(receivedBody)["system"].stringValue().lines().filter { it.startsWith("# 지금 상황") }
        }

        assertEquals(listOf("# 지금 상황: 예정일이 지났다"), situationsSentFor(late))
        val fertileStarted = listOf("# 지금 상황: 예정일 전이고, 예상 가임기가 시작됐거나 지났다")
        assertEquals(fertileStarted, situationsSentFor(afterFertile))
        assertEquals(fertileStarted, situationsSentFor(firstFertileDay))
        assertEquals(listOf("# 지금 상황: 예상 가임기가 아직 시작되지 않았다"), situationsSentFor(beforeFertile))
    }

    @Test
    fun `AI가 세지 않도록 주기 길이와 예정일을 계산해 함께 보낸다`() {
        responseBody = message(text = ANSWER)

        client.analyzeStatus(testSnapshot())

        val body = checkNotNull(receivedBody)
        val input = jsonMapper.readTree(body["messages"].single()["content"].stringValue())
        assertEquals(listOf(29), input["recentCycleLengths"].toList().map { it.intValue() })
        assertTrue(input["longerThanAllRecorded"].booleanValue())
        assertEquals(testSnapshot().nextPeriodDate().toString(), input["nextPeriodDate"].stringValue())
        // 지시문은 이 이름으로 값의 뜻을 설명한다. 보내는 이름이 바뀌면 지시문도 고쳐야 한다.
        input.propertyNames().forEach { name ->
            assertTrue(name in body["system"].stringValue(), "지시문에 $name 설명이 없다")
        }
    }

    @Test
    fun `답의 모양을 JSON 스키마로 정해 보낸다`() {
        responseBody = message(text = ANSWER)

        client.analyzeStatus(testSnapshot())

        val schema = checkNotNull(receivedBody)["output_config"]["format"]["schema"]
        assertEquals(setOf("summary", "observations", "possibilities"), schema["properties"].propertyNames().toSet())
        assertTrue("한두 문장" in schema["properties"]["summary"]["description"].stringValue())
        assertTrue("UNLIKELY" in schema.toString())
    }

    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource("refusal, REFUSAL", "max_tokens, MAX_TOKENS", "pause_turn, UNEXPECTED_STOP")
    fun `끝까지 만들지 못한 답은 쓰지 않는다`(stopReason: String, expected: String) {
        responseBody = message(text = ANSWER, stopReason = stopReason)

        assertEquals(expected, assertThrows<AiUnavailableException> { client.analyzeStatus(testSnapshot()) }.result)
    }

    @ParameterizedTest(name = "HTTP {0}")
    @CsvSource("401", "429", "500", "529")
    fun `API 오류는 상태 코드만 남긴다`(status: Int) {
        responseStatus = status
        responseBody = """{"type":"error","error":{"type":"api_error","message":"SECRET_ERROR"}}"""

        val e = assertThrows<AiUnavailableException> { client.analyzeStatus(testSnapshot()) }

        assertEquals("HTTP_$status", e.result)
    }

    @Test
    fun `서버에 닿지 못하면 실패로 본다`() {
        server.stop(0)

        assertEquals("IO_ERROR", assertThrows<AiUnavailableException> { client.analyzeStatus(testSnapshot()) }.result)
    }

    @Test
    fun `읽을 수 없는 답은 쓰지 않고, 그 내용을 예외에 싣지 않는다`() {
        responseBody = message(text = """{"summary":"SECRET_SUMMARY"""")

        val e = assertThrows<AiUnavailableException> { client.analyzeStatus(testSnapshot()) }

        assertEquals("INVALID_ANSWER", e.result)
        assertNull(e.cause)
        assertFalse("SECRET" in e.toString())
    }

    @Test
    fun `로그에는 결과 코드와 토큰 수만 남긴다`(output: CapturedOutput) {
        responseBody = message(text = ANSWER)

        client.analyzeStatus(testSnapshot())

        assertTrue("result=OK inputTokens=100 outputTokens=20" in output.all)
        assertFalse("SECRET" in output.all)
        assertFalse("2026-10-17" in output.all)
    }

    @Test
    fun `답의 토큰 수에 단가를 곱해 오늘 쓴 금액에 더한다`() {
        responseBody = message(text = ANSWER)

        repeat(2) { client.analyzeStatus(testSnapshot()) }

        assertSpent("0.0006") // (100 × 1 + 20 × 10) / 100만 × 2번
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource("refusal", "max_tokens")
    fun `쓰지 못한 답도 토큰을 썼으므로 금액에 더한다`(stopReason: String) {
        responseBody = message(text = ANSWER, stopReason = stopReason)

        assertThrows<AiUnavailableException> { client.analyzeStatus(testSnapshot()) }

        assertSpent("0.0003")
    }

    @Test
    fun `읽을 수 없는 답도 금액에 더한다`() {
        responseBody = message(text = """{"summary":"SECRET_SUMMARY"""")

        assertThrows<AiUnavailableException> { client.analyzeStatus(testSnapshot()) }

        assertSpent("0.0003")
    }

    @Test
    fun `토큰 수를 알 수 없는 답은 0원이 아니라 출력 상한만큼 쓴 것으로 센다`() {
        responseBody = "{"

        assertThrows<AiUnavailableException> { client.analyzeStatus(testSnapshot()) }

        assertSpent("0.16") // 16,000 × 10 / 100만
    }

    @Test
    fun `시간을 넘기면 재시도까지 모두 출력 상한만큼 쓴 것으로 센다`() {
        responseGate = CountDownLatch(1)
        val client = claudeClient(testAiProperties(timeout = Duration.ofMillis(300), maxRetries = 1))

        val e = assertThrows<AiUnavailableException> { client.analyzeStatus(testSnapshot()) }

        assertEquals("IO_ERROR", e.result)
        assertEquals(2, requestCount.get())
        assertSpent("0.32")
    }

    @Test
    fun `오류 응답을 받으면 금액에 더하지 않는다`() {
        responseStatus = 500
        responseBody = """{"type":"error","error":{"type":"api_error","message":"오류"}}"""

        assertThrows<AiUnavailableException> { client.analyzeStatus(testSnapshot()) }

        assertSpent("0")
    }

    @Test
    fun `연결조차 못 했으면 금액에 더하지 않는다`() {
        server.stop(0)

        assertThrows<AiUnavailableException> { client.analyzeStatus(testSnapshot()) }

        assertSpent("0")
    }

    @Test
    fun `예산을 다 쓰면 Claude를 부르지 않고 실패하며, 사용자의 하루 한도는 돌려준다`() {
        responseBody = message(text = ANSWER)
        val quotaService = QuotaService(InMemoryQuotaStore(), clock, QuotaProperties(PlanLimits(auto = 2, manual = 3)))
        // 한 번 부르면(0.0003달러) 예산을 넘는다.
        val service = StatusService(claudeClient(testAiProperties(dailyLimitUsd = "0.0002")), quotaService)
        val userId = UUID.randomUUID()
        service.analyze(userId, QuotaKind.MANUAL, testSnapshot())

        val e = assertThrows<AiUnavailableException> { service.analyze(userId, QuotaKind.MANUAL, testSnapshot()) }

        assertEquals("BUDGET_EXCEEDED", e.result)
        assertEquals(1, requestCount.get())
        assertEquals(2, quotaService.status(userId).manual.remaining)
    }

    private fun assertSpent(usd: String) {
        val spent = spendStore.spent(LocalDate.now(clock))
        // BigDecimal의 equals는 0.10과 0.1을 다르게 본다.
        assertEquals(0, BigDecimal(usd).compareTo(spent), "쓴 금액: $spent")
    }

    private fun message(text: String, stopReason: String = "end_turn") = jsonMapper.writeValueAsString(
        mapOf(
            "id" to "msg_test",
            "type" to "message",
            "role" to "assistant",
            "model" to "claude-haiku-5-5",
            "content" to listOf(
                mapOf("type" to "thinking", "thinking" to "", "signature" to "test"),
                mapOf("type" to "text", "text" to text),
            ),
            "stop_reason" to stopReason,
            "usage" to mapOf("input_tokens" to 100, "output_tokens" to 20),
        ),
    )

    private companion object {
        const val ANSWER = """{"summary":"SECRET_SUMMARY","observations":["관찰"],""" +
            """"possibilities":[{"title":"임신 가능성","likelihood":"POSSIBLE","reason":"근거"}]}"""
    }
}
