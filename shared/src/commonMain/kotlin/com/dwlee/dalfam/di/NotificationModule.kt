package com.dwlee.dalfam.di

import com.dwlee.dalfam.domain.notification.usecase.ObservePeriodReminderUseCase
import com.dwlee.dalfam.notification.PeriodReminderSync
import com.dwlee.dalfam.notification.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.annotation.Module
import org.koin.core.annotation.Qualifier
import org.koin.core.annotation.Singleton

/** 앱 프로세스가 살아 있는 동안 이어지는 작업용 scope의 이름표. `IoDispatcher`와 같은 방식이다. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

/**
 * 예정일 알림 등록.
 *
 * [ReminderScheduler]는 플랫폼마다 다르므로 여기 없다. androidMain / iosMain의 `NotificationPlatformModule`
 * (`@Configuration`)이 넣는다. `DataPlatformModule`과 같은 방식이다.
 */
@Module
class NotificationModule {

    // SupervisorJob: 작업 하나가 실패해도 scope 전체가 멈추지 않는다.
    // Default: 계산과 예약 요청뿐이라 IO가 필요 없다. DB 읽기는 data 계층이 IO로 옮긴다.
    @Singleton
    @ApplicationScope
    fun applicationScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Singleton
    fun periodReminderSync(
        observePeriodReminder: ObservePeriodReminderUseCase,
        scheduler: ReminderScheduler,
        @ApplicationScope scope: CoroutineScope,
    ) = PeriodReminderSync(observePeriodReminder = observePeriodReminder, scheduler = scheduler, scope = scope)
}
