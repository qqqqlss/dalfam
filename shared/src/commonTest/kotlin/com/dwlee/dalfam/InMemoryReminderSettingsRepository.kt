package com.dwlee.dalfam

import com.dwlee.dalfam.domain.notification.ReminderSettingsRepository
import com.dwlee.dalfam.domain.notification.model.ReminderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** 테스트용 메모리 알림 설정 저장소. */
class InMemoryReminderSettingsRepository(initial: ReminderSettings = ReminderSettings()) : ReminderSettingsRepository {
    private val state = MutableStateFlow(initial)

    val settings: ReminderSettings get() = state.value

    override fun observe(): Flow<ReminderSettings> = state

    override suspend fun update(settings: ReminderSettings) {
        state.value = settings
    }
}
