# UDF와 ViewModel

[공부 노트 목차](../README.md)

## 확인 질문

- "시작했어요"를 누르면 화면이 바뀌기까지 데이터는 어떤 길을 지나나?
- `stateIn(..., WhileSubscribed(5_000), ...)`의 5초는 왜 있나?
- 저장된 값을 비추는 화면과 고치는 화면은 상태를 어떻게 다르게 만드나?

## 한눈에

- 데이터는 위에서 아래로, 행동은 아래에서 위로만 흐릅니다.
- 화면 상태는 `UiState` 하나, 행동의 입구는 `onAction()` 하나입니다.
- 진실은 DB 한 곳에 있습니다. DB가 바뀌면 화면이 저절로 바뀝니다.
- ViewModel은 보통 화면 하나에 하나입니다.

## 본문

### 1. 왜 UDF인가 (ADR 0007)

| 구분 | 방식 | 특징 / 고르지 않은 이유 |
|---|---|---|
| 올드 | MVP | Presenter가 View를 직접 호출. "상태가 UI를 결정한다"는 Compose 방식과 안 맞음 |
| 올드 | 값마다 `LiveData` | 로딩·데이터·에러가 따로 있어 서로 어긋날 수 있음. Android 전용 |
| 대안 | MVI 프레임워크(Orbit, MVIKotlin) | 규칙이 엄격해 좋지만 이 규모엔 과함 |
| **선택** | **UDF: `UiState` 하나 + `StateFlow`** | 화면은 항상 일관된 상태 하나만 그림. 테스트하기 쉬움 |

### 2. 데이터가 지나는 길

```
화면 --(onAction(HomeAction))--> ViewModel --> UseCase --> DB
  ^                                                         |
  +------------------(uiState: StateFlow)-------------------+
```

"시작했어요"를 누르면 이렇게 됩니다.

1. 화면이 `onAction(HomeAction.RecordToday)`를 부릅니다.
2. ViewModel → UseCase → Repository가 DB에 저장합니다. ViewModel은 화면 값을 직접 고치지 않습니다.
3. DB가 바뀌면 `observePeriods()` Flow가 새 목록을 흘립니다.
4. UseCase가 다시 계산하고, ViewModel이 `UiState`로 바꾸고, 화면이 다시 그려집니다.

진실이 DB 한 곳에만 있으니 홈과 지난 기록이 서로 다른 값을 보여 줄 일이 없습니다. 이것을 **단일 진실 공급원**(Single Source of Truth)이라고 합니다.

### 3. 행동은 `onAction()` 하나로 받는다

```kotlin
fun onAction(action: HomeAction) {
    when (action) {
        HomeAction.RecordToday -> recordToday()
        HomeAction.MessageShown -> message.value = null
        // ...
    }
}
```

`HomeAction`은 `sealed interface`입니다. 행동을 추가하고 `when`에서 빠뜨리면 컴파일 에러가 납니다. `HomeContent`가 받는 람다도 `onAction` 하나뿐입니다.

| | 함수 여러 개 (`onStartClick()` …) | `sealed Action` + `onAction()` |
|---|---|---|
| 장점 | 단순. 행동이 2~3개면 짧음. Google 샘플에 흔함 | 행동 목록이 한곳에 모임. 로깅·테스트로 넓히기 쉬움. MVI 계열 팀에서 흔함 |
| 단점 | 화면이 커지면 공개 함수와 람다가 계속 늘어남 | 행동이 적을 때는 장황함 |

처음엔 함수 여러 개로 짰다가, ADR과 코드가 갈리지 않게 `onAction`으로 맞췄습니다(2026-11-26). "커지면 그때 바꾸자"는 실제로는 커진 뒤에 바꾸기가 더 어렵습니다.

### 4. 상태를 만드는 법

```kotlin
val uiState: StateFlow<HomeUiState> =
    combine(observeCycleStatus(), message) { status, message ->
        HomeUiState(isLoading = false, status = status, message = message)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )
```

| 부분 | 하는 일 |
|---|---|
| `combine` | DB 기록과 안내 메시지를 합쳐 상태 하나로 만듦 |
| `stateIn` | 차가운 Flow를 "늘 최신 값 하나를 든" StateFlow로 바꿈 |
| `WhileSubscribed(5_000)` | 화면이 안 보이면 5초 뒤 DB 구독을 멈춤 |

5초를 기다리는 이유는 화면 회전처럼 잠깐 끊길 때 다시 구독하지 않기 위해서입니다.

**지킬 것**

- **바꾸는 것은 안에서만**: `MutableStateFlow`는 ViewModel 안에 두고, 밖에는 `StateFlow`만 보입니다.
- **UiState는 불변**: `data class` + `val`로 두고 바뀔 때마다 새 객체를 만듭니다. Compose가 "이전 값과 다르다"를 쉽게 알아챕니다.
- **화면에서는 `collectAsStateWithLifecycle()`**: 화면이 안 보일 때 수집을 멈춥니다.

### 5. 스낵바 같은 일회성 이벤트도 상태로

`message`를 상태에 두고, 보여 준 뒤 `HomeAction.MessageShown`으로 지웁니다. 안 지우면 화면을 돌릴 때 같은 안내가 또 뜹니다.

"저장했으니 뒤로 가라"도 같습니다. `CycleSettingsUiState.isSaved`가 켜지면 화면의 `LaunchedEffect`가 보고 뒤로 갑니다.

문구도 ViewModel이 모릅니다. `HomeMessage` enum만 넘기고, 한국어·영어 문구는 화면이 고릅니다. 다국어 처리가 쉽고, ViewModel 테스트가 문구와 무관해집니다.

### 6. ViewModel은 몇 개 두나

**화면 하나에 하나**입니다. 앱 전체에 한두 개가 아니라 화면 수만큼 생깁니다(`HomeViewModel`, `HistoryViewModel` …). Google 가이드도 ViewModel을 "화면 단위 상태 보관자"로 봅니다.

| 상황 | 방법 |
|---|---|
| 카드·버튼 같은 작은 부품 | ViewModel을 두지 않음. 상태는 받고 행동은 람다로 올림 |
| 부품이 복잡함 | 일반 클래스를 `remember { }`로 둠 |
| 여러 화면이 같은 데이터를 봄 | ViewModel을 나눠 갖지 않고, 같은 UseCase를 각자 구독 |
| 3단계 입력 폼처럼 한 흐름 | 예외로 ViewModel 하나를 함께 쓰기도 함 |

ViewModel은 화면 맨 위(`HomeScreen`)에서만 꺼냅니다. 아래로는 상태와 람다만 내립니다.

### 7. 비추는 화면과 고치는 화면

> 2026-12-13, 내 주기 설정 화면을 만들며

| | 홈·달력·지난 기록 | 내 주기 설정 |
|---|---|---|
| 보여 주는 것 | 저장된 값 그대로 | 고치는 중인 초안 |
| 만드는 법 | Flow → `map`/`combine` → `stateIn` | 처음에 `first()`로 **한 번만** 읽고 `MutableStateFlow`에 초안을 둠 |
| 이유 | 진실은 DB 한 곳 | 계속 구독하면 저장할 때마다 초안이 덮임 |

저장하는 순간부터 진실은 다시 DataStore 한 곳입니다. 홈과 달력은 그 Flow를 보고 있으니 저절로 바뀝니다.
