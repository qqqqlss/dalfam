package com.dwlee.dalfam.navigation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BackStackActionsTest {

    @Test
    fun popIfTop_removesTheTopScreen() {
        val backStack = mutableListOf<Route>(Route.Home, Route.Calendar)

        assertTrue(backStack.popIfTop(Route.Calendar))
        assertEquals(listOf<Route>(Route.Home), backStack)
    }

    @Test
    fun popIfTop_twiceFromTheSameScreen_keepsTheStartScreen() {
        // 달력의 뒤로 버튼을 빠르게 두 번 누른 경우. 예전에는 Home까지 빠져 앱이 죽었다.
        val backStack = mutableListOf<Route>(Route.Home, Route.Calendar)

        backStack.popIfTop(Route.Calendar)
        assertFalse(backStack.popIfTop(Route.Calendar))
        assertEquals(listOf<Route>(Route.Home), backStack)
    }

    @Test
    fun popIfTop_twiceFromANestedScreen_goesBackOnlyOneScreen() {
        // 테마 색 화면에서 두 번 눌러도 설정 목록에 머문다. 홈까지 튀어 나가지 않는다.
        val backStack = mutableListOf<Route>(Route.Home, Route.Settings, Route.ThemeSettings)

        backStack.popIfTop(Route.ThemeSettings)
        backStack.popIfTop(Route.ThemeSettings)
        assertEquals(listOf<Route>(Route.Home, Route.Settings), backStack)
    }

    @Test
    fun popIfTop_neverRemovesTheStartScreen() {
        val backStack = mutableListOf<Route>(Route.Home)

        assertFalse(backStack.popIfTop(Route.Home))
        assertEquals(listOf<Route>(Route.Home), backStack)
    }

    @Test
    fun pushIfTop_addsTheNextScreen() {
        val backStack = mutableListOf<Route>(Route.Home)

        assertTrue(backStack.pushIfTop(Route.Home, Route.Calendar))
        assertEquals(listOf<Route>(Route.Home, Route.Calendar), backStack)
    }

    @Test
    fun pushIfTop_twiceFromTheSameScreen_addsItOnce() {
        // "다른 날 기록"을 빠르게 두 번 눌러도 달력은 하나만 쌓인다.
        val backStack = mutableListOf<Route>(Route.Home)

        backStack.pushIfTop(Route.Home, Route.Calendar)
        assertFalse(backStack.pushIfTop(Route.Home, Route.Calendar))
        assertEquals(listOf<Route>(Route.Home, Route.Calendar), backStack)
    }
}
