package com.dwlee.dalfam.notification

import com.dwlee.dalfam.domain.notification.model.PeriodReminder
import com.dwlee.dalfam.domain.notification.usecase.ObservePeriodReminderUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * 계산한 알림(domain)과 플랫폼 예약([ReminderScheduler])을 잇는다.
 *
 * 화면과 상관없이 앱 프로세스가 살아 있는 동안 동작하므로 ViewModel이 아니라 앱 범위 객체다.
 * 그래서 `viewModelScope` 대신 앱 범위 [scope]를 주입받는다(`GlobalScope`는 쓰지 않는다, ADR 0007).
 *
 * - [start]: 앱이 켜질 때 한 번. 기록·설정이 바뀔 때마다 다시 예약한다.
 * - [syncOnce]: Android 재부팅 리시버처럼 "한 번 다시 예약하고 끝났다고 알려야" 하는 곳에서 쓴다.
 */
class PeriodReminderSync(
    private val observePeriodReminder: ObservePeriodReminderUseCase,
    private val scheduler: ReminderScheduler,
    private val scope: CoroutineScope,
) {
    private var job: Job? = null

    fun start() {
        if (job?.isActive == true) return
        // collectLatest: 예약하는 도중에 새 값이 오면 하던 예약은 취소하고 새 값으로 다시 한다.
        job = scope.launch { observePeriodReminder().collectLatest(::apply) }
    }

    fun syncOnce(onFinished: () -> Unit = {}): Job = scope.launch {
        try {
            apply(observePeriodReminder().first())
        } finally {
            onFinished()
        }
    }

    private suspend fun apply(reminder: PeriodReminder?) {
        if (reminder == null) scheduler.cancel() else scheduler.schedule(reminder)
    }
}
