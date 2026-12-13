package com.dwlee.dalfam.domain.notification.usecase

import app.cash.turbine.test
import com.dwlee.dalfam.domain.common.time.DateTimeProvider
import com.dwlee.dalfam.domain.cycle.FakeCyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.FakePeriodRepository
import com.dwlee.dalfam.domain.cycle.date
import com.dwlee.dalfam.domain.cycle.model.CyclePreferences
import com.dwlee.dalfam.domain.cycle.model.Period
import com.dwlee.dalfam.domain.notification.FakeReminderSettingsRepository
import com.dwlee.dalfam.domain.notification.model.ReminderSettings
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ObservePeriodReminderUseCaseTest {
    private val periodRepository = FakePeriodRepository(
        listOf(
            Period(startDate = date("2026-01-04"), endDate = date("2026-01-06")),
            Period(startDate = date("2026-02-01")),
        ),
    )
    private val preferencesRepository = FakeCyclePreferencesRepository()
    private val settingsRepository = FakeReminderSettingsRepository()

    private val observe = ObservePeriodReminderUseCase(
        periodRepository = periodRepository,
        preferencesRepository = preferencesRepository,
        settingsRepository = settingsRepository,
        dateTimeProvider = DateTimeProvider { LocalDateTime.parse("2026-02-10T20:00") },
    )

    @Test
    fun 설정이나_기록이_바뀌면_다시_계산한다() = runTest {
        observe().test {
            assertNull(awaitItem(), "처음에는 알림이 꺼져 있다")

            settingsRepository.update(ReminderSettings(isEnabled = true, daysBefore = 2))
            assertEquals(LocalDateTime.parse("2026-02-27T09:00"), awaitItem()?.triggerAt)

            // 1월 기록을 지우면 기록이 하나뿐이라 평소 주기(기본 28일)로 계산한다. 결과가 같으면 흘려보내지 않는다.
            periodRepository.delete(periodRepository.periods.first().id)
            expectNoEvents()

            preferencesRepository.update(CyclePreferences(typicalCycleLength = 30))
            assertEquals(LocalDateTime.parse("2026-03-01T09:00"), awaitItem()?.triggerAt)

            settingsRepository.update(ReminderSettings(isEnabled = false))
            assertNull(awaitItem())
        }
    }
}
