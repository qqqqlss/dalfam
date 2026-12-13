package com.dwlee.dalfam.notification

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable

/**
 * 알림 권한 상태. 권한은 플랫폼마다 묻는 방법이 달라 화면(Compose)에서 플랫폼 코드로 처리한다.
 * ViewModel은 권한을 모르고, 화면이 결과만 행동으로 넘긴다.
 */
@Stable
interface NotificationPermissionState {
    /** 지금 알림을 띄울 수 있는지. 화면이 다시 보일 때마다 새로 확인한다(사용자가 설정에서 바꿨을 수 있다). */
    val isGranted: Boolean

    /** 권한을 요청한다. 이미 허용돼 있으면 바로 `onResult(true)`. 결과는 [rememberNotificationPermissionState]의 `onResult`로 온다. */
    fun launchRequest()
}

/**
 * - Android 13 이상: `POST_NOTIFICATIONS` 런타임 권한 요청 창.
 *   그 아래 버전은 설치하면 허용돼 있고, 사용자가 설정에서 껐다면 요청 창으로는 켤 수 없어 `false`가 온다.
 * - iOS: `UNUserNotificationCenter.requestAuthorization`. 처음 한 번만 창이 뜨고, 그 뒤로는 저장된 답이 바로 온다.
 */
@Composable
expect fun rememberNotificationPermissionState(onResult: (granted: Boolean) -> Unit): NotificationPermissionState
