package com.dwlee.dalfam.domain.notification.usecase

import com.dwlee.dalfam.domain.common.time.DateTimeProvider
import com.dwlee.dalfam.domain.cycle.CyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.PeriodRepository
import com.dwlee.dalfam.domain.notification.ReminderSettingsRepository
import com.dwlee.dalfam.domain.notification.model.PeriodReminder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * 기록·평소 주기·알림 설정 중 하나라도 바뀌면 예약할 알림을 다시 계산해 흘려보낸다.
 *
 * 시간이 흐르는 것만으로는 다시 계산하지 않는다. 그럴 필요가 없다.
 * 한 번 예약한 알림은 그 시각에 플랫폼이 띄우고, 다음 주기의 알림은 다음 기록이 들어올 때 계산된다.
 *
 * `distinctUntilChanged`: 계산 결과가 같으면(예: 상관없는 과거 기록 수정) 다시 예약하지 않는다.
 */
class ObservePeriodReminderUseCase(
    private val periodRepository: PeriodRepository,
    private val preferencesRepository: CyclePreferencesRepository,
    private val settingsRepository: ReminderSettingsRepository,
    private val dateTimeProvider: DateTimeProvider,
    private val getPeriodReminder: GetPeriodReminderUseCase = GetPeriodReminderUseCase(),
) {
    operator fun invoke(): Flow<PeriodReminder?> =
        combine(
            periodRepository.observePeriods(),
            preferencesRepository.observe(),
            settingsRepository.observe(),
        ) { periods, preferences, settings ->
            getPeriodReminder(periods, preferences, settings, dateTimeProvider.now())
        }.distinctUntilChanged()
}
