package com.dwlee.dalfam.notification

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect

@Composable
actual fun rememberNotificationPermissionState(onResult: (granted: Boolean) -> Unit): NotificationPermissionState {
    val context = LocalContext.current
    val currentOnResult by rememberUpdatedState(onResult)
    var granted by remember { mutableStateOf(context.areNotificationsAllowed()) }

    // 설정 앱에 다녀오면 값이 바뀌었을 수 있어 화면이 다시 보일 때마다 확인한다.
    LifecycleResumeEffect(Unit) {
        granted = context.areNotificationsAllowed()
        onPauseOrDispose { }
    }

    // ActivityResult API: 요청 창을 띄우고 결과를 콜백으로 받는다. 화면이 회전해도 결과가 이 콜백으로 돌아온다.
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { result ->
        granted = context.areNotificationsAllowed()
        currentOnResult(result && granted)
    }

    return remember(granted, launcher) {
        object : NotificationPermissionState {
            override val isGranted: Boolean = granted

            override fun launchRequest() {
                when {
                    granted -> currentOnResult(true)
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    // Android 12 이하에서 꺼져 있으면 사용자가 설정에서 끈 것이다. 요청 창으로는 켤 수 없다.
                    else -> currentOnResult(false)
                }
            }
        }
    }
}

/** Android 13+에서는 권한을 받기 전까지 false다. 그 아래에서는 사용자가 설정에서 끈 경우만 false. */
private fun Context.areNotificationsAllowed(): Boolean = NotificationManagerCompat.from(this).areNotificationsEnabled()
