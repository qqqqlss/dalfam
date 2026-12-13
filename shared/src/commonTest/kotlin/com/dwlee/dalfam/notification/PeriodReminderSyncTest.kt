package com.dwlee.dalfam.notification

import com.dwlee.dalfam.InMemoryCyclePreferencesRepository
import com.dwlee.dalfam.InMemoryPeriodRepository
import com.dwlee.dalfam.InMemoryReminderSettingsRepository
import com.dwlee.dalfam.domain.common.time.DateTimeProvider
import com.dwlee.dalfam.domain.cycle.model.Period
import com.dwlee.dalfam.domain.notification.model.PeriodReminder
import com.dwlee.dalfam.domain.notification.model.ReminderSettings
import com.dwlee.dalfam.domain.notification.usecase.ObservePeriodReminderUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

/** 예약 요청을 기록만 하는 가짜. 실제 AlarmManager·UNUserNotificationCenter는 기기에서만 확인한다. */
private class RecordingScheduler : ReminderScheduler {
    val calls = mutableListOf<PeriodReminder?>()

    override suspend fun schedule(reminder: PeriodReminder) {
        calls += reminder
    }

    override suspend fun cancel() {
        calls += null
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PeriodReminderSyncTest {
    private val periodRepository = InMemoryPeriodRepository()
    private val settingsRepository = InMemoryReminderSettingsRepository()
    private val scheduler = RecordingScheduler()

    private fun createSync(scope: CoroutineScope) = PeriodReminderSync(
        observePeriodReminder = ObservePeriodReminderUseCase(
            periodRepository = periodRepository,
            preferencesRepository = InMemoryCyclePreferencesRepository(),
            settingsRepository = settingsRepository,
            dateTimeProvider = DateTimeProvider { LocalDateTime.parse("2026-02-10T20:00") },
        ),
        scheduler = scheduler,
        scope = scope,
    )

    @Test
    fun 기록과_설정이_바뀔_때마다_예약하거나_취소한다() = runTest(UnconfinedTestDispatcher()) {
        val sync = createSync(backgroundScope)
        sync.start()

        // 꺼져 있으면 취소(예약이 없어도 부를 수 있다).
        assertEquals(listOf<PeriodReminder?>(null), scheduler.calls)

        periodRepository.insert(Period(startDate = LocalDate.parse("2026-02-01")))
        settingsRepository.update(ReminderSettings(isEnabled = true, daysBefore = 2))
        // 기록 하나 → 기본 주기 28일 → 예정일 3월 1일 → 2월 27일 오전 9시.
        assertEquals(PeriodReminder(LocalDateTime.parse("2026-02-27T09:00"), daysBefore = 2), scheduler.calls.last())

        settingsRepository.update(ReminderSettings(isEnabled = false))
        assertEquals(null, scheduler.calls.last())
    }

    @Test
    fun syncOnce는_한_번_예약하고_끝났다고_알린다() = runTest(UnconfinedTestDispatcher()) {
        periodRepository.insert(Period(startDate = LocalDate.parse("2026-02-01")))
        settingsRepository.update(ReminderSettings(isEnabled = true, daysBefore = 1))
        var finished = false

        createSync(backgroundScope).syncOnce(onFinished = { finished = true }).join()

        assertEquals(listOf<PeriodReminder?>(PeriodReminder(LocalDateTime.parse("2026-02-28T09:00"), daysBefore = 1)), scheduler.calls)
        assertEquals(true, finished)
    }
}
