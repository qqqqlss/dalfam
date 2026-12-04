package com.dwlee.dalfam.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwlee.dalfam.domain.cycle.usecase.ObserveCycleStatusUseCase
import com.dwlee.dalfam.domain.cycle.usecase.RecordPeriodEndResult
import com.dwlee.dalfam.domain.cycle.usecase.RecordPeriodEndUseCase
import com.dwlee.dalfam.domain.cycle.usecase.RecordPeriodStartResult
import com.dwlee.dalfam.domain.cycle.usecase.RecordPeriodStartUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

/**
 * 홈 화면의 상태를 들고 있고, 사용자 행동을 UseCase로 넘긴다.
 *
 * 단방향 데이터 흐름(UDF):
 * ```
 * 화면 --(onAction(HomeAction))--> ViewModel --> UseCase --> DB
 *   ^                                                         |
 *   +------------------(uiState: StateFlow)-------------------+
 * ```
 * 화면은 상태를 직접 바꾸지 않는다. 행동([HomeAction])만 보내고, 바뀐 상태를 받아서 다시 그린다.
 *
 * `@KoinViewModel`: Koin에 ViewModel로 등록한다. 화면에서는 지금처럼 `koinViewModel()`로 꺼낸다.
 * Hilt의 `@HiltViewModel` + `@Inject constructor`에 해당한다.
 */
@KoinViewModel
class HomeViewModel(
    observeCycleStatus: ObserveCycleStatusUseCase,
    private val recordPeriodStart: RecordPeriodStartUseCase,
    private val recordPeriodEnd: RecordPeriodEndUseCase,
) : ViewModel() {

    // 바깥에는 읽기 전용(StateFlow)만 보이고, 바꾸는 건 ViewModel 안에서만 한다.
    private val message = MutableStateFlow<HomeMessage?>(null)

    /**
     * DB 기록(Flow)과 안내 메시지를 합쳐 화면 상태 하나로 만든다.
     *
     * - `stateIn`: 차가운 Flow를 "항상 최신 값을 하나 들고 있는" StateFlow로 바꾼다.
     * - `WhileSubscribed(5_000)`: 화면이 안 보이면 5초 뒤 DB 구독을 멈춘다.
     *   화면 회전처럼 잠깐 끊기는 경우에는 다시 구독하지 않도록 5초 여유를 둔다.
     */
    val uiState: StateFlow<HomeUiState> =
        combine(observeCycleStatus(), message) { status, message ->
            HomeUiState(isLoading = false, status = status, message = message)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(),
        )

    /**
     * 화면의 모든 행동이 들어오는 입구. 공개 함수는 이것 하나다(ADR 0007).
     *
     * `when`이 `sealed interface`를 다 다루는지 컴파일러가 검사하므로,
     * [HomeAction]에 행동을 추가하고 여기서 처리하지 않으면 빌드가 실패한다.
     */
    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.StartPeriod -> startPeriod()
            HomeAction.EndPeriod -> endPeriod()
            HomeAction.MessageShown -> message.value = null
            // 화면 이동은 HomeScreen이 가로채므로 여기까지 오지 않는다.
            HomeAction.OpenHistory -> Unit
        }
    }

    private fun startPeriod() {
        // viewModelScope: 화면이 완전히 사라지면(ViewModel이 버려지면) 자동으로 취소된다.
        viewModelScope.launch {
            message.value = when (recordPeriodStart()) {
                is RecordPeriodStartResult.Success -> HomeMessage.PERIOD_STARTED
                RecordPeriodStartResult.AlreadyOngoing -> HomeMessage.ALREADY_ONGOING
                RecordPeriodStartResult.Overlaps -> HomeMessage.OVERLAPS
                RecordPeriodStartResult.FutureDate -> HomeMessage.FUTURE_DATE
            }
        }
    }

    private fun endPeriod() {
        viewModelScope.launch {
            message.value = when (recordPeriodEnd()) {
                RecordPeriodEndResult.Success -> HomeMessage.PERIOD_ENDED
                RecordPeriodEndResult.NoOngoingPeriod -> HomeMessage.NO_ONGOING_PERIOD
                RecordPeriodEndResult.FutureDate -> HomeMessage.FUTURE_DATE
                RecordPeriodEndResult.BeforeStart -> HomeMessage.BEFORE_START
            }
        }
    }
}
