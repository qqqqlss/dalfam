package com.dwlee.dalfam.notification

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * 예약한 시각에 AlarmManager가 보내는 방송을 받아 알림을 띄운다.
 *
 * 문구는 예약할 때 만들어 Intent에 담아 두었다([AlarmReminderScheduler]). 그래서 여기서는 코루틴이나
 * `goAsync()` 없이 `onReceive` 안에서 바로 끝난다. 리시버는 메인 스레드에서 짧게(10초 안) 끝나야 한다.
 */
class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val content = ReminderNotificationContent(
            title = intent.getStringExtra(EXTRA_TITLE) ?: return,
            body = intent.getStringExtra(EXTRA_BODY) ?: return,
            publicBody = intent.getStringExtra(EXTRA_PUBLIC_BODY) ?: return,
        )
        ReminderNotifier(context).show(content)
    }

    companion object {
        private const val REQUEST_CODE = 0
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_BODY = "body"
        private const val EXTRA_PUBLIC_BODY = "public_body"

        /**
         * 예약과 취소에 쓰는 PendingIntent.
         *
         * - `FLAG_UPDATE_CURRENT`: 이미 있으면 extras(문구)만 새 값으로 바꾼다. 예약은 늘 하나다.
         * - `FLAG_IMMUTABLE`: 다른 앱이 이 Intent를 고쳐 쓸 수 없게 한다(Android 12+에서 필수).
         */
        internal fun pendingIntent(context: Context, content: ReminderNotificationContent?): PendingIntent {
            val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
                if (content != null) {
                    putExtra(EXTRA_TITLE, content.title)
                    putExtra(EXTRA_BODY, content.body)
                    putExtra(EXTRA_PUBLIC_BODY, content.publicBody)
                }
            }
            return PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }
    }
}
