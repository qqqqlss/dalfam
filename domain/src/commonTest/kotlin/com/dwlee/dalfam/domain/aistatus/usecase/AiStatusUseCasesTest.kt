package com.dwlee.dalfam.domain.aistatus.usecase

import app.cash.turbine.test
import com.dwlee.dalfam.domain.aistatus.AiStatusResponse
import com.dwlee.dalfam.domain.aistatus.FakeAiConsentRepository
import com.dwlee.dalfam.domain.aistatus.FakeAiStatusRepository
import com.dwlee.dalfam.domain.aistatus.model.AiQuota
import com.dwlee.dalfam.domain.aistatus.model.AiRequestKind
import com.dwlee.dalfam.domain.aistatus.model.AiStatusReport
import com.dwlee.dalfam.domain.cycle.FakeCyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.FakePeriodRepository
import com.dwlee.dalfam.domain.cycle.date
import com.dwlee.dalfam.domain.cycle.model.Period
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** 동의 → 요청 → 저장 → 관찰이 이어지는 흐름이라 세 UseCase를 함께 확인한다. */
class AiStatusUseCasesTest {
    private var today = date("2026-12-15")
    private val report = AiStatusReport("요약", listOf("관찰"), emptyList(), emptyList())
    private val quota = AiQuota(date = today, remaining = 3, limit = 3)

    private val consent = FakeAiConsentRepository(agreed = true)
    private val statuses = FakeAiStatusRepository { _, _ -> AiStatusResponse.Success(report, quota) }
    private val periods = FakePeriodRepository(listOf(Period(startDate = date("2026-11-15"))))
    private val preferences = FakeCyclePreferencesRepository()

    private val observeAiStatus = ObserveAiStatusUseCase(consent, statuses, periods, preferences, { today })
    private val requestAiStatus = RequestAiStatusUseCase(consent, statuses, periods, preferences, { today })
    private val updateAiConsent = UpdateAiConsentUseCase(consent, statuses)

    @Test
    fun 동의하지_않으면_아무것도_보내지_않는다() = runTest {
        consent.update(false)

        assertEquals(AiStatusOverview.ConsentRequired, observeAiStatus().first())
        assertEquals(RequestAiStatusResult.ConsentRequired, requestAiStatus(AiRequestKind.AUTO))
        assertEquals(RequestAiStatusResult.ConsentRequired, requestAiStatus(AiRequestKind.MANUAL))
        assertTrue(statuses.requests.isEmpty())
    }

    @Test
    fun 기록이_없으면_보내지_않는다() = runTest {
        periods.periods.forEach { periods.delete(it.id) }

        assertEquals(AiStatusOverview.NoRecords, observeAiStatus().first())
        assertEquals(RequestAiStatusResult.NoRecords, requestAiStatus(AiRequestKind.AUTO))
        assertTrue(statuses.requests.isEmpty())
    }

    @Test
    fun 답을_받으면_저장하고_최신_상태로_보여_준다() = runTest {
        assertNull(assertIs<AiStatusOverview.Ready>(observeAiStatus().first()).report)

        assertEquals(RequestAiStatusResult.Success, requestAiStatus(AiRequestKind.AUTO))

        val ready = assertIs<AiStatusOverview.Ready>(observeAiStatus().first())
        assertEquals(report, ready.report)
        assertTrue(ready.isUpToDate)
        assertEquals(quota, ready.quota)
        assertEquals(AiRequestKind.AUTO to ready.snapshot, statuses.requests.single())
    }

    @Test
    fun 시작일을_더하면_저장해_둔_답은_지난_것이_된다() = runTest {
        requestAiStatus(AiRequestKind.AUTO)

        observeAiStatus().test {
            assertTrue(assertIs<AiStatusOverview.Ready>(awaitItem()).isUpToDate)

            periods.insert(Period(startDate = date("2026-12-14")))

            val ready = assertIs<AiStatusOverview.Ready>(awaitItem())
            assertEquals(false, ready.isUpToDate)
            assertEquals(report, ready.report)
        }
    }

    @Test
    fun 날이_바뀌면_답은_지난_것이_되고_어제_횟수는_쓰지_않는다() = runTest {
        requestAiStatus(AiRequestKind.AUTO)

        today = date("2026-12-16")

        val ready = assertIs<AiStatusOverview.Ready>(observeAiStatus().first())
        assertEquals(false, ready.isUpToDate)
        assertNull(ready.quota)
    }

    @Test
    fun 한도를_넘으면_남은_횟수만_고치고_저장해_둔_답은_그대로_둔다() = runTest {
        requestAiStatus(AiRequestKind.AUTO)
        val usedUp = quota.copy(remaining = 0)
        statuses.onRequest = { _, _ -> AiStatusResponse.LimitReached(usedUp) }

        assertEquals(RequestAiStatusResult.LimitReached, requestAiStatus(AiRequestKind.MANUAL))

        assertEquals(report, statuses.saved?.report)
        assertEquals(usedUp, statuses.quota)
    }

    @Test
    fun 실패하면_저장해_둔_답을_그대로_둔다() = runTest {
        requestAiStatus(AiRequestKind.AUTO)
        statuses.onRequest = { _, _ -> AiStatusResponse.NoConnection }

        assertEquals(RequestAiStatusResult.NoConnection, requestAiStatus(AiRequestKind.MANUAL))

        assertEquals(report, statuses.saved?.report)
        assertEquals(quota, statuses.quota)
    }

    @Test
    fun 동의를_철회하면_받아_둔_답을_지운다() = runTest {
        requestAiStatus(AiRequestKind.AUTO)

        updateAiConsent(false)

        assertEquals(false, consent.agreed)
        assertNull(statuses.saved)
        assertNull(statuses.quota)
    }

    @Test
    fun 기다리는_동안_철회하면_받은_답을_저장하지_않는다() = runTest {
        statuses.onRequest = { _, _ ->
            updateAiConsent(false)
            AiStatusResponse.Success(report, quota)
        }

        assertEquals(RequestAiStatusResult.ConsentRequired, requestAiStatus(AiRequestKind.AUTO))
        assertNull(statuses.saved)
    }
}
