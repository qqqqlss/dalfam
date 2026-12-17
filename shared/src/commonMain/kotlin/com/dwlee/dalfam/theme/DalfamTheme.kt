package com.dwlee.dalfam.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.dwlee.dalfam.domain.theme.model.ThemeColor

/**
 * 앱 전체 테마. `MaterialTheme`에 색 두 묶음을 채워 넣는다.
 *
 * | 묶음 | 꺼내는 법 | 테마 색을 바꾸면 |
 * |---|---|---|
 * | 분위기 색 | `MaterialTheme.colorScheme` | 함께 바뀐다 |
 * | 주기의 뜻을 가진 색 | `DalfamTheme.cycleColors` | 그대로다 |
 *
 * 화면 코드에서는 `Color(0xFF…)`를 직접 쓰지 않고 둘 중 하나에서 꺼낸다.
 *
 * @param darkTheme 기기의 다크 모드 설정을 따른다.
 */
@Composable
fun DalfamTheme(
    themeColor: ThemeColor = ThemeColor.DEFAULT,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    // MaterialTheme이 colorScheme을 내려 주는 방식과 같다. 아래 어느 화면에서든 파라미터 없이 꺼낼 수 있다.
    CompositionLocalProvider(LocalCycleColors provides if (darkTheme) DarkCycleColors else LightCycleColors) {
        MaterialTheme(colorScheme = themeColor.colorScheme(darkTheme), content = content)
    }
}

/** 테마 값을 꺼내는 입구. 함수 `MaterialTheme`과 객체 `MaterialTheme`이 같은 이름인 것을 따랐다. */
object DalfamTheme {
    val cycleColors: CycleColors
        @Composable
        @ReadOnlyComposable
        get() = LocalCycleColors.current
}

// static: 값이 바뀌면 아래 전체를 다시 그린다. 라이트·다크 전환 때만 바뀌므로 읽는 쪽을 일일이 추적하지 않는 편이 가볍다.
private val LocalCycleColors = staticCompositionLocalOf { LightCycleColors }
