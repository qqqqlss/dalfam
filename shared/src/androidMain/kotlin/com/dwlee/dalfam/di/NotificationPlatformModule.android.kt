package com.dwlee.dalfam.di

import android.content.Context
import com.dwlee.dalfam.notification.AlarmReminderScheduler
import com.dwlee.dalfam.notification.ReminderScheduler
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton

/**
 * Android의 알림 예약(AlarmManager).
 *
 * `@Configuration`: data의 `DataPlatformModule`처럼, 공통 코드가 플랫폼 클래스 이름을 몰라도
 * `@KoinApplication`이 찾아서 넣는다.
 */
@Module
@Configuration
class NotificationPlatformModule {

    @Singleton
    internal fun reminderScheduler(context: Context): ReminderScheduler = AlarmReminderScheduler(context)
}
