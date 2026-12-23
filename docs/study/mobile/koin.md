# Koin

[공부 노트 목차](../README.md)

## 확인 질문

- `single`, `factory`, `viewModel`은 무엇이 다른가?
- DSL에서 Annotations로 바꾸고 가장 크게 달라진 점은?
- `domain`은 Koin을 모르는데 UseCase는 어디에서 등록하나?

## 한눈에

- Koin은 객체를 만들어 필요한 곳에 넣어 주는 DI 라이브러리입니다.
- 달팸은 DSL로 시작해 2026-11-23에 **Koin Annotations**로 바꿨습니다.
- 가장 큰 차이는 등록 누락을 **빌드할 때** 안다는 점입니다. DSL은 실행해야 압니다.
- `domain`은 Koin을 모릅니다. UseCase는 `shared`의 `DomainModule`이 등록합니다.

## 본문

### 1. 등록하는 세 가지 방법

| 의미 | DSL | Annotations | 달팸에서 |
|---|---|---|---|
| 앱 전체에 하나 | `single { }` | `@Singleton` | DB, DAO, Repository, Dispatcher, `DateProvider` |
| 꺼낼 때마다 새로 | `factory { }` | `@Factory` | UseCase (상태가 없어 매번 만들어도 됨) |
| 화면에 맞춰 보관 | `viewModel { }` | `@KoinViewModel` | `HomeViewModel` (회전해도 유지, 화면이 닫히면 버려짐) |

같은 타입이 여럿이면 **이름표**(qualifier)로 구분합니다. `CoroutineDispatcher`는 Default·Main 등이 있어서 `@IoDispatcher`를 붙입니다.

### 2. 지금 쓰는 방식 (Annotations)

**내 클래스는 클래스에 바로 붙입니다.**

```kotlin
@Singleton(binds = [PeriodRepository::class])
internal class PeriodRepositoryImpl(
    private val dao: PeriodDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : PeriodRepository
```

`@ComponentScan("패키지")`가 그 패키지와 하위 패키지에서 이런 클래스를 찾아 등록합니다. 같은 패키지에 ViewModel이 늘어도 `PresentationModule`은 그대로고, 새 기능 패키지를 만들 때만 한 줄 추가합니다.

**남의 타입과 `domain`은 함수로 적습니다.**

```kotlin
@Module
class DomainModule {
    @Factory
    fun predictCycle() = PredictCycleUseCase()
}
```

UseCase에 어노테이션을 붙이면 `domain`이 Koin에 의존하게 됩니다. 그래서 `shared`에서 함수로 등록합니다. Hilt에서 남의 클래스를 `@Provides`로 등록하는 것과 같습니다.

**알아 둘 것**

- **함수 파라미터가 곧 `get()`입니다.** Koin이 타입과 이름표로 찾아 넣습니다.
- **`internal` 타입은 `internal fun`으로** 등록합니다. 플러그인이 만드는 코드가 같은 Gradle 모듈 안에 생겨서 괜찮습니다. 다른 모듈(`shared`)의 그래프 검사도 이 정의를 읽습니다.
- **Android `Context`**는 파라미터에 적기만 하면 됩니다. 시작할 때 `androidContext(...)`로 넘긴 것이 들어옵니다.
- **시작은 한 번만** 합니다. Android는 `Application.onCreate()`(`DalfamApp`)에서 `initKoin { androidContext(...) }`를 부릅니다.
- **플러그인 로그**는 `build.gradle.kts`의 `koinCompiler { userLogs = true }`로 봅니다. 찾은 정의 목록이 빌드 로그에 나옵니다. 처음 붙일 때만 켭니다.

예전 KSP 방식(`koin-ksp-compiler`)은 지원이 끝나서, Kotlin 컴파일러 플러그인(`io.insert-koin.compiler.plugin`)을 씁니다(ADR 0008).

### 3. 가장 큰 차이: 빌드할 때 검사한다

플러그인은 `startKoin<DalfamKoinApp>()`부터 그래프를 따라가며 필요한 것이 다 있는지 확인합니다(compile safety).

`HomeViewModel`의 `@KoinViewModel`을 일부러 지워 봤더니, 빌드가 실패하면서 `koinViewModel()`을 부르는 `HomeScreen.kt` 줄을 짚었습니다. DSL이었다면 앱을 켜고 그 화면에 들어가서야 크래시로 알았을 겁니다.

테스트도 같은 검사를 받습니다. 테스트용 `@KoinApplication`(`DataTestApp`, `AppModulesTestApp`)을 만들고 `koinApplication<DataTestApp>()`으로 꺼냅니다. 메모리 DB 같은 가짜는 테스트용 `@Module`로 넣습니다.

### 4. DSL · Annotations · Hilt 비교

| 하고 싶은 것 | Koin DSL (전) | Koin Annotations (지금) | Hilt |
|---|---|---|---|
| 내 클래스 등록 | `single { Impl(get()) }` | `@Singleton` | 생성자에 `@Inject` |
| 인터페이스로 찾기 | `single<PeriodRepository> { }` | `@Singleton(binds = [...])` | `@Binds` |
| 남의 타입 등록 | `single { Dispatchers.IO }` | 모듈 안의 `@Singleton fun` | `@Provides` |
| 매번 새로 | `factory { }` | `@Factory` | 범위 어노테이션 없음 |
| ViewModel | `viewModel { }` | `@KoinViewModel` | `@HiltViewModel` |
| 같은 타입 구분 | `named("io")` (문자열) | `@IoDispatcher` (직접 만든 `@Qualifier`) | `@Qualifier` |
| 모듈 묶기 | `listOf(dataModule, ...)` | `@Module(includes = [...])` | `@Module` + `@InstallIn` |
| 알아서 포함 | 없음 | `@Configuration` | `@InstallIn(SingletonComponent::class)` |
| 시작 | `startKoin { modules(...) }` | `startKoin<DalfamKoinApp>()` | `@HiltAndroidApp` |
| 등록 누락 발견 | **실행해야** 앎 (크래시) | **빌드할 때** 앎 | 빌드할 때 앎 |

`DalfamKoinApp`은 `@KoinApplication`을 붙인 object입니다.

**DSL을 쓸 때 알아 둘 것**

- **인터페이스로 찾으려면 인터페이스 타입으로 등록합니다.** `single<PeriodRepository> { PeriodRepositoryImpl(...) }`
- **정확한 타입으로 찾습니다.** 파라미터가 `CoroutineContext`면 `get()`은 `CoroutineContext`를 찾습니다. 등록한 타입인 `get<CoroutineDispatcher>(IoDispatcher)`로 적어야 합니다. Annotations에서는 이 문제가 없습니다.
- **생성자 기본값은 쓰지 않습니다.** 필요한 것은 모두 `get()`으로 넘깁니다.
- **검증 테스트가 꼭 필요합니다.** `appModules` 목록을 테스트에서 그대로 써서 빠진 등록이 없는지 확인했습니다(`AppModulesTest`).

### 5. 겪은 함정

> Koin Compiler Plugin 1.2.1, Kotlin 2.4.21, 2026-11-23

**함정 1. `expect`/`actual` 모듈을 `includes`에 넣으면 안쪽을 못 본다**

- 증상: `@Module expect class PlatformModule`을 넣었더니, `actual`에 적은 DB 빌더가 "없다"고 나왔습니다.
- 원인: 플러그인이 정의가 하나도 없는 `expect` 쪽을 읽습니다.
- 해결: 플랫폼 모듈(`DataPlatformModule`)에 `@Configuration`을 붙였습니다. `@KoinApplication`이 알아서 찾아 넣으니 공통 코드에서 이름을 부를 필요가 없습니다.

**함정 2. iOS 테스트에서만 `@ComponentScan`이 찾은 클래스를 못 본다**

- 증상: `internal`이든 `public`이든 iOS **테스트** 컴파일만 실패합니다. Android·jvm 테스트와 iOS **메인**은 정상입니다.
- 원인: Windows 탓이 아니라 플러그인 문제입니다. Mac에서도 똑같이 일어납니다.
- 해결: 앱 코드는 그대로 두고, 조립 테스트 2개만 iOS에서 빠지는 곳으로 옮겼습니다. 플러그인이 고쳐지면 `commonTest`로 되돌립니다.
    - `DataModuleTest` → `data/src/jvmTest`
    - `AppModulesTest` → `shared/src/androidHostTest`

**함정 3. Kotlin 버전 경고**

Kotlin 2.4.21이 플러그인이 검증한 버전(2.4.20까지)보다 새로워서 빌드마다 경고가 뜹니다. 빌드는 됩니다. Kotlin을 올릴 때는 플러그인 지원 버전부터 확인합니다.
