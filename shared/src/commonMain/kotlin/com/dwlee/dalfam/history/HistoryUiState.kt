package com.dwlee.dalfam.history

import com.dwlee.dalfam.domain.cycle.model.Period

/**
 * 기록 목록 화면이 그리는 데 필요한 모든 것.
 *
 * @property isLoading DB에서 첫 값을 받기 전.
 * @property periods 지난 기록, 최근 것부터.
 */
data class HistoryUiState(
    val isLoading: Boolean = true,
    val periods: List<Period> = emptyList(),
)
