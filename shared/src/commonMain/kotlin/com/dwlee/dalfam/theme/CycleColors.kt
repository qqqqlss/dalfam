package com.dwlee.dalfam.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * 주기에서 뜻을 가진 색. **테마 색을 바꿔도 그대로다**(ADR 0016).
 *
 * - 빨강 계열 = 생리, 청록 계열 = 배란·가임기. 진한 색은 하루(시작일·배란 예상), 옅은 색은 기간이다.
 * - 빨강과 청록은 적록 색각 이상이 있어도 구분되는 짝이다. 초록을 쓰지 않은 이유다.
 * - 바뀌는 것은 라이트·다크뿐이다.
 *
 * `on`으로 시작하는 색은 그 색 위에 얹는 글자 색이다(Material 3의 이름 규칙과 같다).
 *
 * @property predictedPeriod 생리 예정일의 점선과 숫자 색. 칠하지 않으므로 화면 배경 위에서 읽혀야 한다.
 */
@Immutable
data class CycleColors(
    val periodStart: Color,
    val onPeriodStart: Color,
    val period: Color,
    val onPeriod: Color,
    val predictedPeriod: Color,
    val ovulation: Color,
    val onOvulation: Color,
    val fertile: Color,
    val onFertile: Color,
)

internal val LightCycleColors = CycleColors(
    periodStart = Color(0xFFD32239),
    onPeriodStart = Color(0xFFFFFFFF),
    period = Color(0xFFFEBFBB),
    onPeriod = Color(0xFF660515),
    predictedPeriod = Color(0xFFCC1935),
    ovulation = Color(0xFF01677F),
    onOvulation = Color(0xFFFFFFFF),
    fertile = Color(0xFFAADFF4),
    onFertile = Color(0xFF02313D),
)

internal val DarkCycleColors = CycleColors(
    periodStart = Color(0xFFFF928D),
    onPeriodStart = Color(0xFF450C0F),
    period = Color(0xFF8D3032),
    onPeriod = Color(0xFFFEE6E3),
    predictedPeriod = Color(0xFFFFA39E),
    ovulation = Color(0xFF73CDEC),
    onOvulation = Color(0xFF002833),
    fertile = Color(0xFF045266),
    onFertile = Color(0xFFCEEDFA),
)
