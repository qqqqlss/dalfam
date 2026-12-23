# Navigation 3

[공부 노트 목차](../README.md)

## 세 줄 요약 (직접 쓰기)

1. (아직 안 씀)
2. (아직 안 씀)
3. (아직 안 씀)

## 확인 질문

- Navigation 3에서 백스택은 누가 갖고 있고, 그래서 무엇이 좋은가?
- `NavKey`에 `@Serializable`이 필요한 이유는?
- 화면 이동을 ViewModel이 아니라 `App()`이 하는 이유는?

## 본문

> 2026-11-29 기준 `navigation3-ui` 1.2.0, `lifecycle-viewmodel-navigation3` 2.11.0. 달팸 화면: 홈 → 지난 기록(`Route.History`) → 뒤로.

**한 줄 요약: 백스택은 내가 가진 리스트이고, 화면은 그 리스트를 그린 결과다.** Compose의 "상태가 UI를 결정한다"를 화면 이동에도 적용한 것입니다.

### 세 방식 비교

| 하고 싶은 것 | Fragment + Navigation XML (올드) | Navigation Compose 2.x | **Navigation 3 (달팸)** |
|---|---|---|---|
| 화면 정의 | `nav_graph.xml`의 `<fragment android:id="@+id/home">` | `composable<Home> { }` (2.8부터 `@Serializable` 타입) | `@Serializable data object Home : Route` (키일 뿐, 그래프 선언 없음) |
| 화면 그리기 | `NavHostFragment` | `NavHost(navController, startDestination = Home) { ... }` | `NavDisplay(backStack, entryProvider = ...)` |
| 이동 | `findNavController().navigate(R.id.action_home_to_history)` | `navController.navigate(History)` | `backStack.add(Route.History)` |
| 뒤로 | `navController.popBackStack()` | `navController.popBackStack()` | `backStack.removeLastOrNull()` |
| 인자 전달 | Safe Args 플러그인이 `Directions` 클래스 생성 | `data class Detail(val id: Long)` + `toRoute<Detail>()` | `data class Detail(val id: Long)`을 그대로 꺼내 씀(`entry<Detail> { key -> key.id }`) |
| 백스택은 누가 갖나 | `NavController` 안 (안 보임) | `NavController` 안 (읽기 전용으로만 보임) | **내 코드** (`SnapshotStateList<NavKey>`) |
| 화면별 ViewModel 범위 | Fragment (`by viewModels()`) | `NavBackStackEntry` | 백스택 항목 (`rememberViewModelStoreNavEntryDecorator()`) |
| KMP | 불가 (Fragment는 Android 전용) | JetBrains 포크로 가능 | 공식 지원 (Compose Multiplatform 1.10부터) |

- **"그래프"가 없다**: XML과 2.x는 "어떤 화면이 있고 어디로 갈 수 있나"를 먼저 선언합니다. Navigation 3에는 그런 선언이 없습니다. `entryProvider`가 "이 키가 오면 이 화면을 그려라"만 정합니다. 어디로 갈지는 그냥 리스트에 무엇을 넣느냐입니다.
- **백스택을 직접 가지면 좋은 점**
  - 원하는 대로 바꿀 수 있습니다. "홈까지 다 비우기"는 `backStack.removeAll { it != Route.Home }`이고, 2.x의 `popUpTo(...) { inclusive = true }` 같은 옵션을 외울 필요가 없습니다.
  - 테스트가 쉽습니다. 리스트라서 `NavController` 없이 "이 버튼을 누르면 리스트 끝이 `History`가 된다"를 검사할 수 있습니다.
  - 태블릿처럼 화면이 넓을 때 백스택 끝의 두 화면(목록 + 상세)을 같이 그리는 것도 됩니다(Scene, 아직 달팸에서는 안 씀).
- **`NavKey` + `@Serializable`**: 키는 화면 이름이자 인자 묶음입니다. 앱이 백그라운드에서 죽었다 살아날 때 백스택을 복원하려면 키를 저장해야 해서 직렬화가 필요합니다.
- **iOS에서는 직렬화기를 직접 알려 줘야 한다**: Android(JVM)는 리플렉션으로 "이 `NavKey`의 실제 타입이 뭔지" 찾습니다. iOS(Kotlin/Native)에는 리플렉션이 없습니다. 그래서 `SavedStateConfiguration`에 `polymorphic(NavKey::class) { subclassesOfSealed<Route>() }`로 "NavKey 자리에 이 타입들이 올 수 있다"고 등록하고, `rememberNavBackStack(config, Route.Home)`에 넘깁니다. `Route`를 `sealed`로 만든 덕에 화면을 추가해도 등록을 따로 할 필요가 없습니다(`Route.kt`).
- **데코레이터(entryDecorators)**: 백스택 항목마다 붙는 부가 기능입니다.
  - `rememberSaveableStateHolderNavEntryDecorator()`: 화면마다 `rememberSaveable` 상태(스크롤 위치 등)를 따로 저장합니다. 없으면 다른 화면에 갔다 오면 스크롤이 처음으로 돌아갑니다.
  - `rememberViewModelStoreNavEntryDecorator()`: 화면마다 ViewModel 저장소를 따로 둡니다. 없으면 `koinViewModel()`이 Activity 범위 ViewModel을 돌려줘서, 지난 기록 화면을 닫아도 `HistoryViewModel`이 살아 있습니다.
- **화면 이동은 ViewModel이 아니라 App이 한다**: 백스택은 `App()`이 갖고 있고, 화면에는 `onOpenHistory`·`onBack` 같은 람다만 내려줍니다. 버튼은 여전히 `HomeAction.OpenHistory`로 들어오지만, `HomeScreen`이 이것만 가로채서 람다를 부르고 나머지는 ViewModel로 보냅니다. ViewModel이 백스택을 알면 테스트하기 어렵고 화면 구조에 묶입니다.
  - ADR 0007의 "화면 이동도 가능하면 상태로"와도 맞습니다. Navigation 3에서는 백스택 리스트 자체가 상태라서, 화면 이동 = 그 상태를 바꾸는 일입니다.
  - 나중에 "저장에 성공하면 이전 화면으로"처럼 ViewModel 결과에 따라 이동해야 하면, ViewModel은 `UiState`에 "저장됨"만 표시하고 화면이 그걸 보고 `onBack()`을 부릅니다.

### 호환성과 실무에서의 위치

| 항목 | 내용 |
|---|---|
| 상태 | Android는 2025-11 정식(1.0). KMP는 JetBrains 아티팩트(`org.jetbrains.androidx.navigation3`)로 Compose Multiplatform 1.10부터 지원 |
| 버전 맞추기 | JetBrains 쪽 Navigation 3·lifecycle 버전은 Compose Multiplatform 버전과 짝이 있습니다. 올릴 때 같이 확인합니다(달팸: CMP 1.12.2 + Nav3 1.2.0 + lifecycle 2.11.0) |
| 전제 | **Compose 전용**입니다. Fragment·XML 화면을 관리하지 않습니다. 기존 View 앱에 넣으려면 그 부분을 Compose로 옮겨야 합니다 |
| Navigation 2.x | 없어지지 않았고 계속 유지보수됩니다. 이미 2.x를 쓰는 앱이 급히 옮길 이유는 없습니다. 새 Compose 프로젝트에는 Google이 3을 권합니다 |
| 아직 약한 부분 | 나온 지 1년 정도라 자료·예제가 2.x보다 적습니다. 딥링크는 2.x처럼 그래프에 선언하면 끝나는 방식이 아니라, 들어온 링크를 직접 해석해 백스택 리스트를 만드는 방식입니다(공식 레시피 참고) |

- **트렌드인가?** 층을 나눠 보면 이렇습니다.
  - **Compose**: 트렌드를 넘어 기본값입니다. Google은 새 Android UI를 Compose로 만들라고 권하고, 새 Jetpack 기능(Navigation 3, Material 3 Adaptive 등)도 Compose 쪽에 먼저 나옵니다.
  - **Navigation 3**: 새 Compose 프로젝트의 새 표준이 되어 가는 중입니다. 실무에는 아직 Navigation Compose 2.x, 오래된 앱에는 Fragment + XML이 많이 남아 있습니다.
  - 그래서 실무에서는 **셋 다 읽을 줄 알아야** 합니다. 새로 만들 땐 3, 기존 코드를 고칠 땐 2.x나 Fragment를 만나게 됩니다.
