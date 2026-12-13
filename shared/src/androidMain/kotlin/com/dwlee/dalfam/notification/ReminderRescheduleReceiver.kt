package com.dwlee.dalfam.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * 재부팅·앱 업데이트·시각 변경 뒤에 알림을 다시 예약한다.
 *
 * 리시버가 깨어날 때 앱 프로세스가 새로 뜨면 `Application.onCreate`(Koin 시작 + 동기화 시작)가 먼저 실행된다.
 * 그것만으로도 다시 예약되지만, `onReceive`가 끝나면 시스템이 프로세스를 곧 정리할 수 있다.
 * 그래서 `goAsync()`로 "아직 일하는 중"이라고 알리고, 예약을 마친 뒤 `finish()`한다.
 *
 * `KoinComponent`: 리시버는 시스템이 만들어서 생성자로 주입할 수 없다. 대신 Koin에서 꺼내 쓴다.
 * (Hilt라면 `@AndroidEntryPoint`를 붙이는 자리다.)
 */
class ReminderRescheduleReceiver : BroadcastReceiver(), KoinComponent {

    private val sync: PeriodReminderSync by inject()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in HANDLED_ACTIONS) return

        val pendingResult = goAsync()
        sync.syncOnce(onFinished = pendingResult::finish)
    }

    private companion object {
        val HANDLED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
        )
    }
}
