# UDF와 ViewModel

[공부 노트 목차](../README.md)

## 세 줄 요약 (직접 쓰기)

1. (아직 안 씀)
2. (아직 안 씀)
3. (아직 안 씀)

## 확인 질문

- "시작했어요"를 누르면 화면이 바뀌기까지 데이터는 어떤 길을 지나나?
- `stateIn(..., WhileSubscribed(5_000), ...)`의 5초는 왜 있나?
- 저장된 값을 비추는 화면과 고치는 화면은 상태를 어떻게 다르게 만드나?

## 본문

### 비교: UI 상태 (ADR 0007)

| 구분 | 방식 | 특징 / 고르지 않은 이유 |
|---|---|---|
| 올드 | MVP | Presenter가 View를 직접 호출. "상태가 UI를 결정한다"는 Compose 방식과 안 맞음 |
| 올드 | 값마다 `LiveData` | 로딩·데이터·에러가 따로 있어 서로 어긋날 수 있음. Android 전용 |
| 대안 | MVI 프레임워크(Orbit, MVIKotlin) | 규칙이 엄격해 좋지만 이 규모엔 과함 |
| **선택** | **UDF: `UiState` 하나 + `StateFlow`** | 화면은 항상 일관된 상태 하나만 그림. 테스트하기 쉬움 |

### 개념

```
화면 --(onAction(HomeAction))--> ViewModel --> UseCase --> DB
  ^                                                         |
  +------------------(uiState: StateFlow)-------------------+
```

- 데이터는 위에서 아래로, 이벤트는 아래에서 위로만 흐릅니다. 화면은 상태를 직접 바꾸지 않습니다.
- **한 줄로**: Repository(DB)에서 읽고 → UseCase가 계산하고 → 화면 단위 ViewModel이 `UiState`로 바꾸고 → 화면은 그걸 그립니다.
- **쓰기도 같은 길로 돌아온다 (단일 진실 공급원, Single Source of Truth)**: "시작했어요"를 누르면 ViewModel → UseCase → Repository가 DB에 저장합니다. ViewModel은 화면 값을 직접 고치지 않습니다. DB가 바뀌면 `observePeriods()` Flow가 새 목록을 흘려서 화면이 저절로 바뀝니다. 진실은 DB 한 곳에만 있으니 홈과 지난 기록이 서로 다른 값을 보여 줄 일이 없습니다.
- **행동은 `sealed interface HomeAction` + `onAction()` 하나로 받는다** (ADR 0007): ViewModel의 공개 함수는 `onAction` 하나, `HomeContent`의 람다도 `onAction` 하나입니다. 버튼이 늘어도 `HomeAction`에 한 줄 추가하면 되고, `when`에서 빠뜨리면 컴파일 에러가 납니다.

  | | 함수 여러 개 (`onStartClick()` …) | `sealed Action` + `onAction()` |
  |---|---|---|
  | 장점 | 단순. 행동이 2~3개면 코드가 짧음. Google 공식 샘플에 흔함 | 화면의 행동 목록이 타입 하나에 모임. 로깅·테스트·리듀서로 넓히기 쉬움. MVI 계열 팀에서 흔함 |
  | 단점 | 화면이 커지면 공개 함수와 Composable 람다 파라미터가 계속 늘어남 | 행동이 적을 때는 장황함 |

  처음엔 함수 여러 개로 짰다가, 규칙(ADR)과 코드가 갈리는 걸 막기 위해 `onAction`으로 맞췄습니다(2026-11-26). "커지면 그때 바꾸자"는 실제로는 커진 뒤에 바꾸기가 더 어렵습니다.
- **ViewModel은 보통 화면 하나에 하나**: 앱 전체에 한두 개가 아니라, 화면 수만큼 생깁니다(달팸: `HomeViewModel`, `HistoryViewModel`). Google 가이드도 ViewModel을 "화면 단위 상태 보관자"로 봅니다.
  - **화면 안의 작은 부품(카드, 버튼, 목록 한 줄)에는 ViewModel을 두지 않습니다.** 상태는 위에서 받고 행동은 람다로 올립니다(`HomeContent`, `PeriodRow`처럼). 부품이 복잡하면 ViewModel이 아닌 일반 클래스를 `remember { }`로 둡니다.
  - **여러 화면이 같은 데이터를 봐야 하면** ViewModel을 나눠 갖기보다 같은 Repository·UseCase를 각자 구독합니다. 홈과 지난 기록이 둘 다 `observePeriods()`를 보므로, 홈에서 기록하면 지난 기록도 자동으로 바뀝니다.
  - **여러 단계로 된 한 흐름**(예: 3단계 입력 폼)은 예외적으로 ViewModel 하나를 여러 화면이 나눠 쓰기도 합니다.
  - ViewModel을 Composable 깊숙이 넘기지 않습니다. 화면 맨 위(`HomeScreen`)에서만 꺼내고, 아래로는 상태와 람다만 내립니다.
- **`MutableStateFlow`는 안에, `StateFlow`는 밖에**: 바꾸는 건 ViewModel 안에서만 합니다.
- **`stateIn(viewModelScope, WhileSubscribed(5_000), 초기값)`**: 차가운 Flow를 "항상 최신 값 하나를 들고 있는" StateFlow로 바꿉니다. 화면이 안 보이면 5초 뒤 DB 구독을 멈춥니다. 화면 회전처럼 잠깐 끊길 때 다시 구독하지 않으려고 5초 여유를 둡니다.
- **`combine`**: DB 기록 Flow와 안내 메시지 Flow를 합쳐 `HomeUiState` 하나로 만듭니다.
- **UiState는 불변(`data class` + `val`)**: 바뀔 때는 새 객체를 만듭니다. 그래서 Compose가 "이전 값과 다르다"를 쉽게 알아챕니다.
- **일회성 이벤트(스낵바)도 상태로**: `message`를 상태에 두고, 보여 준 뒤 `HomeAction.MessageShown`으로 지웁니다. 안 지우면 화면 회전 때 같은 안내가 또 뜹니다. "저장했으니 뒤로 가라"도 같은 방식입니다(`CycleSettingsUiState.isSaved` → 화면의 `LaunchedEffect`가 보고 뒤로 감).
- **저장된 값을 비추는 화면 vs 고치는 화면** (2026-12-13, 내 주기 설정):

  | | 홈·달력·지난 기록 | 내 주기 설정 |
  |---|---|---|
  | 화면이 보여 주는 것 | 저장된 값 그대로 | 고치는 중인 값(초안). 저장 버튼을 눌러야 저장 |
  | ViewModel이 만드는 법 | 저장소 Flow → `map`/`combine` → `stateIn` | 처음에 `first()`로 **한 번만** 읽고, 그 뒤로는 `MutableStateFlow`에 초안을 들고 있음 |
  | 왜 | 진실은 DB 한 곳(단일 진실 공급원) | 계속 구독하면 저장할 때마다 초안이 덮여서 헷갈림 |

  초안도 "고치는 중"일 뿐, 저장하는 순간부터 진실은 다시 DataStore 한 곳입니다. 홈·달력은 그 Flow를 보고 있으니 저장하면 저절로 바뀝니다.
- **ViewModel은 문자열을 모른다**: `HomeMessage` enum만 넘기고, 실제 문구(한국어/영어)는 화면이 string resource에서 고릅니다. 다국어 처리가 쉬워지고 ViewModel 테스트도 문구와 무관해집니다.
- **`collectAsStateWithLifecycle()`**: 화면이 안 보일 때 수집을 멈춥니다.
