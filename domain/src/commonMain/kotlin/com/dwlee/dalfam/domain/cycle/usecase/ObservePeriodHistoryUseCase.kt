package com.dwlee.dalfam.domain.cycle.usecase

import com.dwlee.dalfam.domain.cycle.PeriodRepository
import com.dwlee.dalfam.domain.cycle.model.Period
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 지난 기록 전부를 최근 것부터 흘려보낸다. 기록 목록 화면에서 쓴다.
 *
 * 저장소는 시작일 오름차순으로 준다(주기 계산에 편한 순서). 목록은 최근 것부터 보는 게
 * 자연스러워서 여기서 뒤집는다.
 */
class ObservePeriodHistoryUseCase(
    private val repository: PeriodRepository,
) {
    operator fun invoke(): Flow<List<Period>> =
        repository.observePeriods().map { periods -> periods.sortedByDescending { it.startDate } }
}
