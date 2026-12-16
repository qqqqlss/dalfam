package com.dwlee.dalfam.data.aistatus

import com.dwlee.dalfam.data.network.ServerUrl
import com.dwlee.dalfam.data.network.createHttpClient
import com.dwlee.dalfam.domain.aistatus.AiStatusResponse
import com.dwlee.dalfam.domain.aistatus.model.AiQuota
import com.dwlee.dalfam.domain.aistatus.model.AiRequestKind
import com.dwlee.dalfam.domain.aistatus.model.AiStatusReport
import com.dwlee.dalfam.domain.aistatus.model.CycleSnapshot
import com.dwlee.dalfam.domain.aistatus.model.Likelihood
import com.dwlee.dalfam.domain.aistatus.model.Possibility
import com.dwlee.dalfam.domain.cycle.model.CycleAlert
import com.dwlee.dalfam.domain.cycle.model.CyclePhase
import com.dwlee.dalfam.domain.cycle.model.Fertility
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

/**
 * 앱의 DTO가 서버와 맞는지, **서버 테스트와 같은 JSON 예시 파일**로 확인한다(ADR 0011).
 * 한쪽만 필드 이름을 바꾸면 여기나 서버 테스트 중 하나가 실패한다.
 *
 * 파일을 읽으려고 jvmTest에 둔다. 테스트는 모듈 폴더(data/)에서 실행된다.
 */
class AiStatusContractTest {
    private val installId = "3f0c6b1e-8a52-4d7f-9b1a-2c5d7e90ab34"
    private val today = LocalDate(2026, 12, 15)
    private val snapshot = testSnapshot(today)

    @Test
    fun 요청이_서버의_예시와_같다() = runTest {
        var sent: HttpRequestData? = null
        val api = api { request ->
            sent = request
            json(contract("status-response.json"))
        }

        api.analyze(installId, AiRequestKind.MANUAL, snapshot)

        val request = checkNotNull(sent)
        assertEquals(HttpMethod.Post, request.method)
        assertEquals("http://server.test/ai/status", request.url.toString())
        assertEquals(ContentType.Application.Json, request.body.contentType?.withoutParameters())
        // 문자열이 아니라 JSON으로 비교한다. 필드 순서와 공백은 달라도 된다.
        assertEquals(
            Json.parseToJsonElement(contract("status-request.json")),
            Json.parseToJsonElement(request.body.toByteArray().decodeToString()),
        )
    }

    @Test
    fun 성공_응답을_읽는다() = runTest {
        val api = api { json(contract("status-response.json")) }

        assertEquals(
            AiStatusResponse.Success(
                report = AiStatusReport(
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
                ),
                quota = AiQuota(date = today, remaining = 2, limit = 3),
            ),
            api.analyze(installId, AiRequestKind.MANUAL, snapshot),
        )
    }

    @Test
    fun 서버가_필드를_더해도_읽는다() = runTest {
        val api = api { json(contract("status-response.json").replaceFirst("{", """{ "suggestedQuestions": ["질문"],""")) }

        assertIs<AiStatusResponse.Success>(api.analyze(installId, AiRequestKind.AUTO, snapshot))
    }

    @Test
    fun 한도를_넘으면_남은_횟수를_읽는다() = runTest {
        val api = api { json(contract("limit-reached-response.json"), HttpStatusCode.TooManyRequests) }

        assertEquals(
            AiStatusResponse.LimitReached(AiQuota(date = today, remaining = 0, limit = 3)),
            api.analyze(installId, AiRequestKind.MANUAL, snapshot),
        )
    }

    @Test
    fun 서버_오류와_알_수_없는_응답은_Unavailable이다() = runTest {
        val apis = listOf(
            api { json(contract("ai-unavailable-response.json"), HttpStatusCode.ServiceUnavailable) },
            api { json(contract("error-response.json"), HttpStatusCode.BadRequest) },
            api { json("""{ "summary": 1 }""") },
            api { respond("<html>로그인</html>", headers = headersOf(HttpHeaders.ContentType, "text/html")) },
        )

        apis.forEach {
            assertEquals(AiStatusResponse.Unavailable, it.analyze(installId, AiRequestKind.AUTO, snapshot))
        }
    }

    @Test
    fun 연결하지_못하면_NoConnection이다() = runTest {
        val api = api { throw IOException("연결 실패") }

        assertEquals(AiStatusResponse.NoConnection, api.analyze(installId, AiRequestKind.AUTO, snapshot))
    }

    @Test
    fun 코루틴_취소는_삼키지_않는다() = runTest {
        val api = api { throw CancellationException("화면을 닫음") }

        assertFailsWith<CancellationException> { api.analyze(installId, AiRequestKind.AUTO, snapshot) }
    }

    private fun api(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        AiStatusApi(createHttpClient(MockEngine(handler)), ServerUrl("http://server.test"))

    private fun MockRequestHandleScope.json(body: String, status: HttpStatusCode = HttpStatusCode.OK) =
        respond(body, status, headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()))

    private fun contract(name: String): String = File("../server/src/test/resources/contract/$name").readText()
}

/** 서버의 요청 예시(`status-request.json`)와 같은 값. */
internal fun testSnapshot(today: LocalDate) = CycleSnapshot(
    today = today,
    recentStartDates = listOf("2026-07-28", "2026-08-21", "2026-09-22", "2026-10-17", "2026-11-15").map(LocalDate::parse),
    cycleDay = 31,
    phase = CyclePhase.LUTEAL,
    fertility = Fertility.LOW,
    fertileWindow = LocalDate(2026, 11, 22)..LocalDate(2026, 12, 2),
    daysUntilNextPeriod = 0,
    daysLate = 2,
    averageCycleLength = 28,
    averagePeriodLength = 5,
    recordedCycleCount = 4,
    alerts = setOf(CycleAlert.IRREGULAR),
)
