package com.dwlee.dalfam.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwlee.dalfam.domain.cycle.usecase.ObservePeriodHistoryUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.core.annotation.KoinViewModel

/**
 * 기록 목록 화면의 상태.
 *
 * Navigation 3에서 이 ViewModel은 백스택의 `Route.History` 항목 하나에 묶인다
 * (App의 `rememberViewModelStoreNavEntryDecorator()`). 뒤로가기로 항목이 빠지면 함께 버려지고,
 * 다시 들어오면 새로 만들어진다. Fragment의 `by viewModels()`와 같은 범위다.
 */
@KoinViewModel
class HistoryViewModel(
    observePeriodHistory: ObservePeriodHistoryUseCase,
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> =
        observePeriodHistory()
            .map { periods -> HistoryUiState(isLoading = false, periods = periods) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = HistoryUiState(),
            )
}
