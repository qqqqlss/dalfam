# 테스트

[공부 노트 목차](../README.md)

## 확인 질문

- mock 라이브러리 대신 Fake 객체를 쓰면 무엇이 좋은가?
- "오늘"을 `DateProvider`로 주입받는 이유는?
- ViewModel을 `setMain` 뒤에 만들어야 하는 이유는?
- DB 테스트를 Fake나 H2가 아니라 진짜 PostgreSQL로 하는 이유는?

## 한눈에

- mock 라이브러리 대신 인터페이스를 메모리로 구현한 **Fake**를 씁니다.
- "오늘"은 주입받아 테스트에서 고정합니다.
- 코루틴을 쓰면 `runTest`와 Turbine, 안 쓰면 그냥 값만 확인합니다.
- 서버의 DB 코드는 **Testcontainers**로 진짜 PostgreSQL을 잠깐 띄워서 확인합니다.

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

### 6. DB 테스트는 진짜 PostgreSQL로 (Testcontainers)

Fake는 Service의 규칙을 볼 때 씁니다. SQL이 맞는지, 동시에 온 요청을 DB가 막아 주는지는 진짜 DB에서만 알 수 있습니다.

| | Fake (`InMemoryUserStore`) | Testcontainers (`JpaUserStoreTest`) |
|---|---|---|
| 확인하는 것 | `AuthService`의 로그인·토큰 규칙 | SQL, 테이블과 엔티티, 동시 요청 |
| 속도 | 아주 빠름 | DB를 띄우는 몇 초가 더 듦 |
| 필요한 것 | 없음 | Docker |

테스트 클래스에 한 줄만 붙이면 빈 DB가 뜨고, Flyway가 테이블을 만들고, 끝나면 지워집니다.

```kotlin
@DataJpaTest
@Import(TestDatabase::class, JpaUserStore::class, TimeConfig::class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class JpaUserStoreTest(...)
```

- **`@ServiceConnection`**(`TestDatabase`)이 매번 달라지는 포트와 비밀번호를 서버 설정에 넣어 줍니다.
- `@DataJpaTest`는 테스트를 트랜잭션으로 감싸고 되돌립니다. 다른 스레드는 커밋 안 된 줄을 못 보므로, 동시 요청을 볼 때는 `NOT_SUPPORTED`로 끕니다.

### 7. 테스트가 정말 잡아내는지 확인하기

동시에 일어나는 문제는 우연히 통과할 수 있습니다. 지키려는 코드를 **잠깐 빼 보고 테스트가 실패하는지** 봅니다.

`JpaUserStore`에서 진 쪽의 사용자를 지우는 줄을 빼면, 주인 없는 사용자가 남아 동시 로그인 테스트가 실패합니다. 확인한 뒤에는 되돌립니다.
