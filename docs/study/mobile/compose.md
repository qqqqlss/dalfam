# Compose 화면 구조

[공부 노트 목차](../README.md)

## 세 줄 요약 (직접 쓰기)

1. (아직 안 씀)
2. (아직 안 씀)
3. (아직 안 씀)

## 확인 질문

- Fragment와 Composable 화면은 무엇이 다른가?
- `remember`, `rememberSaveable`, ViewModel은 각각 언제까지 값을 지키나?
- Compose를 써도 남아 있는 XML은 무엇인가?

## 본문

- **화면은 함수 호출이다.** 화면이 바뀐다는 건 `NavDisplay`가 부르는 Composable 함수가 `HomeScreen()`에서 `HistoryScreen()`으로 바뀐다는 뜻입니다. Activity는 하나(`MainActivity`)뿐이고 그 안에서 함수만 갈아 끼웁니다(single-activity).
  - Fragment 시절에는 화면마다 Fragment **객체**가 있고, 자기 생명주기(`onCreateView`, `onDestroyView`…)를 갖고, XML을 inflate하고, `FragmentTransaction`으로 바꿔 끼웠습니다. Compose에는 그런 객체가 없습니다.
- **함수가 화면에서 빠지면 그 안의 `remember` 값은 사라진다.** 그래서 지난 기록에 갔다 와도 홈 화면 상태가 남아 있으려면 무언가가 대신 보관해야 합니다. 그 역할을 하는 게 Navigation 3의 데코레이터입니다([Navigation 3](navigation3.md)).
  - `rememberSaveable` 값 → `rememberSaveableStateHolderNavEntryDecorator()`가 화면별로 보관
  - ViewModel → `rememberViewModelStoreNavEntryDecorator()`가 백스택 항목별로 보관. 항목이 백스택에서 빠질 때 버려짐
- **XML이 아직 필요한 곳.** 화면 레이아웃 XML(`activity_main.xml`, `fragment_home.xml`)은 Compose에서는 0개입니다. 하지만 XML 자체가 없어지지는 않습니다.

  | 아직 XML인 것 | 달팸에서 |
  |---|---|
  | 매니페스트 | `androidApp/src/main/AndroidManifest.xml` |
  | 문자열·plurals | `shared/.../composeResources/values/strings.xml` (Compose Multiplatform도 같은 형식) |
  | 벡터 아이콘 | `composeResources/drawable/ic_arrow_back.xml` |
  | 앱 아이콘, 시작 테마(Compose가 뜨기 전 창 배경) | `androidApp/src/main/res/` |
  | 백업 규칙, 지원 언어 목록(`locales_config`) | 아직 없음(체크리스트에 있음) |

  정리하면 **"화면을 그리는 XML"은 거의 필요 없고, "리소스·설정 XML"은 계속 씁니다.**
- **펼침·접힘 같은 UI 상태는 어디에 두나 (아코디언, `QaScreen`)**: 세 곳이 가능합니다.

  | 두는 곳 | 회전 | 다른 화면에 갔다 옴 | 앱이 백그라운드에서 죽었다 살아남 | 테스트 |
  |---|---|---|---|---|
  | 부품 안 `remember { }` | 사라짐 | 사라짐 | 사라짐 | Compose UI 테스트 필요 |
  | 부품 안 `rememberSaveable { }` | 남음 | 남음(데코레이터 덕분) | 남음 | Compose UI 테스트 필요 |
  | **ViewModel `StateFlow` (달팸)** | 남음 | 남음 | 사라짐(`SavedStateHandle`을 쓰면 남음) | 일반 단위 테스트로 됨 |

  달팸은 "화면 상태는 `XxxUiState` 하나"(ADR 0007)에 맞춰 ViewModel에 `expanded: Set<QaTopic>`을 둡니다. 카드(`QaItem`)는 펼침 여부를 기억하지 않고 `expanded`를 받아서 그리기만 합니다(상태 끌어올리기, state hoisting). 덕분에 `QaViewModelTest`가 화면 없이 펼침·접힘을 검사합니다. 펼친 질문 몇 개는 앱이 죽었다 살아날 때 잃어도 괜찮아서 `SavedStateHandle`은 쓰지 않았습니다.
- **ViewModel은 문구 대신 키를 든다**: `QaTopic` enum만 들고, 질문·답 문구는 화면이 `when`으로 문자열 리소스를 고릅니다(`HomeMessage`와 같은 방식). 질문을 추가하면 `when`이 빠진 곳을 컴파일러가 알려 줍니다.
- **직접 그리기 (`drawBehind`)**: `border()`는 실선만 됩니다. 점선 원(생리 예정)은 `Modifier.drawBehind { drawCircle(style = Stroke(pathEffect = PathEffect.dashPathEffect(...))) }`로 그렸습니다. 블록 안은 `DrawScope`라 `size`와 `dp.toPx()`를 쓸 수 있습니다. View 시절의 커스텀 View `onDraw(Canvas)`에 해당합니다.
- **`FlowRow`**: 자리가 모자라면 다음 줄로 넘기는 Row입니다. 달력 범례처럼 항목 길이가 언어마다 다를 때 씁니다(영어 "Expected ovulation"은 한국어보다 깁니다).
- **같은 모양은 함수 하나로**: 날짜 칸과 범례의 작은 원이 같은 `Modifier.dayMark(mark, colors)`를 씁니다. 색을 바꿀 때 한 곳만 고치면 둘이 어긋나지 않습니다. `@Composable`이 아닌 일반 확장 함수로 두고 색(`ColorScheme`)은 인자로 받습니다.
- **흐리게 처리는 가독성과 같이 본다**: 미래 날짜를 투명도 0.38로 흐렸더니 진한 배란일 원 위 숫자가 거의 안 보였습니다(에뮬레이터에서 발견). 표시가 있는 칸은 흐리지 않고, 빈 미래 칸만 흐립니다.
