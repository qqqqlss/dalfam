package com.dwlee.dalfam.domain.cycle.usecase

import com.dwlee.dalfam.domain.cycle.CyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.model.CyclePreferences

sealed interface UpdateCyclePreferencesResult {
    data object Saved : UpdateCyclePreferencesResult

    /** 기록에서도 버리는 범위 밖의 값이다. 저장하지 않는다. */
    data object OutOfRange : UpdateCyclePreferencesResult
}

/**
 * 평소 주기 설정을 저장한다.
 *
 * 허용 범위는 기록 통계가 "정상 기록"으로 보는 범위와 같다
 * ([CalculateCycleStatsUseCase.VALID_CYCLE_LENGTH], [CalculateCycleStatsUseCase.VALID_PERIOD_LENGTH]).
 * 기록이었다면 평균에서 뺐을 값을 설정으로 받으면 앞뒤가 맞지 않기 때문이다.
 */
class UpdateCyclePreferencesUseCase(
    private val repository: CyclePreferencesRepository,
) {
    suspend operator fun invoke(preferences: CyclePreferences): UpdateCyclePreferencesResult {
        val cycleOk = preferences.typicalCycleLength?.let { it in CalculateCycleStatsUseCase.VALID_CYCLE_LENGTH } ?: true
        val periodOk = preferences.typicalPeriodLength?.let { it in CalculateCycleStatsUseCase.VALID_PERIOD_LENGTH } ?: true
        if (!cycleOk || !periodOk) return UpdateCyclePreferencesResult.OutOfRange

        repository.update(preferences)
        return UpdateCyclePreferencesResult.Saved
    }
}
