package com.dwlee.dalfam.notification

import dalfam.shared.generated.resources.Res
import dalfam.shared.generated.resources.reminder_notification_body
import dalfam.shared.generated.resources.reminder_notification_public_body
import dalfam.shared.generated.resources.reminder_notification_title
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString

/**
 * 알림에 보일 문구. 두 플랫폼이 같은 문자열 리소스를 쓰도록 공통 코드에서 만든다.
 *
 * 문구는 **예약할 때** 만들어 함께 넘긴다. iOS는 원래 그렇게 예약하고, Android도 같게 맞추면
 * 알람이 울린 순간(리시버)에는 코루틴 없이 바로 알림만 띄우면 된다.
 * 기기 언어를 바꾼 뒤에도 앱을 한 번 열면 다시 예약되면서 새 언어로 바뀐다.
 *
 * @property publicBody 잠금 화면처럼 내용을 숨겨야 할 때 대신 보이는 문구.
 */
data class ReminderNotificationContent(
    val title: String,
    val body: String,
    val publicBody: String,
)

suspend fun reminderNotificationContent(daysBefore: Int) = ReminderNotificationContent(
    title = getString(Res.string.reminder_notification_title),
    body = getPluralString(Res.plurals.reminder_notification_body, daysBefore, daysBefore),
    publicBody = getString(Res.string.reminder_notification_public_body),
)
