package com.dwlee.dalfam.cyclesettings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwlee.dalfam.domain.cycle.model.CycleStats
import com.dwlee.dalfam.domain.cycle.usecase.CalculateCycleStatsUseCase
import com.dwlee.dalfam.domain.cycle.usecase.ObserveCyclePreferencesUseCase
import com.dwlee.dalfam.domain.cycle.usecase.UpdateCyclePreferencesResult
import com.dwlee.dalfam.domain.cycle.usecase.UpdateCyclePreferencesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

/**
 * "내 주기 설정" 화면.
 *
 * 다른 화면과 다른 점: 화면 상태가 DB/DataStore를 그대로 비추지 않는다.
 * - 홈·달력은 "저장된 값 = 화면"이라 Flow를 `stateIn`으로 바로 내보냈다.
 * - 여기는 사용자가 +/-로 고치는 동안 저장하지 않는다(저장 버튼). 그래서 처음 값을 `first()`로
 *   한 번 읽어 오고, 그 뒤로는 ViewModel이 [MutableStateFlow]로 초안을 들고 있는다.
 *   계속 지켜보면 저장할 때마다 초안이 덮여서 오히려 헷갈린다.
 */
@KoinViewModel
class CycleSettingsViewModel(
    observeCyclePreferences: ObserveCyclePreferencesUseCase,
    private val updateCyclePreferences: UpdateCyclePreferencesUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CycleSettingsUiState())
    val uiState: StateFlow<CycleSettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = observeCyclePreferences().first()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    cycleLength = LengthSetting.from(
                        saved.typicalCycleLength,
                        CycleStats.DEFAULT_CYCLE_LENGTH,
                        CalculateCycleStatsUseCase.VALID_CYCLE_LENGTH,
                    ),
                    periodLength = LengthSetting.from(
                        saved.typicalPeriodLength,
                        CycleStats.DEFAULT_PERIOD_LENGTH,
                        CalculateCycleStatsUseCase.VALID_PERIOD_LENGTH,
                    ),
                )
            }
        }
    }

    fun onAction(action: CycleSettingsAction) {
        when (action) {
            is CycleSettingsAction.ChangeCycleLength ->
                _uiState.update { it.copy(cycleLength = it.cycleLength.plus(action.days)) }
            is CycleSettingsAction.ChangePeriodLength ->
                _uiState.update { it.copy(periodLength = it.periodLength.plus(action.days)) }
            is CycleSettingsAction.SetCycleUnknown ->
                _uiState.update { it.copy(cycleLength = it.cycleLength.copy(isUnknown = action.unknown)) }
            is CycleSettingsAction.SetPeriodUnknown ->
                _uiState.update { it.copy(periodLength = it.periodLength.copy(isUnknown = action.unknown)) }
            CycleSettingsAction.Save -> save()
            // 화면 이동은 CycleSettingsScreen이 가로챈다.
            CycleSettingsAction.Back -> Unit
        }
    }

    private fun save() {
        viewModelScope.launch {
            // 화면의 +/-가 범위 안에서만 움직이므로 OutOfRange는 나오지 않는다. 나오면 저장되지 않은 채 머문다.
            when (updateCyclePreferences(_uiState.value.toPreferences())) {
                UpdateCyclePreferencesResult.Saved -> _uiState.update { it.copy(isSaved = true) }
                UpdateCyclePreferencesResult.OutOfRange -> Unit
            }
        }
    }
}
