# Navigation 3

[공부 노트 목차](../README.md)

## 확인 질문

- Navigation 3에서 백스택은 누가 갖고 있고, 그래서 무엇이 좋은가?
- `NavKey`에 `@Serializable`이 필요한 이유는?
- 화면 이동을 ViewModel이 아니라 `App()`이 하는 이유는?

## 한눈에

- **백스택은 내가 가진 리스트이고, 화면은 그 리스트를 그린 결과입니다.**
- 이동은 리스트에 넣기, 뒤로는 리스트에서 빼기입니다.
- 화면 이동은 ViewModel이 아니라 `App()`이 합니다.
- 실무에서는 Fragment + XML, Navigation 2.x, Navigation 3를 모두 만납니다.

> 2026-11-29 기준 `navigation3-ui` 1.2.0, `lifecycle-viewmodel-navigation3` 2.11.0

## 본문

### 1. 기본 모양

"상태가 UI를 결정한다"는 Compose의 생각을 화면 이동에도 적용한 것입니다.

```kotlin
val backStack = rememberNavBackStack(routeSavedStateConfiguration, Route.Home)

NavDisplay(
    backStack = backStack,
    entryProvider = entryProvider {
        entry<Route.Home> { key -> HomeScreen(onOpenHistory = { backStack.pushIfTop(key, Route.History) }) }
        entry<Route.History> { key -> HistoryScreen(onBack = { backStack.popIfTop(key) }) }
    },
)
```

- **그래프가 없습니다.** XML과 2.x는 어떤 화면이 있고 어디로 갈 수 있는지 먼저 선언합니다. 여기서는 `entryProvider`가 "이 키가 오면 이 화면"만 정합니다.
- **`pushIfTop`·`popIfTop`은 달팸이 만든 함수입니다.** 지금 맨 위에 있는 화면이 시켰을 때만 리스트를 바꿉니다. 버튼을 빠르게 두 번 눌러 백스택이 비면 앱이 죽기 때문입니다(`BackStackActions.kt`).

### 2. 세 방식 비교

| 하고 싶은 것 | Fragment + XML (올드) | Navigation Compose 2.x | **Navigation 3** |
|---|---|---|---|
| 화면 정의 | `nav_graph.xml`의 `<fragment>` | `composable<Home> { }` | `data object Home : Route` |
| 화면 그리기 | `NavHostFragment` | `NavHost(...)` | `NavDisplay(...)` |
| 이동 | `navigate(R.id.action_...)` | `navigate(History)` | 리스트에 `add` |
| 뒤로 | `popBackStack()` | `popBackStack()` | 리스트에서 빼기 |
| 인자 전달 | Safe Args가 `Directions` 생성 | `toRoute<Detail>()` | 키에 담아 그대로 꺼냄 |
| 백스택 주인 | `NavController` (안 보임) | `NavController` (읽기만) | **내 코드** |
| ViewModel 범위 | Fragment | `NavBackStackEntry` | 백스택 항목 |
| KMP | 불가 | JetBrains 포크로 가능 | 공식 지원 |

- 2.x의 타입으로 된 화면 정의(`@Serializable`)는 2.8부터입니다.
- Navigation 3의 인자 전달은 `data class Detail(val id: Long)`을 키로 쓰고 `entry<Detail> { key -> key.id }`로 꺼냅니다.
- KMP 공식 지원은 Compose Multiplatform 1.10부터입니다.

### 3. 백스택을 직접 가지면 좋은 점

- **원하는 대로 바꿉니다.** "홈까지 다 비우기"는 `backStack.removeAll { it != Route.Home }`입니다. 2.x의 `popUpTo(...) { inclusive = true }`를 외울 필요가 없습니다.
- **테스트가 쉽습니다.** 리스트라서 `NavController` 없이 "누르면 끝이 `History`가 된다"를 검사할 수 있습니다.
- **넓은 화면에 맞추기 좋습니다.** 태블릿에서 목록과 상세를 함께 그릴 수 있습니다(Scene, 달팸에서는 아직 안 씀).

### 4. 키는 왜 `@Serializable`인가

키는 화면 이름이자 인자 묶음입니다. 앱이 백그라운드에서 죽었다 살아날 때 백스택을 되살리려면 키를 저장해야 해서 직렬화가 필요합니다.

**iOS에서는 직렬화기를 직접 알려 줘야 합니다.** Android(JVM)는 리플렉션으로 `NavKey`의 실제 타입을 찾지만, iOS(Kotlin/Native)에는 리플렉션이 없습니다.

```kotlin
polymorphic(NavKey::class) {
    subclassesOfSealed<Route>()   // Route의 하위 화면을 모두 등록
}
```

`Route`가 `sealed`라서 화면을 추가해도 따로 등록할 필요가 없습니다(`Route.kt`).

### 5. 화면마다 붙는 부가 기능 (데코레이터)

| 데코레이터 | 하는 일 | 없으면 |
|---|---|---|
| `rememberSaveableStateHolderNavEntryDecorator()` | `rememberSaveable` 값(스크롤 위치 등)을 화면별로 저장 | 다녀오면 스크롤이 처음으로 돌아감 |
| `rememberViewModelStoreNavEntryDecorator()` | ViewModel 저장소를 화면별로 둠 | 화면을 닫아도 `HistoryViewModel`이 살아 있음 |

두 번째가 없으면 `koinViewModel()`이 Activity 범위의 ViewModel을 돌려주기 때문입니다.

### 6. 화면 이동은 `App()`이 한다

백스택은 `App()`이 갖고, 화면에는 `onOpenHistory`·`onBack` 같은 람다만 내려줍니다.

1. 버튼을 누르면 `HomeAction.OpenHistory`가 들어옵니다.
2. `HomeScreen`이 이것만 가로채서 람다를 부릅니다.
3. 나머지 행동은 ViewModel로 보냅니다.

ViewModel이 백스택을 알면 테스트하기 어렵고 화면 구조에 묶입니다. "저장에 성공하면 뒤로"처럼 결과에 따라 이동할 때는, ViewModel이 `UiState`에 "저장됨"만 표시하고 화면이 보고 `onBack()`을 부릅니다.

ADR 0007의 "화면 이동도 가능하면 상태로"와도 맞습니다. 백스택 리스트 자체가 상태이기 때문입니다.

### 7. 호환성과 실무에서의 위치

| 항목 | 내용 |
|---|---|
| 상태 | Android는 2025-11 정식(1.0). KMP는 JetBrains 아티팩트(`org.jetbrains.androidx.navigation3`) |
| 버전 맞추기 | Navigation 3·lifecycle 버전이 Compose Multiplatform과 짝. 달팸: CMP 1.12.2 + Nav3 1.2.0 + lifecycle 2.11.0 |
| 전제 | **Compose 전용.** 기존 View 앱은 그 부분을 Compose로 옮겨야 함 |
| 약한 부분 | 나온 지 1년 정도라 자료가 적음. 딥링크는 링크를 직접 해석해 리스트를 만듦(공식 레시피 참고) |

**그냥 트렌드인가?**

- **Compose**는 이미 기본값입니다. Google이 새 UI를 Compose로 만들라고 권하고, Navigation 3와 Material 3 Adaptive 같은 새 기능도 Compose에 먼저 나옵니다.
- **Navigation 3**는 새 Compose 프로젝트의 표준이 되어 가는 중입니다.
- **Navigation 2.x**는 계속 유지보수됩니다. 이미 쓰는 앱이 급히 옮길 이유는 없습니다.

실무에는 2.x와 Fragment + XML이 많이 남아 있어서 **셋 다 읽을 줄 알아야** 합니다.
