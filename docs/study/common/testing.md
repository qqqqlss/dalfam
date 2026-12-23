# 테스트

[공부 노트 목차](../README.md)

## 확인 질문

- mock 라이브러리 대신 Fake 객체를 쓰면 무엇이 좋은가?
- "오늘"을 `DateProvider`로 주입받는 이유는?
- ViewModel을 `setMain` 뒤에 만들어야 하는 이유는?

## 한눈에

- mock 라이브러리 대신 인터페이스를 메모리로 구현한 **Fake**를 씁니다.
- "오늘"은 주입받아 테스트에서 고정합니다.
- 코루틴을 쓰면 `runTest`와 Turbine, 안 쓰면 그냥 값만 확인합니다.

## 본문

### 1. Fake 객체

인터페이스를 메모리로 구현합니다(`FakePeriodRepository`, `InMemoryPeriodRepository`).

```kotlin
class FakePeriodRepository(initial: List<Period> = emptyList()) : PeriodRepository {
    private val state = MutableStateFlow(initial)
    override fun observePeriods() = state.map { list -> list.sortedBy { it.startDate } }
    // ...
}
```

### 2. 오늘을 고정한다 (`DateProvider`)

"오늘"을 주입받게 하면 테스트에서 날짜를 정할 수 있습니다. "예정일이 지났을 때" 같은 경우도 오늘만 바꿔서 시험합니다(`ObservePeriodCalendarUseCaseTest`).

### 3. ViewModel 테스트는 두 종류

| | 코루틴을 쓰는 ViewModel | 안 쓰는 ViewModel |
|---|---|---|
| 예 | `HistoryViewModelTest` | `QaViewModelTest` |
| 특징 | `stateIn(viewModelScope, ...)` | `MutableStateFlow`를 바로 바꿈 |
| 필요한 것 | `Dispatchers.setMain`, `runTest`, Turbine | 없음 |

안 쓰는 쪽은 이렇게 짧습니다.

```kotlin
val viewModel = QaViewModel()
viewModel.onAction(QaAction.ToggleTopic(QaTopic.OVULATION_SIGNS))
assertEquals(setOf(QaTopic.OVULATION_SIGNS), viewModel.uiState.value.expanded)
```

### 4. 함정: ViewModel은 `setMain` 뒤에 만든다

`viewModelScope`는 만들어질 때의 `Dispatchers.Main`을 잡습니다. 테스트 클래스의 프로퍼티로 바로 만들면 `@BeforeTest`의 `setMain`보다 먼저 만들어져서 값이 흐르지 않습니다.

`by lazy`나 함수로 만들면 됩니다(`ReminderSettingsViewModelTest`).

### 5. 파일이 필요한 테스트는 `jvmTest`에

DataStore 테스트는 테스트마다 빈 임시 폴더가 필요합니다. 가장 쉬운 방법인 `java.nio.file.Files.createTempDirectory`를 `commonTest`에서는 못 쓰므로 `jvmTest`에 둡니다(`CyclePreferencesRepositoryImplTest`).
