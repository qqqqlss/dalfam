package com.dwlee.dalfam.domain.notification.usecase

import com.dwlee.dalfam.domain.notification.ReminderSettingsRepository
import com.dwlee.dalfam.domain.notification.model.ReminderSettings
import kotlinx.coroutines.flow.Flow

/** 예정일 알림 설정을 지켜본다. ViewModel이 Repository를 직접 쓰지 않도록 둔 단순 조회 UseCase(ADR 0006). */
class ObserveReminderSettingsUseCase(
    private val repository: ReminderSettingsRepository,
) {
    operator fun invoke(): Flow<ReminderSettings> = repository.observe()
}
