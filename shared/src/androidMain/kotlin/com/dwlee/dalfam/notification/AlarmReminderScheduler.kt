package com.dwlee.dalfam.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.dwlee.dalfam.domain.notification.model.PeriodReminder
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant

/**
 * AlarmManager로 알림을 예약한다(ADR 0009).
 *
 * `setAndAllowWhileIdle`: 정확하지 않은 알람이라 권한이 필요 없다. Doze(화면이 꺼진 채 오래 둔 상태)에서도
 * 울리지만, 시스템이 배터리를 아끼려고 다른 알람과 묶느라 최대 1시간쯤 늦출 수 있다. 정확한 알람(`setExactAndAllowWhileIdle`)은 Android 14부터
 * 권한이 기본으로 거부되고, "2일 전 오전 9시"에는 그만큼의 정확도가 필요 없다.
 *
 * `RTC_WAKEUP`: 벽시계 시각(UTC 밀리초) 기준이고, 화면이 꺼져 있으면 기기를 깨운다.
 */
internal class AlarmReminderScheduler(
    private val context: Context,
) : ReminderScheduler {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)
    private val notifier = ReminderNotifier(context)

    override suspend fun schedule(reminder: PeriodReminder) {
        val content = reminderNotificationContent(reminder.daysBefore)
        // 채널을 예약할 때 만들어 둔다. 알람이 울릴 때(리시버)는 문자열 리소스를 읽는 코루틴 없이 바로 띄우기 위해서다.
        notifier.ensureChannel()

        val triggerAtMillis = reminder.triggerAt
            .toInstant(TimeZone.currentSystemDefault())
            .toEpochMilliseconds()
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            ReminderAlarmReceiver.pendingIntent(context, content),
        )
    }

    override suspend fun cancel() {
        // 같은 Intent(같은 리시버, 같은 requestCode)로 만든 PendingIntent면 extras가 달라도 같은 예약으로 본다.
        alarmManager.cancel(ReminderAlarmReceiver.pendingIntent(context, content = null))
    }
}
