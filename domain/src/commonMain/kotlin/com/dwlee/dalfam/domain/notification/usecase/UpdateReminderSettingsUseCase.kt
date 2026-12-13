package com.dwlee.dalfam.domain.notification.usecase

import com.dwlee.dalfam.domain.notification.ReminderSettingsRepository
import com.dwlee.dalfam.domain.notification.model.ReminderSettings

sealed interface UpdateReminderSettingsResult {
    data object Saved : UpdateReminderSettingsResult

    /** [ReminderSettings.DAYS_BEFORE_RANGE] 밖의 값이다. 저장하지 않는다. */
    data object OutOfRange : UpdateReminderSettingsResult
}

/**
 * 예정일 알림 설정을 저장한다.
 *
 * 알림 권한은 여기서 확인하지 않는다. 권한은 플랫폼·화면의 일이라 화면이 먼저 받아 온 뒤 이 UseCase를 부른다.
 * 저장하면 [ObservePeriodReminderUseCase]가 새 값을 흘려보내고, 알림이 다시 예약된다.
 */
class UpdateReminderSettingsUseCase(
    private val repository: ReminderSettingsRepository,
) {
    suspend operator fun invoke(settings: ReminderSettings): UpdateReminderSettingsResult {
        if (settings.daysBefore !in ReminderSettings.DAYS_BEFORE_RANGE) return UpdateReminderSettingsResult.OutOfRange

        repository.update(settings)
        return UpdateReminderSettingsResult.Saved
    }
}
