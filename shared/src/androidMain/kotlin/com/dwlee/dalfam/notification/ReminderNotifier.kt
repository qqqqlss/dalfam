package com.dwlee.dalfam.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.dwlee.dalfam.shared.R
import dalfam.shared.generated.resources.Res
import dalfam.shared.generated.resources.reminder_channel_name
import org.jetbrains.compose.resources.getString

/**
 * 알림 채널을 만들고 예정일 알림을 띄운다.
 *
 * 채널(Android 8+): 사용자가 시스템 설정에서 "예정일 알림"만 따로 끄거나 소리를 바꿀 수 있는 단위.
 * minSdk가 26이라 버전 분기 없이 늘 만든다(ADR 0001).
 */
internal class ReminderNotifier(private val context: Context) {

    private val notificationManager = NotificationManagerCompat.from(context)

    /** 같은 ID로 다시 만들면 이름만 바뀐다(기기 언어가 바뀐 경우). 사용자가 바꾼 소리·중요도는 그대로다. */
    suspend fun ensureChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(Res.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        notificationManager.createNotificationChannel(channel)
    }

    fun show(content: ReminderNotificationContent) {
        // 사용자가 알림 권한을 거두었으면 띄우지 않는다. Android 13+에서 권한 없이 notify를 부르면 SecurityException이 난다.
        if (!notificationManager.areNotificationsEnabled()) return

        // 잠금 화면에는 이 공개용 알림이 대신 보인다(ADR 0009).
        val publicVersion = baseBuilder()
            .setContentTitle(content.title)
            .setContentText(content.publicBody)
            .build()

        val notification = baseBuilder()
            .setContentTitle(content.title)
            .setContentText(content.body)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion)
            .setContentIntent(openAppIntent())
            .setAutoCancel(true)
            .build()

        try {
            notificationManager.notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // 위에서 확인한 뒤 바로 권한이 꺼진 드문 경우. 알림 하나를 놓칠 뿐이라 앱을 멈추지 않는다.
        }
    }

    private fun baseBuilder() = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification)
        .setCategory(NotificationCompat.CATEGORY_REMINDER)

    /**
     * 알림을 누르면 앱을 연다. shared는 androidApp의 `MainActivity`를 모르므로(의존 방향이 반대)
     * 패키지의 실행 Intent를 시스템에 물어본다.
     */
    private fun openAppIntent(): PendingIntent? {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: return null
        return PendingIntent.getActivity(context, 0, launchIntent, PendingIntent.FLAG_IMMUTABLE)
    }

    private companion object {
        const val CHANNEL_ID = "period_reminder"
        const val NOTIFICATION_ID = 1
    }
}
