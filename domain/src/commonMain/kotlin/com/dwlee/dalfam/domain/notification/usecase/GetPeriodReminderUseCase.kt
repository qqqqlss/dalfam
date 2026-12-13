package com.dwlee.dalfam.domain.notification.usecase

import com.dwlee.dalfam.domain.cycle.model.CyclePreferences
import com.dwlee.dalfam.domain.cycle.model.Period
import com.dwlee.dalfam.domain.cycle.usecase.GetCycleStatusUseCase
import com.dwlee.dalfam.domain.notification.model.PeriodReminder
import com.dwlee.dalfam.domain.notification.model.ReminderSettings
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.atTime
import kotlinx.datetime.minus

/**
 * 지금 예약해 둘 알림을 계산한다. 순수 함수라 시각만 바꿔 가며 테스트할 수 있다.
 *
 * 알림 날짜 = 다음 예정일 − [ReminderSettings.daysBefore], 시각 = [ReminderSettings.REMINDER_TIME].
 *
 * @return 예약할 것이 없으면 null.
 *   - 알림이 꺼져 있다.
 *   - 기록이 없어 예정일을 모른다.
 *   - 알림 시각이 이미 지났다. 이번 주기의 알림은 이미 보냈거나 보낼 때를 놓쳤다는 뜻이다.
 *     다음 생리를 기록하면 다음 주기의 알림이 다시 계산된다.
 */
class GetPeriodReminderUseCase(
    private val getCycleStatus: GetCycleStatusUseCase = GetCycleStatusUseCase(),
) {
    operator fun invoke(
        periods: List<Period>,
        preferences: CyclePreferences,
        settings: ReminderSettings,
        now: LocalDateTime,
    ): PeriodReminder? {
        if (!settings.isEnabled) return null

        val nextPeriodStart = getCycleStatus(periods, now.date, preferences)
            ?.prediction
            ?.nextPeriodStart
            ?: return null

        val triggerAt = nextPeriodStart
            .minus(settings.daysBefore, DateTimeUnit.DAY)
            .atTime(ReminderSettings.REMINDER_TIME)

        // 같은 시각도 지난 것으로 본다. 울린 직후 다시 계산해도 같은 알림을 또 예약하지 않게.
        if (triggerAt <= now) return null

        return PeriodReminder(triggerAt = triggerAt, daysBefore = settings.daysBefore)
    }
}
