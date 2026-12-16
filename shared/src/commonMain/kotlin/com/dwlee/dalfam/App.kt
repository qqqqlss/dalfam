package com.dwlee.dalfam

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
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
import com.dwlee.dalfam.navigation.Route
import com.dwlee.dalfam.navigation.routeSavedStateConfiguration
import com.dwlee.dalfam.qa.QaScreen
import com.dwlee.dalfam.remindersettings.ReminderSettingsScreen

/**
 * Android·iOS 공통 최상위 화면. 화면 이동(Navigation 3)을 여기서 한다.
 *
 * Koin은 각 플랫폼의 앱 시작점(DalfamApp, iOSApp)에서 이미 시작돼 있어야 한다.
 * 그래서 Koin이 없는 미리보기에서는 이 함수 대신 HomeContent를 직접 그린다.
 *
 * Navigation 3의 핵심: **백스택은 내가 가진 리스트다.**
 * - 화면 이동 = `backStack.add(Route.History)`, 뒤로 = `backStack.removeLastOrNull()`.
 * - [NavDisplay]는 리스트의 마지막 키를 화면으로 그릴 뿐이다. 리스트가 바뀌면 화면이 바뀐다.
 * - Navigation Compose 2.x의 `navController.navigate()`처럼 라이브러리 안에 숨은 백스택이 없다.
 */
@Composable
fun App() {
    MaterialTheme {
        // 시작 화면은 Home. 회전·프로세스 종료 후에도 리스트 내용이 복원된다.
        val backStack = rememberNavBackStack(routeSavedStateConfiguration, Route.Home)

        NavDisplay(
            backStack = backStack,
            // 시스템 뒤로가기(Android 뒤로 버튼·제스처)가 오면 부른다.
            onBack = { backStack.removeLastOrNull() },
            // 백스택 항목(화면)마다 붙이는 부가 기능.
            entryDecorators = listOf(
                // 화면별 rememberSaveable 상태(스크롤 위치 등)를 항목마다 따로 저장한다.
                rememberSaveableStateHolderNavEntryDecorator(),
                // 화면별 ViewModel 범위. 항목이 백스택에서 빠지면 그 화면의 ViewModel도 버려진다.
                rememberViewModelStoreNavEntryDecorator(),
            ),
            // 키 → 화면. Navigation XML의 그래프, 2.x의 NavHost { composable<...> } 자리다.
            entryProvider = entryProvider {
                entry<Route.Home> {
                    HomeScreen(
                        onOpenCalendar = { backStack.add(Route.Calendar) },
                        onOpenHistory = { backStack.add(Route.History) },
                        onOpenQa = { backStack.add(Route.Qa) },
                        onOpenCycleSettings = { backStack.add(Route.CycleSettings) },
                        onOpenReminderSettings = { backStack.add(Route.ReminderSettings) },
                        onOpenAiStatus = { backStack.add(Route.AiStatus) },
                    )
                }
                entry<Route.History> {
                    HistoryScreen(onBack = { backStack.removeLastOrNull() })
                }
                entry<Route.Calendar> {
                    CalendarScreen(onBack = { backStack.removeLastOrNull() })
                }
                entry<Route.Qa> {
                    QaScreen(onBack = { backStack.removeLastOrNull() })
                }
                entry<Route.CycleSettings> {
                    CycleSettingsScreen(onBack = { backStack.removeLastOrNull() })
                }
                entry<Route.ReminderSettings> {
                    ReminderSettingsScreen(onBack = { backStack.removeLastOrNull() })
                }
                entry<Route.AiStatus> {
                    AiStatusScreen(onBack = { backStack.removeLastOrNull() })
                }
            },
        )
    }
}
