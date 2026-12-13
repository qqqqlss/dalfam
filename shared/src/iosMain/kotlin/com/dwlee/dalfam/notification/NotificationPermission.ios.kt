package com.dwlee.dalfam.notification

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.launch
import platform.UserNotifications.UNAuthorizationOptionAlert
import platform.UserNotifications.UNAuthorizationOptionSound
import platform.UserNotifications.UNAuthorizationStatusAuthorized
import platform.UserNotifications.UNAuthorizationStatusProvisional
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Composable
actual fun rememberNotificationPermissionState(onResult: (granted: Boolean) -> Unit): NotificationPermissionState {
    val currentOnResult by rememberUpdatedState(onResult)
    val scope = rememberCoroutineScope()
    // iOS는 권한을 콜백으로만 알려 줘서 처음 값을 바로 알 수 없다. 확인하기 전에는 허용된 것으로 두어
    // 화면이 열리자마자 경고가 깜빡이지 않게 한다. 요청은 이 값과 상관없이 늘 시스템에 묻는다.
    var granted by remember { mutableStateOf(true) }

    LifecycleResumeEffect(Unit) {
        val job = scope.launch { granted = isAuthorized() }
        onPauseOrDispose { job.cancel() }
    }

    return remember(granted) {
        object : NotificationPermissionState {
            override val isGranted: Boolean = granted

            override fun launchRequest() {
                scope.launch {
                    val result = requestAuthorization()
                    granted = result
                    currentOnResult(result)
                }
            }
        }
    }
}

private val center: UNUserNotificationCenter get() = UNUserNotificationCenter.currentNotificationCenter()

/**
 * 콜백 API를 suspend 함수로 바꾼다. 콜백은 다른 스레드에서 오지만, 이어지는 코드는
 * 이 코루틴이 돌던 곳(Compose의 메인 스레드)으로 돌아와 실행된다.
 */
private suspend fun isAuthorized(): Boolean = suspendCoroutine { continuation ->
    center.getNotificationSettingsWithCompletionHandler { settings ->
        val status = settings?.authorizationStatus
        continuation.resume(status == UNAuthorizationStatusAuthorized || status == UNAuthorizationStatusProvisional)
    }
}

/** 처음 한 번만 시스템 창이 뜬다. 이미 답했으면 저장된 답이 바로 온다. */
private suspend fun requestAuthorization(): Boolean = suspendCoroutine { continuation ->
    center.requestAuthorizationWithOptions(UNAuthorizationOptionAlert or UNAuthorizationOptionSound) { granted, _ ->
        continuation.resume(granted)
    }
}
