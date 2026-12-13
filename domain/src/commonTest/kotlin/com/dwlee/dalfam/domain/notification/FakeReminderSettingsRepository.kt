package com.dwlee.dalfam.domain.notification

import com.dwlee.dalfam.domain.notification.model.ReminderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeReminderSettingsRepository(initial: ReminderSettings = ReminderSettings()) : ReminderSettingsRepository {
    private val state = MutableStateFlow(initial)

    val settings: ReminderSettings get() = state.value

    override fun observe(): Flow<ReminderSettings> = state

    override suspend fun update(settings: ReminderSettings) {
        state.value = settings
    }
}
