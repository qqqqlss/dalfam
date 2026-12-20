package com.dwlee.dalfam.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

/**
 * 앱의 화면 목록. Navigation 3에서는 "화면 = 키(key)"이고, 백스택은 이 키들의 리스트다.
 *
 * - Navigation XML의 `<fragment android:id="@+id/home">`, Navigation Compose 2.x의
 *   `composable<Home>`에 해당한다. 다만 Navigation 3에서는 그래프를 따로 선언하지 않는다.
 *   어떤 키를 어떤 화면으로 그릴지는 App의 `entryProvider`가 정한다.
 * - 인자가 필요한 화면은 `data class Detail(val id: Long)`처럼 값을 키에 담는다.
 *   Safe Args나 문자열 경로("detail/{id}") 없이 타입으로 전달된다.
 * - `sealed`라서 화면을 추가하면 아래 [routeSavedStateConfiguration]에 자동으로 등록된다.
 */
@Serializable
sealed interface Route : NavKey {
    @Serializable
    data object Home : Route

    /** 지난 기록. 달력과 목록으로 조회만 한다. */
    @Serializable
    data object History : Route

    /** 다른 날 기록. 달력에서 시작일을 기록하고 지운다. */
    @Serializable
    data object Calendar : Route

    /** 여성 건강 상식 Q&A. */
    @Serializable
    data object Qa : Route

    /** 설정 목록. 아래 설정 화면들로 간다. */
    @Serializable
    data object Settings : Route

    @Serializable
    data object CycleSettings : Route

    /** 예정일 알림 설정. */
    @Serializable
    data object ReminderSettings : Route

    /** 테마 색 고르기. */
    @Serializable
    data object ThemeSettings : Route

    /** AI 상태 요약. 동의 화면도 이 안에서 보여 준다. */
    @Serializable
    data object AiStatus : Route
}

/**
 * 백스택 저장·복원 설정(프로세스가 죽었다 살아날 때 백스택을 되살리는 데 쓴다).
 *
 * Android만 있다면 `rememberNavBackStack(Route.Home)`만으로 된다. JVM은 리플렉션으로
 * 직렬화기를 찾기 때문이다. iOS(Kotlin/Native)는 리플렉션이 없어서, "NavKey 자리에 올 수 있는
 * 타입"을 직접 알려 줘야 한다(다형성 직렬화 등록). `subclassesOfSealed`가 [Route]의 하위 타입을
 * 모두 등록해 준다.
 *
 * `subclassesOfSealed`는 kotlinx-serialization의 실험적 API라 opt-in이 필요하다. 라이브러리 자체는
 * 정식 버전이고, Compose Multiplatform 공식 문서도 Navigation 3 예제에서 이 방법을 쓴다.
 * 대신 `subclass(Route.Home::class, Route.Home.serializer())`를 화면마다 적는 정식 API도 있지만,
 * 화면을 추가하고 등록을 빠뜨리면 Android에서는 멀쩡하고 iOS에서만 앱이 죽는다. 그 위험이 더 커서 이쪽을 골랐다.
 */
@OptIn(ExperimentalSerializationApi::class)
val routeSavedStateConfiguration = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclassesOfSealed<Route>()
        }
    }
}
