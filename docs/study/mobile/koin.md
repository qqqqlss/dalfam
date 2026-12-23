# Koin

[공부 노트 목차](../README.md)

## 세 줄 요약 (직접 쓰기)

1. (아직 안 씀)
2. (아직 안 씀)
3. (아직 안 씀)

## 확인 질문

- `single`, `factory`, `viewModel`은 무엇이 다른가?
- DSL에서 Annotations로 바꾸고 가장 크게 달라진 점은?
- `domain`은 Koin을 모르는데 UseCase는 어디에서 등록하나?

## 본문

### Koin (DSL)

> 달팸은 2026-11-23에 [Koin Annotations](#koin-annotations-compiler-plugin)로 바꿨습니다. 이 섹션은 비교용으로 남겨 둡니다.

| 키워드 | 의미 | 달팸에서 |
|---|---|---|
| `single { }` | 앱 전체에 하나 | DB, DAO, Repository, Dispatcher, `DateProvider` |
| `factory { }` | 꺼낼 때마다 새로 | UseCase(상태가 없으니 매번 만들어도 됨) |
| `viewModel { }` | 화면 생명주기에 맞춰 보관 | `HomeViewModel`. 화면 회전에도 유지, 화면이 닫히면 버려짐 |
| `named("io")` | 같은 타입이 여럿일 때 붙이는 이름표(qualifier) | `CoroutineDispatcher`는 Default·Main 등 여럿이라 `IoDispatcher`로 구분 |

- **인터페이스 타입으로 등록해야 인터페이스로 찾을 수 있다**: `single<PeriodRepository> { PeriodRepositoryImpl(...) }`.
- **Koin은 정확한 타입으로 찾는다**: 파라미터 타입이 `CoroutineContext`면 그냥 `get()`은 `CoroutineContext`를 찾습니다. 등록한 타입인 `get<CoroutineDispatcher>(IoDispatcher)`로 명시해야 합니다.
- **생성자 기본값은 Koin이 쓰지 않는다**: 필요한 것은 전부 `get()`으로 넘깁니다.
- **`domain`은 Koin을 모른다**: `domain` 등록(`domainModule`)은 `shared`에서 합니다. `domain`을 순수 Kotlin으로 두기 위해서입니다.
- **시작은 한 번만**: Android는 `Application.onCreate()`(`DalfamApp`)에서 `initKoin { androidContext(...) }`를 부릅니다.
- **모듈 검증 테스트**: `appModules` 목록을 테스트에서도 그대로 써서 등록이 빠진 게 없는지 확인했습니다(`AppModulesTest`). DSL은 등록 누락을 **실행해 봐야** 알 수 있어서 이 테스트가 꼭 필요했습니다.

### Koin Annotations (Compiler Plugin)

DSL로 짜던 등록을 어노테이션으로 바꿨습니다(ADR 0008). 예전 KSP 방식(`koin-ksp-compiler`)은 지원이 끝나서, Kotlin 컴파일러 플러그인(`io.insert-koin.compiler.plugin`)을 씁니다.

#### DSL → 어노테이션 → Hilt 비교

| 하고 싶은 것 | Koin DSL (전) | Koin Annotations (지금) | Hilt |
|---|---|---|---|
| 내 클래스 등록 | `single { PeriodRepositoryImpl(get(), get(IoDispatcher)) }` | 클래스에 `@Singleton` | 생성자에 `@Inject` |
| 인터페이스로 찾게 하기 | `single<PeriodRepository> { ... }` | `@Singleton(binds = [PeriodRepository::class])` | `@Binds` |
| 남의 타입(Dispatcher, Room DB) 등록 | `single { Dispatchers.IO }` | `@Module` 클래스 안의 `@Singleton fun` | `@Provides` |
| 매번 새로 | `factory { }` | `@Factory` | 범위 어노테이션 없음 |
| ViewModel | `viewModel { HomeViewModel(get(), get(), get()) }` | 클래스에 `@KoinViewModel` | `@HiltViewModel` |
| 같은 타입 구분 | `named("io")` (문자열) | `@IoDispatcher` (직접 만든 `@Qualifier` 어노테이션) | `@Qualifier` |
| 모듈 묶기 | `listOf(dataModule, domainModule, ...)` | `@Module(includes = [...])` | `@Module` + `@InstallIn` |
| 알아서 포함되는 모듈 | 없음 | `@Configuration` | `@InstallIn(SingletonComponent::class)` |
| 시작 | `startKoin { modules(appModules) }` | `@KoinApplication object DalfamKoinApp` + `startKoin<DalfamKoinApp>()` | `@HiltAndroidApp` |
| 등록 누락 발견 | **실행해야** 앎 (크래시) | **빌드할 때** 앎 | 빌드할 때 앎 |

- **가장 큰 차이: 컴파일 시점 검사(compile safety).** 플러그인은 `startKoin<DalfamKoinApp>()`부터 그래프를 따라가며 필요한 게 다 있는지 빌드할 때 확인합니다. `HomeViewModel`의 `@KoinViewModel`을 일부러 지웠더니 빌드가 실패하면서 `koinViewModel()`을 부르는 `HomeScreen.kt` 줄을 짚었습니다. DSL이었다면 앱을 켜고 그 화면에 들어가서야 크래시로 알았을 겁니다.
- **`@ComponentScan("패키지")`**: 그 패키지와 하위 패키지에서 `@Singleton`·`@Factory`·`@KoinViewModel`이 붙은 **클래스**를 찾아 등록합니다. 화면이 늘어나도 `PresentationModule`을 고칠 필요가 없습니다.
- **`domain`은 여전히 Koin을 모른다**: UseCase 클래스에 어노테이션을 붙이면 `domain`이 Koin에 의존하게 됩니다. 그래서 `shared`의 `DomainModule`에 `@Factory fun`으로 적습니다. Hilt에서 남의 클래스를 `@Provides`로 등록하는 것과 같은 모양입니다.
- **함수 파라미터가 곧 `get()`**: `fun database(builder: ..., @IoDispatcher dispatcher: CoroutineDispatcher)`처럼 쓰면 Koin이 타입과 이름표로 찾아 넣습니다. DSL의 "정확한 타입을 `get<…>()`에 적어야 한다" 문제가 사라집니다.
- **`internal` 타입은 `internal fun`으로**: `DalfamDatabase`처럼 `internal`인 타입을 돌려주는 함수는 공개 함수가 될 수 없습니다. 플러그인이 만드는 등록 코드는 같은 Gradle 모듈 안에 생기므로 `internal fun`이어도 됩니다. 다른 Gradle 모듈(`shared`)에서도 그래프 검사는 이 정의를 잘 읽습니다.
- **Android `Context`**: 파라미터에 `context: Context`라고만 쓰면 됩니다. 시작할 때 `androidContext(...)`로 넘긴 것이 들어옵니다.
- **테스트도 시작점을 만든다**: 테스트용 `@KoinApplication`(`DataTestApp`, `AppModulesTestApp`)을 만들고 `koinApplication<DataTestApp>()`으로 꺼냅니다. 그러면 테스트 코드의 `koin.get<…>()`도 빌드할 때 검사됩니다. 가짜(메모리 DB, 메모리 저장소)는 테스트용 `@Module`로 넣습니다.
- **플러그인 로그 보기**: `build.gradle.kts`에 `koinCompiler { userLogs = true }`를 넣으면 플러그인이 찾은 정의 목록이 빌드 로그에 나옵니다. 처음 붙일 때 확인용으로 켰다가 끕니다.

#### 겪은 함정 (Koin Compiler Plugin 1.2.1, Kotlin 2.4.21, 2026-11-23)

1. **expect/actual 모듈 클래스를 `includes`에 넣으면 안쪽 정의를 못 본다.** 공통 코드의 `@Module expect class PlatformModule`을 `includes`에 넣었더니, `actual` 쪽에 적은 DB 빌더를 "없다"고 했습니다. 플러그인은 정의가 하나도 없는 `expect` 쪽을 읽습니다. 그래서 플랫폼 모듈(`DataPlatformModule`)에 `@Configuration`을 붙였습니다. `@KoinApplication`이 클래스패스에서 알아서 찾아 넣으니 공통 코드에서 이름을 부를 필요가 없습니다.
2. **iOS 테스트 컴파일에서만 `@ComponentScan`으로 찾은 클래스를 못 본다.** `internal`이든 `public`이든 마찬가지였고, Android·jvm 테스트와 iOS **메인** 컴파일은 정상이었습니다. 앱 코드는 문제가 없으니 클래스 어노테이션은 그대로 두었습니다. Koin 조립 테스트 2개만 iOS에서 빠지도록 옮겼습니다(`DataModuleTest` → `data/src/jvmTest`, `AppModulesTest` → `shared/src/androidHostTest`). 플러그인이 고쳐지면 `commonTest`로 되돌립니다. 이 문제는 Windows 탓이 아니라 컴파일러 플러그인 문제라서, Mac에서도 똑같이 일어납니다.
3. **Kotlin 버전 경고**: Kotlin 2.4.21은 플러그인이 검증한 버전(2.4.20까지)보다 새로워서 빌드마다 경고가 뜹니다. 빌드는 됩니다. Kotlin을 올릴 때는 플러그인 지원 버전을 먼저 확인합니다.
