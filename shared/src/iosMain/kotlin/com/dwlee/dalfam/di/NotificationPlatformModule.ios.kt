package com.dwlee.dalfam.di

import com.dwlee.dalfam.notification.ReminderScheduler
import com.dwlee.dalfam.notification.UserNotificationReminderScheduler
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton

/** iOS의 알림 예약(UNUserNotificationCenter). Android 쪽과 같은 이유로 `@Configuration`. */
@Module
@Configuration
class NotificationPlatformModule {

    @Singleton
    internal fun reminderScheduler(): ReminderScheduler = UserNotificationReminderScheduler()
}
