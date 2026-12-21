package com.dwlee.dalfam

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.dwlee.dalfam.aistatus.AiStatusScreen
import com.dwlee.dalfam.calendar.CalendarScreen
import com.dwlee.dalfam.cyclesettings.CycleSettingsScreen
import com.dwlee.dalfam.history.HistoryScreen
import com.dwlee.dalfam.home.HomeScreen
import com.dwlee.dalfam.login.AppSessionViewModel
import com.dwlee.dalfam.login.LoginScreen
import com.dwlee.dalfam.navigation.Route
import com.dwlee.dalfam.navigation.popIfTop
import com.dwlee.dalfam.navigation.pushIfTop
import com.dwlee.dalfam.navigation.routeSavedStateConfiguration
import com.dwlee.dalfam.qa.QaScreen
import com.dwlee.dalfam.remindersettings.ReminderSettingsScreen
import com.dwlee.dalfam.settings.SettingsScreen
import com.dwlee.dalfam.theme.AppThemeViewModel
import com.dwlee.dalfam.theme.DalfamTheme
import com.dwlee.dalfam.themesettings.ThemeSettingsScreen
import org.koin.compose.viewmodel.koinViewModel

/**
 * Android·iOS 공통 최상위 화면. 화면 이동(Navigation 3)을 여기서 한다.
 *
 * Koin은 각 플랫폼의 앱 시작점(DalfamApp, iOSApp)에서 이미 시작돼 있어야 한다.
 * 그래서 Koin이 없는 미리보기에서는 이 함수 대신 HomeContent를 직접 그린다.
 *
 * Navigation 3의 핵심: **백스택은 내가 가진 리스트다.**
 * - 화면 이동 = 리스트에 키 추가, 뒤로 = 마지막 키 빼기. 여기서는 빠른 두 번 탭을 막으려고
 *   [pushIfTop]·[popIfTop]으로 "맨 위 화면이 시킨 것"만 반영한다.
 * - [NavDisplay]는 리스트의 마지막 키를 화면으로 그릴 뿐이다. 리스트가 바뀌면 화면이 바뀐다.
 * - Navigation Compose 2.x의 `navController.navigate()`처럼 라이브러리 안에 숨은 백스택이 없다.
 *
 * 테마 색도 여기서 지켜본다. 고른 색이 바뀌면 열려 있는 화면까지 한꺼번에 다시 그려진다.
 *
 * 로그인도 여기서 가른다(ADR 0018). 로그인하지 않았으면 백스택 대신 로그인 화면만 그린다.
 * 로그인 화면을 백스택에 넣지 않는 이유: 뒤로 가기로 로그인 화면에 돌아오거나, 로그인 전에 다른 화면이 쌓이면 안 된다.
 * 로그아웃하거나 서버가 토큰 갱신을 거절하면 백스택이 통째로 사라지고, 다시 로그인하면 홈부터 시작한다.
 */
@Composable
fun App(
    themeViewModel: AppThemeViewModel = koinViewModel(),
    sessionViewModel: AppSessionViewModel = koinViewModel(),
) {
    val themeState by themeViewModel.uiState.collectAsStateWithLifecycle()
    val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()
    // 저장된 색을 읽기 전(앱을 켠 직후 아주 잠깐)에는 그리지 않는다. 기본 분홍이 번쩍이는 것을 막는다(AppThemeUiState).
    val themeColor = themeState.themeColor ?: return
    // 로그인 여부도 읽은 뒤에 그린다. 로그인해 있는데 로그인 화면이 잠깐 보이는 것을 막는다.
    val isSignedIn = sessionState.isSignedIn ?: return

    DalfamTheme(themeColor = themeColor) {
        if (isSignedIn) MainNavigation() else LoginScreen()
    }
}

/** 로그인한 뒤의 화면들. */
@Composable
private fun MainNavigation() {
    // 시작 화면은 Home. 회전·프로세스 종료 후에도 리스트 내용이 복원된다.
    val backStack = rememberNavBackStack(routeSavedStateConfiguration, Route.Home)

    NavDisplay(
        backStack = backStack,
        // 시스템 뒤로가기(Android 뒤로 버튼·제스처)가 오면 부른다. 지금 맨 위 화면을 뺀다(시작 화면은 남긴다).
        onBack = { backStack.lastOrNull()?.let { backStack.popIfTop(it) } },
        // 백스택 항목(화면)마다 붙이는 부가 기능.
        entryDecorators = listOf(
            // 화면별 rememberSaveable 상태(스크롤 위치 등)를 항목마다 따로 저장한다.
            rememberSaveableStateHolderNavEntryDecorator(),
            // 화면별 ViewModel 범위. 항목이 백스택에서 빠지면 그 화면의 ViewModel도 버려진다.
            rememberViewModelStoreNavEntryDecorator(),
        ),
        // 키 → 화면. Navigation XML의 그래프, 2.x의 NavHost { composable<...> } 자리다.
        // 이동은 항상 자기 키(key)를 넘겨 "내가 맨 위일 때만" 한다. 빠른 두 번 탭을 막는다(BackStackActions.kt).
        entryProvider = entryProvider {
            entry<Route.Home> { key ->
                HomeScreen(
                    onOpenCalendar = { backStack.pushIfTop(key, Route.Calendar) },
                    onOpenHistory = { backStack.pushIfTop(key, Route.History) },
                    onOpenQa = { backStack.pushIfTop(key, Route.Qa) },
                    onOpenSettings = { backStack.pushIfTop(key, Route.Settings) },
                    onOpenAiStatus = { backStack.pushIfTop(key, Route.AiStatus) },
                )
            }
            entry<Route.History> { key ->
                HistoryScreen(
                    onBack = { backStack.popIfTop(key) },
                    onOpenCalendar = { backStack.pushIfTop(key, Route.Calendar) },
                )
            }
            entry<Route.Calendar> { key ->
                CalendarScreen(onBack = { backStack.popIfTop(key) })
            }
            entry<Route.Qa> { key ->
                QaScreen(onBack = { backStack.popIfTop(key) })
            }
            entry<Route.Settings> { key ->
                SettingsScreen(
                    onBack = { backStack.popIfTop(key) },
                    onOpenCycleSettings = { backStack.pushIfTop(key, Route.CycleSettings) },
                    onOpenReminderSettings = { backStack.pushIfTop(key, Route.ReminderSettings) },
                    onOpenThemeSettings = { backStack.pushIfTop(key, Route.ThemeSettings) },
                )
            }
            entry<Route.CycleSettings> { key ->
                CycleSettingsScreen(onBack = { backStack.popIfTop(key) })
            }
            entry<Route.ReminderSettings> { key ->
                ReminderSettingsScreen(onBack = { backStack.popIfTop(key) })
            }
            entry<Route.ThemeSettings> { key ->
                ThemeSettingsScreen(onBack = { backStack.popIfTop(key) })
            }
            entry<Route.AiStatus> { key ->
                AiStatusScreen(onBack = { backStack.popIfTop(key) })
            }
        },
    )
}
