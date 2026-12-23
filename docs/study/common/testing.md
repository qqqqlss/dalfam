# 테스트

[공부 노트 목차](../README.md)

## 세 줄 요약 (직접 쓰기)

1. (아직 안 씀)
2. (아직 안 씀)
3. (아직 안 씀)

## 확인 질문

- mock 라이브러리 대신 Fake 객체를 쓰면 무엇이 좋은가?
- "오늘"을 `DateProvider`로 주입받는 이유는?
- ViewModel을 `setMain` 뒤에 만들어야 하는 이유는?

## 본문

- **Fake 객체**: `FakePeriodRepository`, `InMemoryPeriodRepository`처럼 인터페이스를 메모리로 구현해 씁니다. mock 라이브러리 없이도 됩니다.
- **`DateProvider`**: "오늘"을 주입받게 해서 테스트에서 날짜를 고정합니다. "예정일이 지났을 때" 같은 경우도 오늘만 바꿔서 시험합니다(`ObservePeriodCalendarUseCaseTest`).
- 코루틴은 `runTest`, Flow는 Turbine으로 검증합니다.
- **코루틴을 안 쓰는 ViewModel은 더 간단하게 테스트한다**: `QaViewModel`은 `viewModelScope`도 Flow 변환도 없이 `MutableStateFlow`를 바로 바꿉니다. 그래서 `Dispatchers.setMain`·`runTest`·Turbine 없이 `onAction()`을 부르고 `uiState.value`만 확인합니다(`QaViewModelTest`). `HistoryViewModelTest`는 `stateIn(viewModelScope, ...)`을 쓰므로 `setMain`이 필요합니다.
- **ViewModel은 `setMain` 뒤에 만든다**: `viewModelScope`는 만들어질 때의 `Dispatchers.Main`을 잡습니다. 테스트 클래스의 프로퍼티로 바로 만들면 `@BeforeTest`의 `setMain`보다 먼저 만들어져 값이 흐르지 않습니다. `by lazy`나 함수로 만듭니다(`ReminderSettingsViewModelTest`).
- **파일이 필요한 테스트는 jvmTest에**: DataStore 테스트는 테스트마다 빈 임시 폴더가 필요합니다. 가장 쉬운 방법이 `java.nio.file.Files.createTempDirectory`인데, commonTest에서는 `java.*`를 못 쓰므로 jvmTest에 둡니다(`CyclePreferencesRepositoryImplTest`).
