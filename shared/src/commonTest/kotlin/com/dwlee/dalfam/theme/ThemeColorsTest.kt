package com.dwlee.dalfam.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.luminance
import com.dwlee.dalfam.domain.theme.model.ThemeColor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** 색 값을 고치다가 읽기 어려운 색이 섞이는 것을 막는다. 모든 테마 색을 라이트·다크로 검사한다. */
class ThemeColorsTest {

    @Test
    fun 글자와_배경의_대비가_충분하다() = forEachTheme { name, scheme, _ ->
        with(scheme) {
            // 앱이 실제로 겹쳐 쓰는 짝(화면 배경, 카드, 안내 카드, 대화 상자, 스낵바).
            val backgrounds = listOf(surface, surfaceContainer, surfaceContainerHigh, surfaceContainerHighest, secondaryContainer)
            backgrounds.forEach { background ->
                assertContrast("$name onSurface", onSurface, background, TEXT_CONTRAST)
                assertContrast("$name primary 글자", primary, background, TEXT_CONTRAST)
                assertContrast("$name onSurfaceVariant", onSurfaceVariant, background, TEXT_CONTRAST)
                assertContrast("$name error", error, background, TEXT_CONTRAST)
            }
            assertContrast("$name onPrimary", onPrimary, primary, TEXT_CONTRAST)
            assertContrast("$name onPrimaryContainer", onPrimaryContainer, primaryContainer, TEXT_CONTRAST)
            assertContrast("$name onSecondary", onSecondary, secondary, TEXT_CONTRAST)
            assertContrast("$name onSecondaryContainer", onSecondaryContainer, secondaryContainer, TEXT_CONTRAST)
            assertContrast("$name onTertiary", onTertiary, tertiary, TEXT_CONTRAST)
            assertContrast("$name onTertiaryContainer", onTertiaryContainer, tertiaryContainer, TEXT_CONTRAST)
            assertContrast("$name 스낵바", inverseOnSurface, inverseSurface, TEXT_CONTRAST)
            assertContrast("$name outline", outline, surface, SHAPE_CONTRAST)
        }
    }

    @Test
    fun 달력_표시_위의_숫자가_읽힌다() = forEachTheme { name, scheme, cycle ->
        with(cycle) {
            assertContrast("$name 시작일", onPeriodStart, periodStart, TEXT_CONTRAST)
            assertContrast("$name 생리 기간", onPeriod, period, TEXT_CONTRAST)
            assertContrast("$name 생리 예정", predictedPeriod, scheme.surface, TEXT_CONTRAST)
            assertContrast("$name 배란 예상", onOvulation, ovulation, TEXT_CONTRAST)
            assertContrast("$name 가임기", onFertile, fertile, TEXT_CONTRAST)
        }
    }

    @Test
    fun 달력_표시가_테마_배경에_묻히지_않고_서로_구분된다() = forEachTheme { name, scheme, cycle ->
        with(cycle) {
            val marks = mapOf("시작일" to periodStart, "생리 기간" to period, "배란 예상" to ovulation, "가임기" to fertile)
            marks.forEach { (label, color) -> assertDistinct("$name $label / 배경", color, scheme.surface) }
            marks.entries.toList().let { entries ->
                entries.forEachIndexed { i, (a, colorA) ->
                    entries.drop(i + 1).forEach { (b, colorB) -> assertDistinct("$name $a / $b", colorA, colorB) }
                }
            }
        }
    }

    @Test
    fun 테마_색끼리_구분된다() = listOf(false, true).forEach { dark ->
        val primaries = ThemeColor.entries.map { it.colorScheme(dark).primary }
        assertEquals(primaries.size, primaries.toSet().size)
    }

    private fun forEachTheme(check: (name: String, ColorScheme, CycleColors) -> Unit) {
        ThemeColor.entries.forEach { color ->
            check("$color 라이트", color.colorScheme(darkTheme = false), LightCycleColors)
            check("$color 다크", color.colorScheme(darkTheme = true), DarkCycleColors)
        }
    }

    private fun assertContrast(label: String, a: Color, b: Color, minimum: Float) {
        val ratio = contrast(a, b)
        assertTrue(ratio >= minimum, "$label: 대비 $ratio < $minimum")
    }

    /** WCAG 대비. 밝은 쪽과 어두운 쪽의 상대 휘도 비율이다(1~21). */
    private fun contrast(a: Color, b: Color): Float {
        val (la, lb) = a.luminance() to b.luminance()
        return (max(la, lb) + 0.05f) / (min(la, lb) + 0.05f)
    }

    private fun assertDistinct(label: String, a: Color, b: Color) {
        val distance = distance(a, b)
        assertTrue(distance >= DISTINCT_DISTANCE, "$label: 색 차이 $distance < $DISTINCT_DISTANCE")
    }

    /** 눈이 느끼는 색 차이(CIELAB 거리). 약 2면 겨우 알아채고, 값이 클수록 뚜렷하다. 밝기가 비슷한 두 색도 견줄 수 있다. */
    private fun distance(a: Color, b: Color): Float {
        val labA = a.convert(ColorSpaces.CieLab)
        val labB = b.convert(ColorSpaces.CieLab)
        val l = labA.red - labB.red // Lab 색 공간에서는 red·green·blue 자리에 L*·a*·b*가 들어 있다.
        val aStar = labA.green - labB.green
        val bStar = labA.blue - labB.blue
        return sqrt(l * l + aStar * aStar + bStar * bStar)
    }

    private companion object {
        const val TEXT_CONTRAST = 4.5f
        const val SHAPE_CONTRAST = 3f
        const val DISTINCT_DISTANCE = 20f
    }
}
