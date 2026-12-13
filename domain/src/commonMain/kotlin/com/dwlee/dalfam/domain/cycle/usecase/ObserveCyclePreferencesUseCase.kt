package com.dwlee.dalfam.domain.cycle.usecase

import com.dwlee.dalfam.domain.cycle.CyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.model.CyclePreferences
import kotlinx.coroutines.flow.Flow

/**
 * 평소 주기 설정을 지켜본다. 값을 전달만 하지만, ViewModel은 Repository를 직접 쓰지 않는다는
 * 규칙(ADR 0006) 때문에 단순 조회도 UseCase로 둔다.
 */
class ObserveCyclePreferencesUseCase(
    private val repository: CyclePreferencesRepository,
) {
    operator fun invoke(): Flow<CyclePreferences> = repository.observe()
}
