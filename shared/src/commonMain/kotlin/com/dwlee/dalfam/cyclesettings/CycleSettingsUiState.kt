package com.dwlee.dalfam.cyclesettings

import com.dwlee.dalfam.domain.cycle.model.CyclePreferences
import com.dwlee.dalfam.domain.cycle.model.CycleStats
import com.dwlee.dalfam.domain.cycle.usecase.CalculateCycleStatsUseCase

/**
 * "내 주기 설정" 화면 상태.
 *
 * 저장된 값이 아니라 **고치는 중인 값(초안)**이다. [CycleSettingsAction.Save]를 눌러야 저장된다.
 * 그래서 DataStore Flow를 그대로 화면 상태로 쓰지 않고, 처음 한 번만 읽어 와서 ViewModel이 들고 있는다.
 */
data class CycleSettingsUiState(
    val isLoading: Boolean = true,
    val cycleLength: LengthSetting = LengthSetting.unknown(CycleStats.DEFAULT_CYCLE_LENGTH, CalculateCycleStatsUseCase.VALID_CYCLE_LENGTH),
    val periodLength: LengthSetting = LengthSetting.unknown(CycleStats.DEFAULT_PERIOD_LENGTH, CalculateCycleStatsUseCase.VALID_PERIOD_LENGTH),
    /** 저장을 마쳤다. 화면이 이것을 보고 뒤로 간다(한 번만 일어나는 일을 상태로 표현). */
    val isSaved: Boolean = false,
) {
    fun toPreferences() = CyclePreferences(
        typicalCycleLength = cycleLength.valueOrNull,
        typicalPeriodLength = periodLength.valueOrNull,
    )
}

/**
 * 일 수 하나를 고르는 칸. "잘 모르겠어요"를 고르면 [isUnknown]이 true이고 [value]는 화면에 흐리게만 보인다.
 *
 * @property range 고를 수 있는 범위. 기록에서도 정상으로 보는 범위와 같다.
 */
data class LengthSetting(
    val value: Int,
    val isUnknown: Boolean,
    val range: IntRange,
) {
    val valueOrNull: Int? get() = if (isUnknown) null else value
    val canDecrease: Boolean get() = !isUnknown && value > range.first
    val canIncrease: Boolean get() = !isUnknown && value < range.last

    fun plus(days: Int) = copy(value = (value + days).coerceIn(range))

    companion object {
        fun unknown(default: Int, range: IntRange) = LengthSetting(value = default, isUnknown = true, range = range)

        /** 저장된 값이 있으면 그 값, 없으면 기본값을 "모름" 상태로. */
        fun from(saved: Int?, default: Int, range: IntRange) =
            if (saved == null) unknown(default, range) else LengthSetting(saved.coerceIn(range), isUnknown = false, range = range)
    }
}
