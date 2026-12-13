package com.dwlee.dalfam.notification

import com.dwlee.dalfam.domain.notification.model.PeriodReminder
import kotlinx.datetime.number
import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNUserNotificationCenter

/**
 * iOS 알림 예약. 날짜·시각을 정해 시스템에 맡기면 앱이 꺼져 있거나 기기를 다시 켜도 그 시각에 뜬다(ADR 0009).
 *
 * 같은 식별자([REQUEST_ID])로 다시 추가하면 이전 예약을 덮어쓴다. Android의 `FLAG_UPDATE_CURRENT`와 같은 역할이다.
 *
 * 잠금 화면 노출은 알림마다 정할 수 없고 사용자의 "미리보기 표시" 설정을 따른다.
 * 그래서 [ReminderNotificationContent.publicBody]는 쓰지 않는다. 본문 자체를 중립적으로 썼다.
 */
internal class UserNotificationReminderScheduler : ReminderScheduler {

    private val center: UNUserNotificationCenter get() = UNUserNotificationCenter.currentNotificationCenter()

    override suspend fun schedule(reminder: PeriodReminder) {
        val text = reminderNotificationContent(reminder.daysBefore)
        val content = UNMutableNotificationContent().apply {
            setTitle(text.title)
            setBody(text.body)
        }

        // 시간대를 정하지 않은 날짜 구성요소 → 기기의 현재 시간대에서 그 시각에 뜬다(여행 중에도 "현지 오전 9시").
        val triggerAt = reminder.triggerAt
        val components = NSDateComponents().apply {
            year = triggerAt.year.toLong()
            month = triggerAt.month.number.toLong()
            day = triggerAt.day.toLong()
            hour = triggerAt.hour.toLong()
            minute = triggerAt.minute.toLong()
        }
        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = false)

        val request = UNNotificationRequest.requestWithIdentifier(REQUEST_ID, content, trigger)
        center.addNotificationRequest(request, withCompletionHandler = null)
    }

    override suspend fun cancel() {
        center.removePendingNotificationRequestsWithIdentifiers(listOf(REQUEST_ID))
    }

    private companion object {
        const val REQUEST_ID = "period_reminder"
    }
}
