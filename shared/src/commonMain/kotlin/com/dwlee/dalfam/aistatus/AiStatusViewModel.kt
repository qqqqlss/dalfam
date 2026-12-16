package com.dwlee.dalfam.aistatus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwlee.dalfam.domain.aistatus.model.AiRequestKind
import com.dwlee.dalfam.domain.aistatus.model.CycleSnapshot
import com.dwlee.dalfam.domain.aistatus.usecase.AiStatusOverview
import com.dwlee.dalfam.domain.aistatus.usecase.ObserveAiStatusUseCase
import com.dwlee.dalfam.domain.aistatus.usecase.RequestAiStatusResult
import com.dwlee.dalfam.domain.aistatus.usecase.RequestAiStatusUseCase
import com.dwlee.dalfam.domain.aistatus.usecase.UpdateAiConsentUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

/**
 * "AI 상태 요약" 화면.
 *
 * 저장해 둔 답이 지금 기록과 맞지 않으면(처음이거나, 날이나 기록이 바뀌었으면) 스스로 한 번 요청한다(AUTO).
 * 맞으면 요청하지 않고 저장해 둔 답을 보여 준다. 사용자가 새로고침하면 횟수를 하나 쓴다(MANUAL).
 */
@KoinViewModel
class AiStatusViewModel(
    observeAiStatus: ObserveAiStatusUseCase,
    private val requestAiStatus: RequestAiStatusUseCase,
    private val updateAiConsent: UpdateAiConsentUseCase,
) : ViewModel() {

    /** 저장되지 않는, 이 화면에서만 쓰는 상태. */
    private data class ScreenState(
        val isRequesting: Boolean = false,
        val failure: AiStatusFailure? = null,
        val isRefreshConfirmVisible: Boolean = false,
    )

    private val screenState = MutableStateFlow(ScreenState())
    private var requestJob: Job? = null
    private var lastKind = AiRequestKind.AUTO

    /** 자동 요청을 이미 해 본 값. 실패했을 때 같은 값으로 끝없이 다시 보내지 않게 한다. */
    private var autoRequested: CycleSnapshot? = null

    val uiState: StateFlow<AiStatusUiState> =
        combine(observeAiStatus().onEach(::requestIfNeeded), screenState) { overview, screen ->
            AiStatusUiState(
                content = overview.toContent(),
                isRequesting = screen.isRequesting,
                failure = screen.failure,
                isRefreshConfirmVisible = screen.isRefreshConfirmVisible,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AiStatusUiState(),
        )

    fun onAction(action: AiStatusAction) {
        when (action) {
            // 동의가 저장되면 observeAiStatus가 Ready를 흘려보내고, requestIfNeeded가 첫 요청을 보낸다.
            AiStatusAction.Agree -> viewModelScope.launch { updateAiConsent(true) }
            AiStatusAction.WithdrawConsent -> withdrawConsent()
            AiStatusAction.RefreshClick -> screenState.update { it.copy(isRefreshConfirmVisible = true) }
            AiStatusAction.RefreshDismiss -> screenState.update { it.copy(isRefreshConfirmVisible = false) }
            AiStatusAction.RefreshConfirm -> request(AiRequestKind.MANUAL)
            AiStatusAction.Retry -> request(lastKind)
            // 화면 이동은 AiStatusScreen이 가로챈다.
            AiStatusAction.Back -> Unit
        }
    }

    private fun requestIfNeeded(overview: AiStatusOverview) {
        if (overview !is AiStatusOverview.Ready || overview.isUpToDate) return
        if (overview.snapshot == autoRequested) return
        autoRequested = overview.snapshot
        request(AiRequestKind.AUTO)
    }

    private fun request(kind: AiRequestKind) {
        if (requestJob?.isActive == true) return
        lastKind = kind
        screenState.value = ScreenState(isRequesting = true)
        requestJob = viewModelScope.launch {
            val failure = when (requestAiStatus(kind)) {
                RequestAiStatusResult.NoConnection -> AiStatusFailure.NO_CONNECTION
                RequestAiStatusResult.Unavailable -> AiStatusFailure.UNAVAILABLE
                // 새로고침 횟수를 다 쓴 것은 실패가 아니라 "남은 횟수 0"으로 화면에 나타난다.
                RequestAiStatusResult.LimitReached ->
                    AiStatusFailure.AUTO_LIMIT_REACHED.takeIf { kind == AiRequestKind.AUTO }
                RequestAiStatusResult.Success,
                RequestAiStatusResult.ConsentRequired,
                RequestAiStatusResult.NoRecords,
                -> null
            }
            screenState.value = ScreenState(failure = failure)
        }
    }

    private fun withdrawConsent() {
        requestJob?.cancel()
        screenState.value = ScreenState()
        // 다시 동의하면 자동 요청도 처음부터 다시 한다.
        autoRequested = null
        viewModelScope.launch { updateAiConsent(false) }
    }

    private fun AiStatusOverview.toContent(): AiStatusContent = when (this) {
        AiStatusOverview.ConsentRequired -> AiStatusContent.ConsentRequired
        AiStatusOverview.NoRecords -> AiStatusContent.NoRecords
        is AiStatusOverview.Ready -> AiStatusContent.Status(
            report = report,
            isOutdated = report != null && !isUpToDate,
            quota = quota,
        )
    }
}
