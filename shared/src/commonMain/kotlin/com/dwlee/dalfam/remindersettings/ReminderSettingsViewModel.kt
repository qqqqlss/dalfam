package com.dwlee.dalfam.remindersettings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dwlee.dalfam.domain.notification.model.ReminderSettings
import com.dwlee.dalfam.domain.notification.usecase.ObserveReminderSettingsUseCase
import com.dwlee.dalfam.domain.notification.usecase.UpdateReminderSettingsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.annotation.KoinViewModel

/**
 * "예정일 알림" 화면.
 *
 * 누르는 즉시 저장한다. 저장하면 DataStore Flow가 새 값을 흘려보내 화면이 바뀌고,
 * 같은 Flow를 지켜보는 `PeriodReminderSync`가 알림을 다시 예약한다. 이 ViewModel은 예약을 모른다.
 *
 * 알림 권한도 모른다. 권한은 플랫폼 일이라 화면이 묻고 결과만 행동으로 보낸다.
 */
@KoinViewModel
class ReminderSettingsViewModel(
    private val observeReminderSettings: ObserveReminderSettingsUseCase,
    private val updateReminderSettings: UpdateReminderSettingsUseCase,
) : ViewModel() {

    private val permissionDenied = MutableStateFlow(false)

    val uiState: StateFlow<ReminderSettingsUiState> =
        combine(observeReminderSettings(), permissionDenied) { settings, denied ->
            ReminderSettingsUiState(
                isLoading = false,
                isEnabled = settings.isEnabled,
                daysBefore = settings.daysBefore,
                permissionDenied = denied,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ReminderSettingsUiState(),
        )

    fun onAction(action: ReminderSettingsAction) {
        when (action) {
            is ReminderSettingsAction.SetEnabled -> {
                permissionDenied.value = false
                update { it.copy(isEnabled = action.enabled) }
            }
            is ReminderSettingsAction.SelectDaysBefore -> update { it.copy(daysBefore = action.days) }
            ReminderSettingsAction.PermissionDenied -> permissionDenied.value = true
            // 화면 이동은 ReminderSettingsScreen이 가로챈다.
            ReminderSettingsAction.Back -> Unit
        }
    }

    /**
     * 저장된 최신 값에서 한 항목만 바꿔 저장한다.
     * `uiState.value`가 아니라 저장소에서 읽는 이유: 화면이 구독하지 않는 동안에는 uiState가 초기값일 수 있다.
     */
    private fun update(change: (ReminderSettings) -> ReminderSettings) {
        viewModelScope.launch {
            // 선택지가 DAYS_BEFORE_RANGE 안에서만 나오므로 OutOfRange는 나오지 않는다. 나오면 저장되지 않은 채 머문다.
            updateReminderSettings(change(observeReminderSettings().first()))
        }
    }
}
