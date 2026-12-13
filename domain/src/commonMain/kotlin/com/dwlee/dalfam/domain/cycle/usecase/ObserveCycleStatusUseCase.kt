package com.dwlee.dalfam.domain.cycle.usecase

import com.dwlee.dalfam.domain.common.time.DateProvider
import com.dwlee.dalfam.domain.cycle.CyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.PeriodRepository
import com.dwlee.dalfam.domain.cycle.model.CycleStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * 기록이나 평소 주기 설정이 바뀔 때마다 오늘의 상태를 다시 계산해 흘려보낸다.
 *
 * `combine`: 두 Flow 중 하나라도 새 값을 내면, 양쪽의 최신 값을 모아 다시 계산한다.
 * 날짜가 바뀌는 것(자정)은 감지하지 않으므로, 화면이 다시 보일 때 다시 구독한다.
 */
class ObserveCycleStatusUseCase(
    private val repository: PeriodRepository,
    private val preferencesRepository: CyclePreferencesRepository,
    private val dateProvider: DateProvider,
    private val getCycleStatus: GetCycleStatusUseCase = GetCycleStatusUseCase(),
) {
    operator fun invoke(): Flow<CycleStatus?> =
        combine(repository.observePeriods(), preferencesRepository.observe()) { periods, preferences ->
            getCycleStatus(periods, dateProvider.today(), preferences)
        }
}
