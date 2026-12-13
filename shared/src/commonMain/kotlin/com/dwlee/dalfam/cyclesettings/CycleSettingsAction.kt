package com.dwlee.dalfam.cyclesettings

/** "내 주기 설정" 화면에서 할 수 있는 행동. */
sealed interface CycleSettingsAction {
    /** 평소 주기 +/- 버튼. [days]는 +1 또는 -1. */
    data class ChangeCycleLength(val days: Int) : CycleSettingsAction

    /** 평소 생리 기간 +/- 버튼. */
    data class ChangePeriodLength(val days: Int) : CycleSettingsAction

    /** 평소 주기 "잘 모르겠어요" 체크. */
    data class SetCycleUnknown(val unknown: Boolean) : CycleSettingsAction

    /** 평소 생리 기간 "잘 모르겠어요" 체크. */
    data class SetPeriodUnknown(val unknown: Boolean) : CycleSettingsAction

    data object Save : CycleSettingsAction

    /** 화면 이동이라 [CycleSettingsScreen]이 가로챈다. */
    data object Back : CycleSettingsAction
}
