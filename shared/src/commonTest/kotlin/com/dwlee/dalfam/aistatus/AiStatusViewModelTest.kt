package com.dwlee.dalfam.aistatus

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.dwlee.dalfam.InMemoryAiConsentRepository
import com.dwlee.dalfam.InMemoryAiStatusRepository
import com.dwlee.dalfam.InMemoryCyclePreferencesRepository
import com.dwlee.dalfam.InMemoryPeriodRepository
import com.dwlee.dalfam.domain.aistatus.AiStatusResponse
import com.dwlee.dalfam.domain.aistatus.model.AiQuota
import com.dwlee.dalfam.domain.aistatus.model.AiRequestKind.AUTO
import com.dwlee.dalfam.domain.aistatus.model.AiRequestKind.MANUAL
import com.dwlee.dalfam.domain.aistatus.model.AiStatusReport
import com.dwlee.dalfam.domain.aistatus.usecase.ObserveAiStatusUseCase
import com.dwlee.dalfam.domain.aistatus.usecase.RequestAiStatusUseCase
import com.dwlee.dalfam.domain.aistatus.usecase.UpdateAiConsentUseCase
import com.dwlee.dalfam.domain.cycle.model.Period
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AiStatusViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val today = LocalDate(2026, 12, 15)
    private val report = AiStatusReport("요약", emptyList(), emptyList(), emptyList())
    private fun quota(remaining: Int) = AiQuota(date = today, remaining = remaining, limit = 3)

    private val consent = InMemoryAiConsentRepository(agreed = true)
    private val statuses = InMemoryAiStatusRepository { AiStatusResponse.Success(report, quota(3)) }
    private val periods = InMemoryPeriodRepository(listOf(Period(id = 1, startDate = LocalDate(2026, 11, 15))))
    private val preferences = InMemoryCyclePreferencesRepository()

    private fun createViewModel() = AiStatusViewModel(
        observeAiStatus = ObserveAiStatusUseCase(consent, statuses, periods, preferences, { today }),
        requestAiStatus = RequestAiStatusUseCase(consent, statuses, periods, preferences, { today }),
        updateAiConsent = UpdateAiConsentUseCase(consent, statuses),
    )

    private fun ReceiveTurbine<AiStatusUiState>.status() =
        assertIs<AiStatusContent.Status>(expectMostRecentItem().content)

    @Test
    fun 동의하기_전에는_보내지_않고_동의하면_자동으로_한_번_받는다() = runTest {
        consent.update(false)
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(AiStatusContent.ConsentRequired, expectMostRecentItem().content)
            assertTrue(statuses.requests.isEmpty())

            viewModel.onAction(AiStatusAction.Agree)

            val status = status()
            assertEquals(report, status.report)
            assertFalse(status.isOutdated)
            assertEquals(quota(3), status.quota)
            assertEquals(listOf(AUTO), statuses.requests)
        }
    }

    @Test
    fun 기록이_그대로면_다시_들어와도_보내지_않는다() = runTest {
        createViewModel().uiState.test { assertEquals(report, status().report) }
        createViewModel().uiState.test { assertEquals(report, status().report) }

        assertEquals(listOf(AUTO), statuses.requests)
    }

    @Test
    fun 답을_기다리는_동안_로딩을_보여_준다() = runTest {
        val answer = CompletableDeferred<AiStatusResponse>()
        statuses.onRequest = { answer.await() }

        createViewModel().uiState.test {
            assertTrue(expectMostRecentItem().isRequesting)

            answer.complete(AiStatusResponse.Success(report, quota(3)))

            assertFalse(expectMostRecentItem().isRequesting)
        }
    }

    @Test
    fun 새로고침은_확인한_뒤에만_보낸다() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            viewModel.onAction(AiStatusAction.RefreshClick)
            assertTrue(expectMostRecentItem().isRefreshConfirmVisible)

            viewModel.onAction(AiStatusAction.RefreshDismiss)
            assertFalse(expectMostRecentItem().isRefreshConfirmVisible)
            assertEquals(listOf(AUTO), statuses.requests)

            statuses.onRequest = { AiStatusResponse.Success(report.copy(summary = "새 요약"), quota(2)) }
            viewModel.onAction(AiStatusAction.RefreshClick)
            viewModel.onAction(AiStatusAction.RefreshConfirm)

            val state = expectMostRecentItem()
            assertFalse(state.isRefreshConfirmVisible)
            val status = assertIs<AiStatusContent.Status>(state.content)
            assertEquals("새 요약", status.report?.summary)
            assertEquals(quota(2), status.quota)
            assertEquals(listOf(AUTO, MANUAL), statuses.requests)
        }
    }

    @Test
    fun 실패하면_스스로_되풀이하지_않고_다시_시도를_누르면_보낸다() = runTest {
        statuses.onRequest = { AiStatusResponse.NoConnection }
        val viewModel = createViewModel()

        viewModel.uiState.test {
            assertEquals(AiStatusFailure.NO_CONNECTION, expectMostRecentItem().failure)
            assertEquals(listOf(AUTO), statuses.requests)

            statuses.onRequest = { AiStatusResponse.Success(report, quota(3)) }
            viewModel.onAction(AiStatusAction.Retry)

            val state = expectMostRecentItem()
            assertNull(state.failure)
            assertEquals(report, assertIs<AiStatusContent.Status>(state.content).report)
            assertEquals(listOf(AUTO, AUTO), statuses.requests)
        }
    }

    @Test
    fun 자동_한도를_넘으면_새로고침을_안내한다() = runTest {
        statuses.onRequest = { AiStatusResponse.LimitReached(quota(1)) }

        createViewModel().uiState.test {
            val state = expectMostRecentItem()
            assertEquals(AiStatusFailure.AUTO_LIMIT_REACHED, state.failure)
            assertTrue(assertIs<AiStatusContent.Status>(state.content).hasRefreshLeft)
        }
    }

    @Test
    fun 새로고침_한도를_넘으면_버튼을_끄고_지난_답은_남긴다() = runTest {
        val viewModel = createViewModel()

        viewModel.uiState.test {
            statuses.onRequest = { AiStatusResponse.LimitReached(quota(0)) }
            viewModel.onAction(AiStatusAction.RefreshConfirm)

            val state = expectMostRecentItem()
            assertNull(state.failure)
            val status = assertIs<AiStatusContent.Status>(state.content)
            assertFalse(status.hasRefreshLeft)
            assertEquals(report, status.report)
        }
    }

    @Test
    fun 기다리는_동안_철회하면_동의_화면으로_가고_다시_동의하면_다시_받는다() = runTest {
        statuses.onRequest = { CompletableDeferred<AiStatusResponse>().await() }
        val viewModel = createViewModel()

        viewModel.uiState.test {
            viewModel.onAction(AiStatusAction.WithdrawConsent)

            val state = expectMostRecentItem()
            assertEquals(AiStatusContent.ConsentRequired, state.content)
            assertFalse(state.isRequesting)

            statuses.onRequest = { AiStatusResponse.Success(report, quota(3)) }
            viewModel.onAction(AiStatusAction.Agree)
            assertEquals(report, status().report)
        }
    }
}
