package com.dwlee.dalfam.domain.notification.usecase

import com.dwlee.dalfam.domain.notification.FakeReminderSettingsRepository
import com.dwlee.dalfam.domain.notification.model.ReminderSettings
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class UpdateReminderSettingsUseCaseTest {
    private val repository = FakeReminderSettingsRepository()
    private val update = UpdateReminderSettingsUseCase(repository)

    @Test
    fun 범위_안의_값은_저장한다() = runTest {
        val settings = ReminderSettings(isEnabled = true, daysBefore = 3)

        assertEquals(UpdateReminderSettingsResult.Saved, update(settings))
        assertEquals(settings, repository.settings)
    }

    @Test
    fun 범위_밖의_값은_저장하지_않는다() = runTest {
        assertEquals(UpdateReminderSettingsResult.OutOfRange, update(ReminderSettings(isEnabled = true, daysBefore = 0)))
        assertEquals(UpdateReminderSettingsResult.OutOfRange, update(ReminderSettings(isEnabled = true, daysBefore = 4)))
        assertEquals(ReminderSettings(), repository.settings)
    }
}
