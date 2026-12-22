# 달팸 공부 노트

달팸을 만들면서 질문하고 알게 된 것을 모아 두는 노트입니다.

- **ADR**(`docs/adr/`)에는 "무엇을 왜 정했나"를 남깁니다. 프로젝트 기록이라 결정이 바뀌면 새 번호로 씁니다.
- **이 노트**에는 "그래서 나는 무엇을 배웠나"를 남깁니다. 내 공부용이라 언제든 고치고 덧붙입니다.
- 출처: ADR 0001~0009, 지금까지의 코드(`domain`, `data`, `shared`), 질문하며 나눈 대화.

### 노트 관리 규칙

반복해서 읽을 노트라 **같은 내용은 한 곳에만** 둡니다.

1. 질문의 답은 맞는 주제 섹션(1장 또는 2장)에 넣습니다. 이미 비슷한 항목이 있으면 새로 쓰지 않고 그 항목을 고치거나 보강합니다.
2. 4장 "질문 기록"에는 날짜, 질문, 답이 있는 섹션 링크만 남깁니다. 답 본문은 쓰지 않습니다.
3. 새 주제가 생기면 해당 장에 소제목을 만들고 아래 목차에도 추가합니다.
4. 긴 섹션 안의 작은 주제는 굵은 글씨가 아니라 `####` 제목으로 만들고 목차에 넣습니다. 질문 기록의 링크도 섹션 맨 위가 아니라 그 제목으로 겁니다.

## 목차

1. [분야별 비교: 올드 방식 → 지금 선택](#1-분야별-비교-올드-방식--지금-선택)
   - [1-1. 플랫폼](#1-1-플랫폼-adr-0001)
   - [1-2. 아키텍처: 계층을 어떻게 나누나](#1-2-아키텍처-계층을-어떻게-나누나-adr-0006)
   - [1-3. UseCase를 어떻게 쓰나](#1-3-usecase를-어떻게-쓰나-adr-0006)
   - [1-4. 비동기](#1-4-비동기-adr-0007)
   - [1-5. UI 상태](#1-5-ui-상태-adr-0007)
   - [1-6. 라이브러리](#1-6-라이브러리-adr-0008)
   - [1-7. 협업과 운영](#1-7-협업과-운영-adr-0003-0004-0005)
2. [개념 정리](#2-개념-정리)
   - [아키텍처](#아키텍처) · [코루틴](#코루틴) · [UDF와 ViewModel](#udf와-viewmodel) · [Koin (DSL)](#koin-dsl) · [Koin Annotations](#koin-annotations-compiler-plugin) · [Navigation 3](#navigation-3) · [Compose 화면 구조](#compose-화면-구조)
   - [주기 예측과 피임](#주기-예측과-피임) · [KMP](#kmp) · [Room 3](#room-3) · [DataStore](#datastore) · [예정일 알림](#예정일-알림) · [테스트](#테스트) · [프로젝트 운영](#프로젝트-운영)
   - [AI 연결 방식](#ai-연결-방식)
     - [1. 모델이 어디서 도나, 누가 부르나 (구조)](#1-모델이-어디서-도나-누가-부르나-구조)
     - [2. 모델을 어떻게 부르나 (호출 방식)](#2-모델을-어떻게-부르나-호출-방식)
     - [3. 코드에서 무엇으로 부르나 (라이브러리)](#3-코드에서-무엇으로-부르나-라이브러리)
     - [대화형(채팅)으로 만들 때](#대화형채팅으로-만들-때)
     - [제공사별 대화 API 모양](#제공사별-대화-api-모양)
     - [실제 서비스는 무엇을 보내나: "다 보내기"가 아니라 "맥락 조립"](#실제-서비스는-무엇을-보내나-다-보내기가-아니라-맥락-조립)
     - [나(또는 우리 서비스)에게 맞춘 AI는 어떻게 만드나](#나또는-우리-서비스에게-맞춘-ai는-어떻게-만드나)
     - [AI 비용 어림하기](#ai-비용-어림하기-2026-12-기준-추정)
     - [비용을 줄이는 방법](#비용을-줄이는-방법-효과-큰-순)
     - [Haiku + effort low로 하면](#haiku--effort-low로-하면)
     - [응답 속도](#응답-속도-추정)
     - [진짜 위험은 평소 사용이 아니라 남용입니다](#진짜-위험은-평소-사용이-아니라-남용입니다)
     - [앱까지 답을 보내는 길](#앱까지-답을-보내는-길)
   - [서버 (Spring Boot)](#서버-spring-boot)
     - [골격 파일 둘러보기](#골격-파일-둘러보기-2026-12-14)
     - [요청 하나가 지나가는 길 (POST /ai/chat)](#요청-하나가-지나가는-길-post-aichat)
     - [Spring을 앱 구조에 빗대기](#spring을-앱-구조에-빗대기)
     - [통신 방식: HTTP, SSE, WebSocket](#통신-방식-http-sse-websocket)
     - [앱 쪽 처리: 지금 Room 흐름과 같고, 출처만 네트워크](#앱-쪽-처리-지금-room-흐름과-같고-출처만-네트워크)
     - [한도는 왜 "예약 → 확정"인가](#한도는-왜-예약--확정인가)
     - [서버는 상태를 갖지 않는다(stateless)](#서버는-상태를-갖지-않는다stateless)
     - [웹 스택: MVC + 가상 스레드 vs WebFlux + 코루틴](#웹-스택-mvc--가상-스레드-vs-webflux--코루틴)
     - [앱과 서버의 DTO: 공유할까, 따로 둘까](#앱과-서버의-dto-공유할까-따로-둘까)
     - [Gradle: 같은 빌드 vs 별도 빌드](#gradle-같은-빌드-vs-별도-빌드)
     - [서버 코드는 어떤 IDE로?](#서버-코드는-어떤-ide로)
     - [Flyway: DB 구조의 변경 이력](#flyway-db-구조의-변경-이력)
   - [서버 배포 (AWS)](#서버-배포-aws)
     - [한 줄 비교](#한-줄-비교)
     - [EC2로 하면 배우는 것 (바닥)](#ec2로-하면-배우는-것-바닥)
     - [ECS로 하면 배우는 것 (실무 배포)](#ecs로-하면-배우는-것-실무-배포)
     - [달팸에서 주의할 점 (둘 다)](#달팸에서-주의할-점-둘-다)
     - [EC2에서도 Docker를 쓸 수 있다](#ec2에서도-docker를-쓸-수-있다)
     - [실무에서 ECS(컨테이너 관리 서비스)를 많이 쓰는 이유](#실무에서-ecs컨테이너-관리-서비스를-많이-쓰는-이유)
     - [규모가 커지면 직접 만드는 게 더 싸지 않나?](#규모가-커지면-직접-만드는-게-더-싸지-않나)
     - [AI가 있으면 직접 운영이 충분히 싸지지 않나?](#ai가-있으면-직접-운영이-충분히-싸지지-않나-2026-12-20)
     - [EC2의 역할과 DB를 두는 곳](#ec2의-역할과-db를-두는-곳-2026-12-23)
3. [ADR과 실제 코드가 다른 점](#3-adr과-실제-코드가-다른-점)
4. [질문 기록](#4-질문-기록)
5. [다음에 비교해 볼 것](#5-다음에-비교해-볼-것)

---

## 1. 분야별 비교: 올드 방식 → 지금 선택

> 읽는 법: **올드**는 예전 Android에서 흔히 쓰던 방식, **대안**은 지금도 쓸 만한 다른 선택지, **선택**은 달팸이 고른 것입니다.
> 달팸은 KMP라서 "Android 전용(JVM 전용)이면 `commonMain`에서 못 쓴다"는 이유가 자주 나옵니다.

### 1-1. 플랫폼 (ADR 0001)

| 구분 | 방식 | 특징 / 고르지 않은 이유 |
|---|---|---|
| 올드 | Android 네이티브만 | iOS를 낼 때 처음부터 다시 만들어야 함 |
| 대안 | Flutter, React Native | Kotlin 공부라는 목적과 맞지 않음 |
| 대안 | KMP + 플랫폼별 UI(SwiftUI) | Mac 없이는 iOS UI를 못 만들고, UI를 두 벌 관리해야 함 |
| **선택** | **KMP + Compose Multiplatform** | UI까지 공유. Windows에서도 대부분 작성·테스트 가능 |

### 1-2. 아키텍처: 계층을 어떻게 나누나 (ADR 0006)

| 구분 | 방식 | 특징 / 고르지 않은 이유 |
|---|---|---|
| 올드 | `app` 모듈 하나, Activity가 DB·네트워크까지 | 테스트 불가, 화면이 바뀌면 로직도 같이 바뀜 |
| 대안 | 모듈 하나 + 계층별 패키지(`domain/`, `data/`) | 흔한 입문 구조. 하지만 폴더만 나뉠 뿐 `domain`에서 Room을 import해도 빌드가 통과함 |
| 대안 | 모듈 하나 + 기능별 패키지 | 응집도는 좋지만 의존 방향을 강제하지 못함 |
| 대안 | 기능 × 계층 모듈(Now in Android) | 팀이 크거나 빌드가 느릴 때 이득. 혼자 하는 초기엔 설정 비용이 큼 |
| **선택** | **계층별 Gradle 모듈(`domain`/`data`/`shared`)** | 의존 방향을 어기면 **컴파일 에러**. 규칙을 사람이 아니라 컴파일러가 지킴 |

모듈 안 패키지는 **기능 → 계층** 순서입니다(`domain/cycle/usecase/...`).

| 구분 | 방식 | 특징 |
|---|---|---|
| 대안 | 계층별(`model/`, `usecase/`) | 파일이 적을 땐 간단. 기능이 늘면 한 폴더에 관계없는 파일이 쌓임 |
| 대안 | 기능별, 하위 폴더 없음 | 파일이 10개를 넘으면 찾기 어려움. 작은 기능엔 이 형태 그대로 씀 |
| **선택** | **기능 → 계층** | 기능 하나를 고칠 때 한 폴더 안에서 끝남 |

### 1-3. UseCase를 어떻게 쓰나 (ADR 0006)

| 구분 | 방식 | 특징 / 고르지 않은 이유 |
|---|---|---|
| 대안 | 로직이 있을 때만 UseCase (Google 가이드: domain 계층은 선택) | 실용적이지만 "이건 UseCase가 필요한가"를 매번 판단해야 함 |
| 대안 | UseCase 없이 Repository만 (계층형 MVVM) | 계산 로직이 ViewModel에 쌓임 |
| 대안 | 기능별 묶음 클래스(`CycleInteractor`) | 클래스가 커지고 의존성이 늘어남 |
| **선택** | **ViewModel은 항상 UseCase를 거침** | 기준이 단순함. 대신 값을 전달만 하는 UseCase도 생김 |

- **가져올 데이터가 없으면 UseCase도 없다** (2026-12-13, `QaViewModel`): 이 규칙은 "데이터는 UseCase를 거쳐서만 가져온다(Repository를 직접 쓰지 않는다)"는 뜻입니다. 여성 건강 상식 Q&A는 앱에 들어 있는 고정 문구(문자열 리소스)이고, ViewModel이 들고 있는 건 "어떤 질문이 펼쳐졌나"라는 화면 상태뿐입니다. 그래서 `QaViewModel`은 아무것도 주입받지 않습니다.
  - 질문 목록을 돌려주기만 하는 `GetQaTopicsUseCase`를 만들면 `domain`이 화면 문구 목록을 알게 됩니다. 규칙을 지키려다 계층이 섞이는 셈이라 만들지 않았습니다.
  - 글을 서버나 DB에서 받게 되면 그때 `ObserveHealthArticlesUseCase` 같은 UseCase를 만들어 주입합니다. "단순 조회도 UseCase를 만든다"는 이때 적용됩니다.

### 1-4. 비동기 (ADR 0007)

| 구분 | 방식 | 특징 / 고르지 않은 이유 |
|---|---|---|
| 올드 | 콜백, `AsyncTask` | 콜백 중첩, 취소·에러 처리가 흩어짐. `AsyncTask`는 삭제됨 |
| 대안 | RxJava | 강력하지만 학습 비용이 크고 KMP 미지원. Room 3는 코루틴 API만 제공 |
| **선택** | **코루틴** (`suspend` = 한 번 받는 결과, `Flow` = 계속 바뀌는 데이터) | Room 3·DataStore·Ktor가 모두 코루틴 기반 |

### 1-5. UI 상태 (ADR 0007)

| 구분 | 방식 | 특징 / 고르지 않은 이유 |
|---|---|---|
| 올드 | MVP | Presenter가 View를 직접 호출. "상태가 UI를 결정한다"는 Compose 방식과 안 맞음 |
| 올드 | 값마다 `LiveData` | 로딩·데이터·에러가 따로 있어 서로 어긋날 수 있음. Android 전용 |
| 대안 | MVI 프레임워크(Orbit, MVIKotlin) | 규칙이 엄격해 좋지만 이 규모엔 과함 |
| **선택** | **UDF: `UiState` 하나 + `StateFlow`** | 화면은 항상 일관된 상태 하나만 그림. 테스트하기 쉬움 |

### 1-6. 라이브러리 (ADR 0008)

| 분야 | 올드 | 대안 | **선택** |
|---|---|---|---|
| 로컬 DB | `SQLiteOpenHelper` 직접 사용 (SQL·변환을 손으로, 컴파일 검사 없음) | Room 2.x, SQLDelight(SQL 먼저 쓰고 코드 생성), Realm(앞날 불투명) | **Room 3** — KMP 중심, KSP 전용, 모든 API가 코루틴 |
| DI | 직접 생성·싱글턴 (테스트에서 가짜로 바꾸기 어려움) | Dagger 2 / Hilt(실무 표준, KMP 미지원), Metro(컴파일 타임, KMP 지원, 1순위 대안), kotlin-inject | **Koin + Compiler Plugin** (어노테이션 방식) |
| 화면 이동 | Fragment + Navigation XML | Navigation Compose 2.x(백스택을 라이브러리가 숨김), Voyager, Decompose | **Navigation 3** — 백스택을 내가 가진 리스트로 관리 |
| 설정 저장 | `SharedPreferences` (동기 API, 메인 스레드를 막을 수 있음, Android 전용) | — | **DataStore** |
| 네트워크 | — | Retrofit + OkHttp (실무 표준, JVM 전용) | **Ktor Client** (+ Retrofit 같은 선언 방식이 필요하면 Ktorfit) |
| 직렬화 | Gson (Kotlin null 안전성 무시) | Moshi (JVM 전용) | **kotlinx-serialization** |
| 날짜 | `Date`, `Calendar` | `java.time` (JVM 전용) | **kotlinx-datetime** + `kotlin.time.Instant` |
| 테스트 대역 | Mockito (JVM 전용) | MockK (KMP 지원 제한적) | **Fake 객체** (Google도 권장), 꼭 필요하면 Mokkery |

### 1-7. 협업과 운영 (ADR 0003, 0004, 0005)

| 분야 | 대안 | **선택** | 이유 |
|---|---|---|---|
| 브랜치 전략 | GitHub Flow(단순), Trunk-based(feature flag 관리 비용) | **Git Flow** | 스토어 심사 중 병행 개발, 출시 버전 핫픽스를 브랜치로 구분 |
| 머지 방식 | — | `feature/*` → `develop`은 **Squash**, `release`/`hotfix` → `main`은 **Merge commit** | release를 Squash하면 `main`과 `develop` 이력이 어긋나 다음 머지에서 충돌 |
| 저장소 구성 | 앱·서버 저장소 분리 | **모노레포** (0003) | 혼자 개발하는 규모라 저장소 하나가 관리하기 쉬움 |
| 앱·서버 DTO | 공유 KMP 모듈(0003의 처음 계획), OpenAPI 코드 생성 | **각자 정의 + JSON 예시 테스트** (0011) | 서버를 실무 Spring 방식(Jackson)으로 공부. 공유 모듈은 옛 앱과의 호환을 못 잡음. 자세히는 [서버 (Spring Boot)](#서버-spring-boot) |
| 서버 프로젝트 | 루트 빌드에 `include(":server")` | **독립 Gradle 빌드** (0011) | Spring Initializr로 만든 일반 프로젝트와 같은 모양. Android Studio에서 `server/`만 따로 연다 |
| 데이터 저장 위치 | 처음부터 서버 동기화 | **기기 로컬만** | 건강 정보는 민감정보. 서버에 두면 동의·암호화·파기·유출 대응 책임이 생김 |

---

## 2. 개념 정리

### 아키텍처

- **의존성은 안쪽(비즈니스 규칙)으로만 향한다.** 클린 아키텍처의 핵심 규칙 하나.
  `androidApp → shared → domain`, `shared → data → domain`. `domain`은 아무것도 모릅니다.
- **의존성 역전**: `domain`이 `PeriodRepository` **인터페이스**를 정하고, `data`가 `PeriodRepositoryImpl`로 **구현**합니다. 그래서 `domain`은 Room을 몰라도 됩니다.
- **`internal`로 구현 숨기기**: `PeriodRepositoryImpl`, `PeriodDao`, `DalfamDatabase`는 전부 `internal`입니다. `data` 밖에서는 Koin 모듈(`DataModule`)과 인터페이스로만 씁니다.
- **패키지는 의존을 막지 못한다.** Kotlin에는 package-private이 없습니다. 패키지는 찾기 쉽게 하는 용도이고, 의존을 막는 건 모듈의 몫입니다.
- **계층마다 자기 모델을 쓴다**: `PeriodEntity`(data, Room) ↔ `Period`(domain) ↔ `HomeUiState`(shared). 변환 함수(`toDomain()`, `toEntity()`)는 바깥 계층인 `data`에 둡니다.
- **domain은 "무엇이 참인가", 화면은 "무엇을 보여 주나"**: 달력 예측(2026-12-13)에서 `PeriodCalendar`는 한 날짜가 생리 기간이면서 가임기일 수도 있게 집합을 겹쳐 담습니다. 한 칸에 무엇을 앞세울지(기록 > 예정 > 배란 예상 > 가임기)는 `CalendarScreen`의 `DayMark`가 정합니다. 표시 순서는 디자인이 바뀌면 같이 바뀌는 것이라 domain에 두지 않습니다.
- **UseCase 재사용**: 달력 예측은 홈 화면과 같은 `PredictCycleUseCase`를 씁니다. 계산 규칙(배란 예상 기간 = 예정일 − 16일 ~ − 12일)이 한 곳에만 있어서, 홈과 달력이 서로 다른 날짜를 말할 일이 없습니다.
  - 세 주기를 내다볼 때는 `generateSequence(첫 예측) { 앞 예측 -> predictCycle(앞 예측.nextPeriodStart) }.take(3)`을 썼습니다. 앞 결과로 다음 값을 만드는 반복을 `for`와 가변 변수 없이 쓰고, 필요한 만큼만(`take`) 계산합니다.

### 코루틴

- **main-safe**: 스레드 전환은 `data`가 책임집니다. `PeriodRepositoryImpl`이 `withContext(ioDispatcher)`·`flowOn(ioDispatcher)`로 바꾸고, 부르는 쪽은 그냥 부릅니다.
- **Dispatcher 주입**: `Dispatchers.IO`를 코드에 직접 쓰지 않고 Koin으로 넣어 줍니다. 테스트에서 테스트용 Dispatcher로 바꾸기 위해서입니다.
- **`viewModelScope`**: ViewModel이 버려지면 그 안의 코루틴이 자동으로 취소됩니다. `GlobalScope`와 운영 코드의 `runBlocking`은 금지입니다.
- **`runCatching`은 코루틴 안에서 쓰지 않는다**: `CancellationException`(취소 신호)까지 잡아 버려서 취소가 제대로 안 됩니다.

### UDF와 ViewModel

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

**DSL → 어노테이션 → Hilt 비교**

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

**겪은 함정 (Koin Compiler Plugin 1.2.1, Kotlin 2.4.21, 2026-11-23)**

1. **expect/actual 모듈 클래스를 `includes`에 넣으면 안쪽 정의를 못 본다.** 공통 코드의 `@Module expect class PlatformModule`을 `includes`에 넣었더니, `actual` 쪽에 적은 DB 빌더를 "없다"고 했습니다. 플러그인은 정의가 하나도 없는 `expect` 쪽을 읽습니다. 그래서 플랫폼 모듈(`DataPlatformModule`)에 `@Configuration`을 붙였습니다. `@KoinApplication`이 클래스패스에서 알아서 찾아 넣으니 공통 코드에서 이름을 부를 필요가 없습니다.
2. **iOS 테스트 컴파일에서만 `@ComponentScan`으로 찾은 클래스를 못 본다.** `internal`이든 `public`이든 마찬가지였고, Android·jvm 테스트와 iOS **메인** 컴파일은 정상이었습니다. 앱 코드는 문제가 없으니 클래스 어노테이션은 그대로 두었습니다. Koin 조립 테스트 2개만 iOS에서 빠지도록 옮겼습니다(`DataModuleTest` → `data/src/jvmTest`, `AppModulesTest` → `shared/src/androidHostTest`). 플러그인이 고쳐지면 `commonTest`로 되돌립니다. 이 문제는 Windows 탓이 아니라 컴파일러 플러그인 문제라서, Mac에서도 똑같이 일어납니다.
3. **Kotlin 버전 경고**: Kotlin 2.4.21은 플러그인이 검증한 버전(2.4.20까지)보다 새로워서 빌드마다 경고가 뜹니다. 빌드는 됩니다. Kotlin을 올릴 때는 플러그인 지원 버전을 먼저 확인합니다.

### Navigation 3

> 2026-11-29 기준 `navigation3-ui` 1.2.0, `lifecycle-viewmodel-navigation3` 2.11.0. 달팸 화면: 홈 → 지난 기록(`Route.History`) → 뒤로.

**한 줄 요약: 백스택은 내가 가진 리스트이고, 화면은 그 리스트를 그린 결과다.** Compose의 "상태가 UI를 결정한다"를 화면 이동에도 적용한 것입니다.

**세 방식 비교**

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

**호환성과 실무에서의 위치**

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

### Compose 화면 구조

- **화면은 함수 호출이다.** 화면이 바뀐다는 건 `NavDisplay`가 부르는 Composable 함수가 `HomeScreen()`에서 `HistoryScreen()`으로 바뀐다는 뜻입니다. Activity는 하나(`MainActivity`)뿐이고 그 안에서 함수만 갈아 끼웁니다(single-activity).
  - Fragment 시절에는 화면마다 Fragment **객체**가 있고, 자기 생명주기(`onCreateView`, `onDestroyView`…)를 갖고, XML을 inflate하고, `FragmentTransaction`으로 바꿔 끼웠습니다. Compose에는 그런 객체가 없습니다.
- **함수가 화면에서 빠지면 그 안의 `remember` 값은 사라진다.** 그래서 지난 기록에 갔다 와도 홈 화면 상태가 남아 있으려면 무언가가 대신 보관해야 합니다. 그 역할을 하는 게 Navigation 3의 데코레이터입니다([Navigation 3](#navigation-3)).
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

### 주기 예측과 피임

- **달팸의 계산 (`PredictCycleUseCase`, 2026-12-13 하루 → 기간으로 바꿈)**: 배란 예상 기간 = 다음 예정일 − 16일 ~ − 12일(황체기 14 ± 2일), 가임기 = 그 시작 − 5일 ~ 끝 + 1일. 28일 주기면 8~18일째, 11일입니다. 처음엔 배란일 하루(예정일 − 14일)에 가임기 7일이었습니다.
  - 그래도 예정일은 **평균** 주기로 구합니다. 주기가 평균보다 짧은 달에는 실제 배란이 이 창보다 앞에 올 수 있습니다.
- **예측이 어긋나는 이유**
  - 배란 후 다음 생리까지(황체기)는 "약 14일"이지만 사람·달마다 대략 10~16일로 흔들립니다.
  - 정자는 몸 안에서 최대 5일쯤 살아서, 배란 며칠 전 관계로도 임신할 수 있습니다.
  - 주기가 규칙적인 사람도 가임기가 매달 같은 날에 오지 않습니다. 스트레스, 병, 출산 후, 수유 중, 호르몬 피임을 막 끊었을 때는 더 크게 흔들립니다.
- **배란일도 사실은 기간이다**: 황체기가 흔들리니 배란일을 하루로 콕 집는 건 실제보다 정확한 척하는 것입니다. 그래서 위처럼 기간으로 바꿨습니다.
- **사용자가 배란을 알 수 있나**: 느낌만으로는 어렵고, 신호를 모아도 "언제쯤"이지 정확한 시각은 아닙니다.

  | 방법 | 알려 주는 것 | 한계 |
  |---|---|---|
  | 배란통(아랫배 한쪽 통증) | 배란 즈음 | 느끼는 사람이 일부이고, 배란 전후 어느 쪽인지 애매함 |
  | 자궁경부 점액(맑고 잘 늘어남) | 가임기가 다가옴 | 관찰을 익혀야 하고, 감염·약에 따라 달라짐 |
  | 기초체온(아침 기상 직후, 0.2~0.5℃ 오름) | 배란이 **끝났음** | 지난 뒤에야 앎. 수면·음주·감기에 흔들림 |
  | 배란 테스트기(LH 급증) | 24~36시간 안에 배란할 것 | 정자 5일 생존을 생각하면 너무 늦게 알려 줌. 배란이 실제로 됐는지는 모름 |
  | 초음파(병원) | 난포 크기, 배란 여부 | 가장 정확하지만 병원에 자주 가야 함 |

  - 여러 신호를 함께 보면(증상체온법) 정확도가 크게 올라갑니다. 앱이 체온·점액·테스트기 결과를 기록받으면 예측을 보정할 수 있지만, 그만큼 민감한 건강 데이터가 늘어납니다(ADR 0002).
- **원리는 단순하다: 정자와 난자가 만나야 임신한다.** 난자는 배란 후 12~24시간, 정자는 몸 안에서 최대 5일 삽니다. 그래서 실제로 임신할 수 있는 날은 **배란 전 5일 + 배란일, 약 6일**뿐입니다. 배란일을 정확히 안다면 그 밖의 날에는 생물학적으로 만날 수 없습니다.
  - 어려운 건 생물학이 아니라 **배란일을 미리 모른다**는 점입니다. 6일이라는 길이는 정해져 있는데, 그 6일이 이번 달 언제인지가 매달 움직입니다. 날짜 예측은 이걸 지난 주기로 짐작할 뿐입니다.
- **100% 안전한 기간은 없다 (날짜 예측만으로는)**
  - 예측은 **지난** 주기로 이번 주기를 짐작하는 것입니다. 이번 달에 배란이 일찍 오거나 늦게 오면(스트레스, 병, 이동) 지난 기록은 그걸 모릅니다.
  - 주기가 규칙적인 여성들을 조사한 연구(Wilcox 외, BMJ 2000)에서도, 생리 중을 포함해 거의 모든 날에 누군가는 가임기였습니다.
  - 생리 기간도 안전하지 않습니다. 주기가 짧으면 생리 끝 무렵 관계 후 정자가 살아 있는 동안 배란이 올 수 있습니다.
  - 위험이 아주 낮아지는 구간은 배란이 **끝난 것을 확인한 뒤**(기초체온이 사흘 넘게 오른 상태 등)부터 다음 생리까지입니다. 이건 예측이 아니라 관찰로 아는 것이라, 날짜 기록만 하는 앱은 알 수 없습니다.
  - 피임법 자체도 100%는 없습니다. 위험을 얼마나 낮추느냐의 차이입니다.
- **보수적인 달력법은 따로 있다**: 오기노식은 지난 6~12주기 중 **가장 짧은** 주기 − 18일부터 **가장 긴** 주기 − 11일까지를 피합니다. 표준일법(Standard Days Method)은 주기가 26~32일인 사람만 쓰고 8~19일째(12일)를 피합니다. 평균 하나만 쓰는 달팸 방식보다 피하는 날이 깁니다.
- **실패율(1년 동안 100명 중 임신하는 수, 대략)**

  | 방법 | 실제 사용 | 완벽 사용 |
  |---|---|---|
  | 달력·주기 기반 방법 | 약 12~24명 | 약 5명 |
  | 기초체온 + 자궁경부 점액 관찰(증상체온법) | 방법·연구마다 차이 큼 | 1~2명 미만 |
  | 콘돔 | 약 13명 | 약 2명 |
  | 경구 피임약 | 약 7명 | 1명 미만 |
  | 자궁 내 장치(IUD) | 1명 미만 | 1명 미만 |

  "실제 사용"이 중요합니다. 달력법은 계산 실수나 가임기에 피임 없이 관계하는 경우까지 포함하면 실패가 많습니다.
- **앱 입장 (2026-12-13 결정)**: 앱은 가임기를 **사실 그대로, 중립적으로** 알려 줍니다. 사용자가 임신을 원하는지 피하는지 앱은 모르기 때문입니다.
  - 그래서 "피임에 신경 쓰세요"(피하려는 사람 기준)도, "이때 시도해 보세요"(원하는 사람 기준)도 쓰지 않습니다.
  - 다만 "가임기가 아니니 안전해요"처럼 예측이 틀리면 바로 해가 되는 말은 어느 쪽으로도 쓰지 않습니다.
  - 달력 문구: "가임기는 임신 가능성이 높은 때예요. 평균 주기로 계산한 예상이에요." 처음의 "피임 수단으로 쓰지 마세요"는 막기만 하고 돕지 않았고, 두 번째 "특히 피임에 신경 써 주세요"는 사용자를 피임하려는 사람으로 가정해서 바꿨습니다.
  - 자세한 설명(배란은 왜 정확히 모르나 등)은 화면 문구에 다 넣지 않고, 사용자가 찾아볼 수 있는 Q&A(여성 건강 상식, 홈의 "궁금한 것") 화면에 둡니다(2026-12-13, `QaScreen`). Q&A 글도 같은 원칙이라 "가임기가 아니면 안전한가요?" 대신 "가임기가 아닌 날엔 임신이 안 되나요?"처럼 묻고 사실만 답합니다.
  - 피임 효과를 내세우는 앱(예: 기초체온을 쓰는 Natural Cycles)은 의료기기로 허가를 받습니다. 그런 기능을 넣으려면 ADR과 규제 검토가 먼저입니다.

### KMP

- **`expect` / `actual`**: 공통 코드에 "이런 게 있다"(`expect`)고 선언하고, 플랫폼별로 실제 구현(`actual`)을 둡니다. 예: DB 빌더(`dalfamDatabaseBuilder`). Koin 모듈은 expect/actual 대신 `@Configuration`을 씁니다([함정 1](#koin-annotations-compiler-plugin)).
- **플랫폼마다, 메인/테스트마다 따로 컴파일된다**: 같은 코드라도 Android 메인, Android 테스트, iOS 메인, iOS 테스트가 각각 컴파일됩니다. 한 곳만 깨질 수 있습니다. Windows에서도 iOS 코드 **컴파일**은 되므로(`allTests`가 iOS 테스트까지 컴파일함) 문제를 미리 잡을 수 있습니다. 링크와 실행은 Mac이 있어야 합니다.
- `DalfamDatabaseConstructor`처럼 **라이브러리 컴파일러가 `actual`을 생성**해 주는 경우도 있습니다(Room).
- **`commonMain`에서 `java.*` 금지**: iOS에서는 JVM이 없습니다. 그래서 `java.time` 대신 kotlinx-datetime을 씁니다.

### Room 3

- **DAO**: 계속 지켜볼 것은 `Flow`(`observeAll`), 한 번 하는 것은 `suspend`(`insert`, `getAll`).
- **`BundledSQLiteDriver`**: SQLite를 앱에 같이 묶어 Android·iOS가 같은 SQLite를 씁니다.
- **`setQueryCoroutineContext`**: 쿼리를 어느 Dispatcher에서 돌릴지 정합니다. 주입받은 IO Dispatcher를 넘깁니다.
- **`exportSchema = true`**: 스키마를 `data/schemas/`에 JSON으로 내보내 커밋합니다. 스키마를 바꾸면 `version`을 올리고 마이그레이션을 추가합니다.
- **`@ColumnTypeConverters`**: `LocalDate`처럼 DB가 모르는 타입을 저장할 수 있는 타입으로 바꿉니다.

### DataStore

달팸은 생리 기록은 Room, 설정값(평소 주기·생리 기간)은 DataStore에 둡니다(2026-12-13, `datastore-preferences-core` 1.3.0). 목록·검색이 필요한 데이터는 DB, 키 몇 개짜리 설정은 DataStore가 맞습니다.

**SharedPreferences와 비교**

| | SharedPreferences (올드) | Preferences DataStore (지금) |
|---|---|---|
| 플랫폼 | Android 전용 | KMP(commonMain). iOS도 같은 코드 |
| 읽기 | `prefs.getInt("key", 28)` 동기 호출. 첫 호출이 메인 스레드에서 파일을 읽어 버벅일 수 있음 | `dataStore.data: Flow<Preferences>`. 바뀌면 새 값이 저절로 옴 |
| 쓰기 | `edit().putInt().apply()`(언제 끝나는지 모름) / `commit()`(메인 스레드를 막음) 중 고르기 | `dataStore.edit { }` 하나. `suspend`라 끝날 때까지 기다리고, 블록 하나가 통째로 저장됨(트랜잭션) |
| 실패 | 조용히 실패하기도 함 | 읽기 실패는 Flow의 `IOException`으로 옴 → `catch`로 처리 |
| 키 | 문자열. Int 자리에 String을 넣어도 컴파일됨 | `intPreferencesKey("...")`처럼 **타입이 붙은 키**. 잘못 넣으면 컴파일 에러 |
| 변경 감지 | `OnSharedPreferenceChangeListener` 등록·해제 | 그냥 Flow 구독 |

**Preferences DataStore vs Typed(Proto) DataStore**

| | Preferences | Typed (`DataStore<T>`) |
|---|---|---|
| 저장 모양 | 키-값 묶음 | 내가 만든 클래스 하나(`data class Settings(...)`) 통째로 |
| 직렬화 | 라이브러리가 함 | `Serializer<T>`를 직접 씀(kotlinx-serialization JSON, protobuf 등) |
| 좋은 점 | 준비할 게 없음. 키 몇 개면 충분 | 값 사이 규칙(둘 다 있어야 함 등)을 타입으로 표현. 기본값을 한 곳에 둠 |
| 달팸 | ✅ 값 2개라 이쪽 | 설정이 많아지고 서로 엮이면 고려 |

**달팸에서 쓰는 법과 주의점**

- **파일 하나에 DataStore 하나**: 같은 파일에 DataStore를 두 개 만들면 서로 덮어쓰지 않도록 라이브러리가 예외를 던집니다. 그래서 Koin에 `@Singleton`으로 하나만 등록합니다(`DataModule.preferencesDataStore`). 테스트에서 "앱을 껐다 켠" 상황을 흉내 낼 때도 앞의 것을 먼저 닫습니다(scope `cancel`).
- **파일 경로는 플랫폼마다**: Room DB 빌더와 같은 방식입니다. Android는 `context.filesDir`, iOS는 Application Support 폴더. 각 `DataPlatformModule`이 `PreferencesFile`을 만들고, 공통 코드가 `PreferenceDataStoreFactory.createWithPath`로 DataStore를 만듭니다. 경로는 `okio.Path`입니다(KMP용 파일 라이브러리).
- **스레드**: DataStore를 만들 때 넘기는 `CoroutineScope`(주입받은 IO Dispatcher)에서 파일을 읽고 씁니다. 그래서 Repository에서 `withContext`를 따로 쓰지 않습니다.
- **null(모름)은 키를 지워서 표현**: `prefs[key]`는 키가 없으면 null을 돌려줍니다. 0이나 -1 같은 "없음 표시 값"을 넣지 않습니다.
- **`catch`는 `IOException`만**: 파일을 못 읽으면 빈 설정으로 계속 가고, 다른 예외(코루틴 취소 포함)는 다시 던집니다(ADR 0007, `CancellationException`을 삼키지 않는다).
- **기록이 설정보다 우선**: `CalculateCycleStatsUseCase`가 `기록 평균 ?: 사용자 설정 ?: 기본값(28/5)` 순으로 고릅니다. 실제 기록이 기억보다 정확하기 때문입니다. 그래서 설정은 기록이 모자란 처음에만 영향을 줍니다.

### 예정일 알림

달팸은 "다음 예정일 N일 전 오전 9시" 알림을 **그 시각 하나를 미리 예약**하는 방식으로 보냅니다(2026-12-13, ADR 0009). 기록·설정이 바뀌면 다시 계산해 덮어씁니다.

**Android에서 시각을 정해 일을 시키는 방법**

| | AlarmManager 정확하지 않은 알람 (달팸) | AlarmManager 정확한 알람 | WorkManager |
|---|---|---|---|
| 호출 | `setAndAllowWhileIdle` | `setExactAndAllowWhileIdle` | `OneTimeWorkRequest` + `setInitialDelay` |
| 권한 | 없음 | Android 14부터 `SCHEDULE_EXACT_ALARM` 기본 거부 | 없음 |
| 정확도 | 시스템이 묶어서 보냄. 에뮬레이터에서 허용 범위 1시간(`window=+1h`) | 분 단위 | 자주 안 여는 앱은 몇 시간 늦을 수 있음 |
| 재부팅 | 사라짐 → `BOOT_COMPLETED` 리시버로 직접 다시 예약 | 같음 | 라이브러리가 다시 예약 |
| 맞는 일 | 사용자가 보는 "몇 시 알림" | 알람시계·캘린더 | 미뤄도 되는 백그라운드 작업(동기화, 업로드) |

**흐름**

```
기록·평소 주기·알림 설정(Flow) → ObservePeriodReminderUseCase(domain, 계산)
  → PeriodReminderSync(shared, 앱 범위) → ReminderScheduler
       ├ Android: AlarmManager → (그 시각) ReminderAlarmReceiver → 알림
       └ iOS: UNUserNotificationCenter + UNCalendarNotificationTrigger
```

**알게 된 것**

- **알람이 사라지는 때**: 재부팅, 강제 종료(설정 → 앱 → 강제 종료), 시간대 변경 후 어긋남. 강제 종료된 앱은 사용자가 다시 열기 전까지 `BOOT_COMPLETED`·`TIME_SET` 같은 방송도 받지 못합니다. 그래서 "앱을 열 때마다 다시 예약"(`initKoin` → `PeriodReminderSync.start()`)이 마지막 안전망입니다.
- **리시버는 짧게**: `onReceive`는 메인 스레드에서 10초 안에 끝나야 하고, 끝나면 프로세스가 정리될 수 있습니다. 코루틴 일이 남았으면 `goAsync()`로 받은 `PendingResult`를 일이 끝난 뒤 `finish()`합니다(`ReminderRescheduleReceiver`). 알람 리시버는 문구를 예약할 때 Intent에 담아 둬서 코루틴 없이 바로 끝납니다.
- **`PendingIntent`가 같은지**: 같은 컴포넌트·action·requestCode면 같은 것으로 봅니다. extras는 비교하지 않습니다. 그래서 `FLAG_UPDATE_CURRENT`로 예약을 덮어쓰고, extras 없이 만든 PendingIntent로도 `cancel`할 수 있습니다. `FLAG_IMMUTABLE`은 Android 12부터 필수입니다.
- **시스템 방송과 `exported="false"`**: 시스템이 보내는 방송(`BOOT_COMPLETED` 등)은 `exported="false"` 리시버도 받습니다. 다른 앱이 우리 리시버를 부를 수 없게 막는 것이 기본입니다.
- **알림 권한(Android 13+)**: `POST_NOTIFICATIONS`는 런타임 권한이라 화면에서 `rememberLauncherForActivityResult(RequestPermission())`로 묻습니다. 권한 창은 플랫폼 UI라 ViewModel이 아니라 화면(`expect fun rememberNotificationPermissionState`)이 처리하고, 결과만 행동으로 넘깁니다. 두 번 거부하면 창이 다시 뜨지 않습니다.
- **잠금 화면**: `VISIBILITY_PRIVATE` + `setPublicVersion`으로 잠금 화면에는 "새 알림이 있어요"만 보입니다. 본문에도 "생리"라는 말을 쓰지 않습니다. iOS는 알림마다 정할 수 없고 사용자의 미리보기 설정을 따릅니다.
- **채널(Android 8+)**: 사용자가 알림 종류별로 끄거나 소리를 바꾸는 단위입니다. 같은 ID로 다시 만들면 이름만 바뀌고 사용자가 바꾼 설정은 남습니다.
- **에뮬레이터에서 시각 바꿔 확인하기**: `adb shell settings put global auto_time 0` → `adb shell cmd alarm set-time <밀리초>`로 알림 직전으로 옮기고, `adb shell dumpsys alarm`(예약 확인)·`dumpsys notification`(알림 확인)으로 봅니다. `cmd alarm set-timezone`으로 시간대 변경 리시버도 시험할 수 있습니다. 끝나면 `auto_time 1`.

### 테스트

- **Fake 객체**: `FakePeriodRepository`, `InMemoryPeriodRepository`처럼 인터페이스를 메모리로 구현해 씁니다. mock 라이브러리 없이도 됩니다.
- **`DateProvider`**: "오늘"을 주입받게 해서 테스트에서 날짜를 고정합니다. "예정일이 지났을 때" 같은 경우도 오늘만 바꿔서 시험합니다(`ObservePeriodCalendarUseCaseTest`).
- 코루틴은 `runTest`, Flow는 Turbine으로 검증합니다.
- **코루틴을 안 쓰는 ViewModel은 더 간단하게 테스트한다**: `QaViewModel`은 `viewModelScope`도 Flow 변환도 없이 `MutableStateFlow`를 바로 바꿉니다. 그래서 `Dispatchers.setMain`·`runTest`·Turbine 없이 `onAction()`을 부르고 `uiState.value`만 확인합니다(`QaViewModelTest`). `HistoryViewModelTest`는 `stateIn(viewModelScope, ...)`을 쓰므로 `setMain`이 필요합니다.
- **ViewModel은 `setMain` 뒤에 만든다**: `viewModelScope`는 만들어질 때의 `Dispatchers.Main`을 잡습니다. 테스트 클래스의 프로퍼티로 바로 만들면 `@BeforeTest`의 `setMain`보다 먼저 만들어져 값이 흐르지 않습니다. `by lazy`나 함수로 만듭니다(`ReminderSettingsViewModelTest`).
- **파일이 필요한 테스트는 jvmTest에**: DataStore 테스트는 테스트마다 빈 임시 폴더가 필요합니다. 가장 쉬운 방법이 `java.nio.file.Files.createTempDirectory`인데, commonTest에서는 `java.*`를 못 쓰므로 jvmTest에 둡니다(`CyclePreferencesRepositoryImplTest`).

### 프로젝트 운영

- **ADR**(Architecture Decision Record, 아키텍처 결정 기록): 되돌리기 어렵거나 구조에 영향을 주는 결정을 "배경 / 결정 / 고려한 대안 / 결과"로 짧게 남기는 문서입니다. 번호(0006 등)는 일련번호입니다. 코드를 보면 "Room을 쓴다"는 건 알 수 있지만 "왜 SQLDelight가 아니라 Room인지"는 알 수 없어서, 그걸 남깁니다. 결정을 바꿀 때 기존 문서는 고치지 않고 새 번호로 쓴 뒤 "0012로 대체"라고 표시합니다. 한 결정에 한 문서가 원칙이라, 나중에 하나만 바꿀 때(예: Koin → Metro) 그 문서만 대체하면 됩니다.
- **Squash merge 뒤에 이어서 만든 브랜치 옮기기 (`git rebase --onto`)**
  - 상황: A 브랜치(커밋 a1, a2) 위에서 B 브랜치를 이어서 만들었는데, A가 Squash merge로 `develop`에 커밋 하나(A')로 들어갔습니다. git은 a1·a2와 A'가 같은 내용인지 모릅니다. 그래서 B를 그대로 PR로 올리면 a1·a2가 다시 딸려 가서 충돌이 납니다.
  - 해결: `git rebase --onto develop <a2> B`. "a2 다음부터 B 끝까지의 커밋만 떼어서 `develop` 위에 다시 쌓아라"는 뜻입니다. a1·a2는 버려집니다.
  - 주의: 그 사이 `develop`에서 패키지 이동 같은 변화가 있었다면, git 충돌이 안 나도 **컴파일이 깨질 수 있습니다.** 옮긴 뒤에는 꼭 빌드와 테스트를 돌립니다. 달팸에서는 `domain.usecase` → `domain.cycle.usecase` 이동 때문에 import 27줄을 고쳤습니다(2026-11-23).
  - Squash merge를 쓰는 저장소(ADR 0005)에서는 브랜치를 이어서 만들기보다, 앞 PR이 합쳐진 뒤 `develop`에서 새로 갈라지는 편이 단순합니다.
- **Android Studio 버전과 AGP 버전은 짝이 있다**: Android Studio는 자기보다 새로운 AGP를 열지 못합니다. "Latest supported version is AGP 9.3.0" 경고가 이 경우입니다. 2026-11-29 기준 AGP 9.5는 **Rabbit 2 (2026.2.2, stable)** 이상이 필요하고, Quail 3(2026.1.3)은 9.3까지입니다([공식 호환표](https://developer.android.com/studio/releases)).
  - 터미널의 `./gradlew`와 CI는 Android Studio와 상관없이 돌아갑니다. 막히는 건 IDE의 Gradle 동기화, 미리보기, 실행 버튼입니다.
  - AGP를 올릴 때는 Android Studio도 같이 올려야 하는지 먼저 호환표를 봅니다. 반대로 AGP를 낮춰 IDE에 맞추는 건, 이미 CI에서 검증한 버전을 되돌리는 일이라 마지막 수단입니다.
  - AGP 9.5는 Gradle 9.6.0 이상이 필요합니다(달팸은 이미 9.6.0).
- **Android Studio 업데이트는 새로 설치가 아니다**: 프로그램은 같은 폴더(`C:\Program Files\Android\Android Studio`)에서 덮어쓰여 바뀝니다. 같은 버전 안의 패치(Patch 1 → 2)는 Help → Check for Updates로 작은 패치만 받습니다. Quail → Rabbit 같은 버전 변경은 바로 적용할 패치가 없으면 메뉴가 다운로드 페이지로만 안내합니다(2026-11-29 실제로 이랬음). 그때는 설치 파일을 받아 같은 위치에 덮어 설치합니다.
  - 새로 설치처럼 느껴지는 이유는 **설정·캐시 폴더가 버전마다 따로** 생기기 때문입니다(`%APPDATA%\Google\AndroidStudio2026.1.3` 등). 처음 켤 때 이전 설정을 가져올지 묻습니다.
  - 옛 버전의 설정·캐시 폴더는 그대로 남아 용량을 차지합니다. 새 버전이 잘 돌면 지워도 됩니다.
  - SDK·에뮬레이터·Gradle 캐시(`~/.gradle`)는 Android Studio 밖에 있어서 업데이트와 상관없이 남습니다.
- **public 저장소**: 비밀값은 첫날부터 `.gitignore`로 막고 `local.properties`·환경변수로 넣습니다. 커밋 이메일은 GitHub noreply 주소를 씁니다.
- **PC가 여러 대일 때 API 키는 어떻게 옮기나**: `.env`는 커밋하지 않으므로 다른 PC에서 `git pull`을 해도 따라오지 않습니다. PC마다 한 번씩 넣는 것이 정상입니다.

  | 상황 | 보통 하는 방법 |
  |---|---|
  | 혼자, PC 여러 대 | PC마다 키를 따로 발급하고 이름을 붙입니다(`dalfam-집`, `dalfam-노트북`). 하나가 새도 그 키만 끄면 됩니다. 키 하나를 같이 쓰려면 비밀번호 관리자(1Password, Bitwarden 등)에 두고 꺼내 씁니다 |
  | 팀 | 비밀값 관리 도구(1Password, Doppler, AWS Secrets Manager 등)에 두고, 권한이 있는 사람만 받습니다 |
  | CI | GitHub Actions의 Secrets에 넣습니다 |
  | 배포한 서버 | 클라우드의 비밀값 저장소(AWS Secrets Manager 등)에서 환경변수로 넣습니다. 서버에 `.env`를 손으로 복사하지 않습니다 |

  - 저장소에는 값 없이 이름만 적은 `.env.example`을 커밋합니다. 새 PC에서 무엇을 채워야 하는지 알 수 있습니다.
  - 메신저, 이메일, 커밋으로 키를 옮기지 않습니다. 기록에 계속 남습니다. 실수로 올렸다면 지우는 것으로는 부족하고, 그 키를 끄고 새로 발급합니다.

### AI 연결 방식

AI를 앱에 붙이는 방법은 세 가지 질문으로 나눠 보면 정리됩니다. 달팸의 선택은 ADR 0010·0011입니다.

#### 1. 모델이 어디서 도나, 누가 부르나 (구조)

| 방식 | 모습 | 장점 | 단점 |
|---|---|---|---|
| 앱이 AI API를 직접 호출 | 앱 → Claude API | 서버가 필요 없음 | API 키가 앱 파일에 들어가 누구나 꺼내 씀. 한도·비용 통제 불가 |
| **우리 서버가 중계** (달팸) | 앱 → 우리 서버 → Claude API | 키를 숨기고, 한도·프롬프트·로그를 서버가 통제 | 서버를 만들고 운영해야 함 |
| 서버리스 함수 | 앱 → 클라우드 함수(AWS Lambda 등) → AI | 서버를 상시 띄우지 않음, 쓴 만큼 비용 | 구조는 중계와 같고, 운영 방식만 다름 |
| 플랫폼이 중계 대신 | 앱 → Firebase AI Logic 등 → 그 회사 모델 | 서버 없이 키를 숨김 | 고를 수 있는 모델이 그 플랫폼 것으로 제한 |
| 온디바이스 모델 | 기기 안에서 실행(Android Gemini Nano, iOS Foundation Models) | 데이터가 기기를 떠나지 않음, 비용 0 | 작은 모델이라 품질 한계, 지원 기기·언어 제한, Android·iOS가 따로 |

온디바이스는 건강 데이터를 밖으로 안 보낸다는 점에서 달팸(ADR 0002)과 잘 맞는 방향입니다. 지금은 품질과 두 플랫폼을 같은 방식으로 지원하기 어려워 서버 중계를 골랐습니다.

#### 2. 모델을 어떻게 부르나 (호출 방식)

| 방식 | 하는 일 | 예 |
|---|---|---|
| 한 번 요청·응답 | 질문 하나 → 답 하나 | 분류, 요약, 번역 |
| 스트리밍 | 답을 글자 단위로 흘려받음 | 채팅 화면 (달팸의 추가 질문) |
| 구조화 출력 | 정해 둔 JSON 스키마대로만 답하게 함 | 화면에 카드로 그릴 데이터 (달팸의 첫 분석) |
| 도구 사용(tool use) | AI가 "이 함수를 불러 줘"라고 요청하면 내 코드가 실행해 결과를 돌려줌 | 날씨 조회, DB 검색 |
| 에이전트 | AI가 도구를 스스로 골라 여러 단계로 일함 | 코딩 도우미, 조사 보고서 |
| RAG | 내 문서에서 관련 부분을 찾아 질문과 함께 넣음 | 사내 문서 Q&A |
| 배치 | 급하지 않은 요청 여러 개를 한꺼번에, 더 싸게 | 밤사이 대량 분류 |

달팸은 **정해진 데이터(요약 스냅샷)를 맥락으로 둔 대화**입니다. AI가 도구를 고르지 않으므로 에이전트가 아닙니다. 계산은 우리 코드가, 해석과 설명만 AI가 합니다.

#### 3. 코드에서 무엇으로 부르나 (라이브러리)

| 방식 | 장점 | 단점 |
|---|---|---|
| **공식 SDK** (`anthropic-java`, 달팸) | 새 기능(effort, 거절 fallback 등)을 가장 빨리 쓰고, 타입·재시도·스트리밍을 제공 | 그 회사 모델에 묶임 |
| HTTP 직접 호출 | 의존성이 없음 | 스트리밍 파싱, 재시도, 오류 처리를 다 직접 짜야 함 |
| 추상화 프레임워크 (Spring AI, LangChain4j, Koog 등) | 모델 회사를 바꾸기 쉽고, Spring 방식(설정·빈)으로 씀 | 공통 기능 위주라 회사별 새 기능 지원이 늦을 수 있음 |

Spring 실무에서는 Spring AI도 많이 씁니다. 달팸은 ADR 0010의 effort·fallback 같은 Claude 기능을 바로 쓰려고 공식 SDK를 골랐고, `AiClient` 인터페이스 뒤에 두어 나중에 바꿀 수 있게 했습니다.

#### 대화형(채팅)으로 만들 때

핵심 사실 하나: **모델은 대화를 기억하지 않습니다.** 매 턴마다 지금까지의 대화를 다시 읽어야 이어서 답합니다. 그래서 "대화 기록을 누가 들고 있다가 모델에 넘기나"가 설계의 중심입니다.

| 방식 | 기록을 가진 곳 | 장점 | 단점 | 예 |
|---|---|---|---|---|
| A. 앱이 들고 매번 전송 | 앱 | 서버가 단순하고 상태가 없음. 서버에 민감정보가 안 쌓임 | 요청이 턴마다 커짐. 기기를 바꾸면 사라짐. 앱이 기록을 조작할 수 있어 서버 검사 필요 | **달팸**(ADR 0010) |
| B. 우리 서버 DB에 저장 | 우리 DB | 여러 기기에서 이어 보기, 대화 목록, 품질 분석 | 대화 내용 보관 책임(암호화, 파기, 유출 대응) | 일반 채팅 서비스 대부분 |
| C. AI 회사가 보관 | 제공사 | 매번 전체를 보내지 않아 코드가 단순 | 그 회사에 묶임. 보관 기간·정책을 따라야 함. 민감정보가 제공사에 남음 | OpenAI Responses API(`previous_response_id`), Claude Message Threads(beta, 짧은 시간만 보관) |

C도 모델은 매 턴 전체 대화를 다시 읽으므로, 보내는 양은 줄어도 입력 토큰 비용은 대체로 남습니다. 비용은 아래의 캐싱으로 줄입니다.

#### 제공사별 대화 API 모양

| | Claude (Anthropic) | GPT (OpenAI) | Gemini (Google) |
|---|---|---|---|
| 기본 API | Messages API, 상태 없음(매번 전체 전송) | Chat Completions(상태 없음), Responses API(이전 응답 ID로 이어 가기 가능) | `generateContent`, 상태 없음. SDK의 chat 도우미가 앱 쪽에서 기록을 대신 들고 보냄 |
| 앞부분 재사용 비용 절감 | 프롬프트 캐싱(`cache_control`로 지정) | 프롬프트 캐싱(긴 앞부분은 자동) | 컨텍스트 캐싱(명시적·암묵적) |
| 긴 대화 정리 | 서버 측 compaction(beta) | 대화 상태를 서버가 관리하는 기능 | 직접 요약·자르기 |
| 실시간 음성 대화 | (글 대화 위주) | Realtime API | Live API |

이름과 세부는 자주 바뀌므로 쓸 때 각 회사 문서를 확인합니다. 큰 흐름(상태 없는 기본 API + 캐싱 + 선택적 서버 보관)은 세 회사가 비슷합니다.

#### 실제 서비스는 무엇을 보내나: "다 보내기"가 아니라 "맥락 조립"

"다 보낸다"에는 두 가지 뜻이 있습니다.

- **대화 기록 전체**: 네, 보통 다 보냅니다. 모델이 기억하지 못하니 피할 수 없습니다. 길어지면 그때 자르거나 요약합니다(아래 "대화가 길어질 때"). 제공사가 보관하는 방식(C)도 안에서는 매번 다시 읽힙니다.
- **사용자의 데이터 전체**: 아니요. 질문에 필요한 조각만 골라 넣습니다. 이 고르고 붙이는 일을 **맥락 조립**(context engineering)이라고 부르고, 서비스 품질과 비용이 여기서 갈립니다.

매 턴 모델이 받는 것은 대략 이렇게 조립됩니다.

```
[시스템 프롬프트: 역할·규칙]      ← 거의 안 바뀜 → 캐시
[고정 자료: 정책 문서, 스냅샷]    ← 대화 동안 안 바뀜 → 캐시
[이번 질문에 맞춰 찾은 자료]      ← RAG·도구로 그때그때
[지금까지의 대화 (길면 요약)]
[새 질문]
```

| 서비스 종류 | 보내는 것 | 보내지 않는 것 |
|---|---|---|
| 쇼핑몰 상담 챗봇 | 상담 규칙 + 관련 FAQ 조각(RAG) + 주문 조회 결과(도구) + 최근 대화 | 전체 고객 DB, 다른 주문 |
| 문서 도구의 AI(노트 앱 등) | 선택한 문서나 검색으로 찾은 관련 부분 | 워크스페이스 전체 |
| 코딩 도우미 | 검색 도구로 찾은 관련 파일 + 작업 기록(길면 압축) | 저장소 전체 |
| 일반 채팅(ChatGPT 등) | 대화 기록 + 저장해 둔 "기억"(사용자 사실 몇 줄) | 과거 모든 대화 원문 |
| 건강·금융처럼 민감한 앱 | 계산한 요약값, 식별 정보를 뺀 최소한 | 원본 기록, 이름, 자유 메모 |

달팸은 마지막 줄에 가깝습니다. domain이 계산한 요약 스냅샷과 최근 생리 시작일(최대 13개)만, 대화는 그날 몇 턴만 보냅니다(ADR 0010·0013).

비용은 **바뀌지 않는 앞부분을 앞에 두는 순서**로 줄입니다. 시스템 프롬프트와 스냅샷을 맨 앞에 두면 턴마다 캐시에서 읽혀서, 새로 계산되는 것은 뒤에 붙은 대화와 질문뿐입니다.

#### 나(또는 우리 서비스)에게 맞춘 AI는 어떻게 만드나

모델을 새로 학습시키는 일은 생각보다 드뭅니다. 싼 방법부터 쓰고, 측정해서 모자랄 때만 다음 단계로 갑니다.

| 단계 | 하는 일 | 비용·난이도 | 언제 |
|---|---|---|---|
| 1. 프롬프트 | 역할, 규칙, 말투, 예시를 시스템 프롬프트에 씀 | 거의 0 | 모든 서비스의 출발점. 대부분 여기서 충분 |
| 2. 맥락으로 개인화 | 그 사용자의 데이터·기억을 매번 넣음 | 낮음 | "나에게 맞춘 답". 달팸의 요약 스냅샷이 이것 |
| 3. RAG | 회사 문서·지식을 검색해 넣음 | 중간 | 모델이 모르는 사실을 알려 줄 때 |
| 4. 파인튜닝 | 기존 모델을 내 예시 수백~수천 개로 더 학습 | 높음 | 형식·말투를 아주 일정하게, 좁은 작업을 작고 싼 모델로 할 때 |
| 5. 오픈 모델 직접 운영 | Llama, Gemma 같은 공개 모델을 내 서버(GPU)에서 학습·실행 | 매우 높음 | 데이터를 절대 밖에 못 보내거나, 사용량이 커서 API가 더 비쌀 때 |
| 6. 처음부터 학습 | 모델 자체를 만듦 | 수천억 원대 | AI 회사만 |

- **사용자마다 모델을 따로 학습시키지는 않습니다.** 비용이 너무 크고, 2단계(맥락 개인화)로 대부분 해결됩니다. 채팅 서비스의 "기억" 기능도 모델 학습이 아니라 사실 몇 줄을 저장해 매번 넣는 방식입니다.
- 파인튜닝은 **새 사실을 가르치는 데 약합니다.** 사실은 RAG로 넣고, 파인튜닝은 "어떻게 답하나"(형식, 말투, 판단 기준)를 맞출 때 씁니다.
- 파인튜닝의 숨은 비용: 좋은 예시 데이터 모으기, 평가 세트, 기반 모델이 새로 나오면 다시 학습. 그사이 더 좋은 기본 모델이 나와 프롬프트만으로 따라잡는 일이 흔합니다.
- 지원 범위는 회사·모델마다 다릅니다. 쓸 때 각 회사 문서를 확인합니다.

달팸에 적용하면, 개인화는 이미 2단계(그 사람의 주기 요약)로 합니다. 파인튜닝을 하려면 사용자 건강 기록을 학습 데이터로 모아야 해서 ADR 0002·0010과 충돌합니다. 한다면 합성(가짜) 데이터로 만든 예시, 또는 기기 안에서 도는 작은 공개 모델 쪽이 맞는 방향입니다.

#### AI 비용 어림하기 (2026-12 기준 추정)

AI API는 **토큰**(글자 조각, 한국어는 대략 한두 글자에 1토큰) 단위로 돈을 냅니다. 보내는 것(입력)과 받는 것(출력)의 값이 다르고, 모델이 속으로 생각하는 토큰도 출력으로 셉니다.

| 모델 | 입력 $/100만 토큰 | 출력 $/100만 토큰 |
|---|---|---|
| Claude Opus 5.5 (ADR 0010) | 4 | 20 |
| Claude Sonnet 5.5 | 2 | 10 |
| Claude Haiku 5.5 | 0.10 | 0.50 |

달팸 한 번 호출 어림(가정: 시스템 프롬프트 + 스냅샷 약 2,000토큰, 1$ = 1,400원):

| 호출 | 입력 | 출력(생각 포함) | Opus 5.5 비용 |
|---|---|---|---|
| 첫 분석 (effort medium) | 약 2,000 | 약 2,000 | 약 $0.05 (70원) |
| 추가 질문 (effort low) | 약 3,000 | 약 600 | 약 $0.025 (35원) |
| 하루 한도를 다 씀 (자동 2 + 수동 3) | | | 약 $0.17 (240원) |

| AI를 쓰는 사용자 수 | 보통 사용(월 5일, 분석 1 + 질문 1) | 매일 한도를 다 씀 |
|---|---|---|
| 1명 | 약 $0.36 (500원)/월 | 약 $5 (7,000원)/월 |
| 100명 | 약 $36 (5만 원)/월 | 약 $500/월 |
| 1,000명 | 약 $360 (50만 원)/월 | 약 $5,000/월 |

토큰 수는 가정이라 실제로 연결한 뒤 응답의 `usage`로 재야 합니다. 가격은 바뀔 수 있으니 공식 가격표를 확인합니다.

#### 비용을 줄이는 방법 (효과 큰 순)

1. **결과 재사용**: 스냅샷이 그대로면 저장해 둔 분석을 다시 보여 줍니다(ADR 0010에 이미 있음). "하루 첫 방문마다 자동 분석" 대신 "기록이 바뀌었을 때만 분석"으로 바꾸면 호출이 크게 줍니다.
2. **모델 고르기**: 작은 스냅샷을 해석하는 일은 더 작은 모델로 충분할 수 있습니다. Haiku는 Opus보다 약 40배 쌉니다. 바꾸기 전에 가짜 스냅샷 평가 세트로 품질을 비교합니다.
3. **출력 줄이기**: effort를 낮추고, 답 길이를 프롬프트와 `max_tokens`로 제한합니다. 출력이 입력보다 5배 비쌉니다.
4. **하루 한도**: 사용자 한 명이 쓸 수 있는 최대 비용을 묶습니다(ADR 0010).
5. **프롬프트 캐싱**: 앞부분이 길 때 효과가 큽니다. 달팸처럼 앞부분이 2,000토큰 정도면 모델의 최소 캐시 길이에 못 미쳐 효과가 작을 수 있습니다.

#### Haiku + effort low로 하면

같은 가정에서 Haiku 5.5, effort `low`(생각을 덜 해서 출력이 약 800토큰으로 준다고 가정):

| | Opus 5.5 (medium/low) | Haiku 5.5 (low) |
|---|---|---|
| 첫 분석 1번 | 약 70원 | 약 1원 |
| 하루 한도를 다 씀 | 약 240원 | 약 4원 |
| 1,000명 보통 사용 / 월 | 약 50만 원 | 약 1만 원 |
| 1,000명이 매일 한도를 다 씀 / 월 | 약 700만 원 | 약 12만 원 |

비용 걱정은 거의 사라지고, 그때부터는 서버 운영비가 더 큽니다. 대신 따져 볼 것:

- **품질**: 작은 모델이라 해석의 깊이, 한국어의 자연스러움이 떨어질 수 있습니다. 숫자 10개 정도를 설명하는 일이라 충분할 가능성이 큽니다.
- **안전 규칙 지키기**: 건강 앱에서 가장 중요합니다. "진단하지 않기", "안전한 날이라고 말하지 않기", "경고 신호면 진료 권하기", "범위 밖 질문 거절"을 작은 모델도 지키는지 꼭 확인합니다.
- **형식**: 구조화 출력(JSON 스키마)은 모델 크기와 상관없이 형식을 지키게 해서 카드가 깨지지 않습니다.
- **속도**: 작은 모델 + 낮은 effort라 답이 빨리 옵니다. 사용자 경험에는 오히려 좋습니다.
- **거절 처리**: Haiku는 거절 시 서버 측 fallback이 없어, 거절되면 앱에 안내 문구를 보여 주는 처리가 필요합니다.

정하는 방법: 가짜 스냅샷 10~20개로 **평가 세트**를 만듭니다(규칙적인 주기, 불규칙한 주기, 90일 넘게 없음, "안전한 날 알려 줘" 같은 유도 질문, 주기와 상관없는 질문 등). Haiku low, Sonnet, Opus의 답을 나란히 놓고 안전 규칙과 품질을 비교한 뒤, **통과하는 것 중 가장 싼 모델**을 고릅니다. 모델 이름은 서버 설정 값이라 바꾸기 쉽습니다. 첫 분석만 큰 모델, 추가 질문은 Haiku처럼 나눠 쓰는 방법도 있습니다.

#### 응답 속도 (추정)

걸리는 시간은 세 조각입니다.

| 조각 | 무엇 | 달팸 규모에서 |
|---|---|---|
| 네트워크 | 앱 → 서버 → Claude 왕복 | 0.1~0.5초 |
| 생각 | 답을 쓰기 전에 모델이 생각하는 시간. effort가 높고 모델이 클수록 김 | Haiku low는 거의 없음, Opus medium은 수 초 |
| 답 쓰기 | 토큰을 하나씩 내보내는 시간. 출력이 길수록 김 | 답 300~500토큰이면 수 초 |

- 사용자가 느끼는 속도는 **첫 글자가 보이기까지의 시간**(TTFT)과 **다 끝나는 시간** 두 가지입니다. 추가 질문은 스트리밍이라 첫 글자가 1초 안팎에 보이면 빠르게 느껴집니다.
- 첫 분석은 카드라서 JSON이 다 와야 그립니다. 그동안 로딩만 보이므로 **작은 모델 + 낮은 effort의 효과가 가장 큰 곳**입니다. 대략 Haiku low는 2~4초, Opus medium은 5~15초로 예상합니다.
- 입력이 작고(약 2,000토큰) 답이 짧아서 어려운 작업이 아닙니다. 평가 세트를 돌릴 때 품질·비용과 함께 이 두 시간을 재서 모델을 고릅니다.

#### 진짜 위험은 평소 사용이 아니라 남용입니다

- 설치 ID는 앱을 다시 깔면 새로 생겨서 하루 한도를 우회할 수 있습니다(ADR 0010).
- 그래서 사용자별 한도와 별개로 **서버 전체의 하루 예산 차단기**를 둡니다. 오늘 쓴 총비용이 정한 금액을 넘으면 AI 기능을 잠시 끕니다. IP별 요청 제한도 함께 둡니다.
- AI 회사 콘솔의 월 사용 한도와 알림도 설정해, 코드에 버그가 있어도 청구서가 폭주하지 않게 합니다.

|---|---|
| 최근 N턴만 보냄 | 가장 단순. 앞 내용을 잊음 |
| 요약해서 압축 | 오래된 턴을 요약 한 덩어리로 바꿔 넣음 |
| 장기 기억 | "사용자는 주기가 불규칙하다" 같은 사실만 따로 저장해 매번 넣음 |
| 턴 수 제한 | 아예 짧게 끊음. 달팸은 하루 한도와 턴 수 검사로 이 방식 |

#### 앱까지 답을 보내는 길

- 글 채팅은 **SSE 스트리밍**이 가장 흔합니다(달팸도 이 방식).
- 실시간 음성처럼 양방향으로 끊임없이 주고받으면 WebSocket이나 WebRTC를 씁니다.

### 서버 (Spring Boot)

AI 요약 대화(ADR 0010)를 위해 처음 서버를 붙이며 정리한 것입니다. 결정은 ADR 0011에 남깁니다.

#### 골격 파일 둘러보기 (2026-12-14)

Spring Initializr가 만들어 주는 것과 같은 모양입니다.

| 파일 | 하는 일 | 앱에서 비슷한 것 |
|---|---|---|
| `server/settings.gradle.kts` | 이 폴더가 독립 프로젝트(`dalfam-server`)라고 알림 | 루트 `settings.gradle.kts` |
| `server/gradle/libs.versions.toml` | 플러그인 버전과 라이브러리 이름. Spring 라이브러리는 버전을 안 씀 | 루트 버전 카탈로그 |
| `server/build.gradle.kts` | 플러그인 4개 + starter 의존성 + Java 21 | 각 모듈의 `build.gradle.kts` |
| `DalfamServerApplication.kt` | `@SpringBootApplication` + `fun main` | `MainActivity` + Koin 시작 |
| `application.yml` | 앱 이름, 가상 스레드 켜기, 열어 둘 actuator 주소 | `local.properties`, 빌드 설정 |
| `HealthEndpointTest.kt` | 서버를 통째로 띄워 `/actuator/health`가 `UP`인지 확인 | `AppModulesTest`(조립 확인) |

- **starter**: "웹 서버에 필요한 것 묶음"처럼 여러 라이브러리를 한 줄로 가져오는 꾸러미입니다. `spring-boot-starter-webmvc` 한 줄에 Tomcat(웹 서버), Spring MVC, Jackson이 들어 있습니다.
- **BOM과 dependency-management 플러그인**: Spring Boot가 "서로 맞는 버전 목록"(BOM)을 갖고 있어서, 라이브러리 이름만 쓰면 버전은 거기서 채워집니다. Compose BOM과 같은 생각입니다.
- **`kotlin("plugin.spring")`**: Kotlin 클래스는 기본이 `final`인데, Spring은 클래스를 상속해 프록시를 만듭니다. 이 플러그인이 `@Component` 같은 표시가 붙은 클래스를 자동으로 `open`으로 바꿉니다.
- **`@SpringBootApplication`**: 세 가지를 한 번에 켭니다. 설정 클래스 표시, 자동 설정(라이브러리가 있으면 알아서 구성), 이 패키지 아래 `@Component`들 찾기(Koin의 `@ComponentScan`과 같은 일).
- **Actuator**: 서버 상태를 보는 주소를 만들어 줍니다. 배포 환경의 로드밸런서가 `/actuator/health`를 찔러 서버가 살아 있는지 봅니다. 나머지 주소(`/actuator/env` 등)는 설정값이 보일 수 있어 닫아 둡니다.
- **MockMvc**: 실제 포트를 열지 않고 요청을 흉내 내 Controller까지 보내는 테스트 도구입니다.
- **확인한 것**: `./gradlew test` 통과(테스트 2개), `./gradlew bootRun` → 약 4초 만에 `Tomcat started on port 8080`, `curl http://localhost:8080/actuator/health` → `{"status":"UP"}`.

#### 요청 하나가 지나가는 길 (`POST /ai/chat`)

1. **Controller**가 JSON을 DTO로 바꾸고 `@Valid`로 검사합니다(질문 300자, 대화 턴 수). 틀리면 `400`.
2. **QuotaService**가 `설치 ID + 한국 날짜 + 종류`의 한도에서 한 칸을 **예약**합니다. 남은 칸이 없으면 `429 DAILY_LIMIT_REACHED`.
3. **ChatService**가 시스템 프롬프트 + 요약 스냅샷 + 앱이 보낸 대화 기록으로 Claude 요청을 만듭니다.
4. **AiClient**(Claude SDK)가 스트리밍으로 부르고, 받은 조각을 바로 **SSE**로 앱에 흘려보냅니다.
5. 답이 끝까지 오면 예약을 **확정**하고, 오류·시간 초과면 **돌려줍니다**. 마지막 이벤트에 남은 횟수를 담습니다.

#### Spring을 앱 구조에 빗대기

| Spring | 앱에서 비슷한 것 | 하는 일 |
|---|---|---|
| `@RestController` | 화면이 행동을 받아 ViewModel에 넘기는 입구 | HTTP 요청을 받아 Service에 넘기고 응답을 만든다 |
| `@Service` | UseCase | 업무 규칙(한도 판정, 프롬프트 조립) |
| 저장소(`QuotaStore`) | Repository | 데이터를 어디에 두는지 숨긴다 |
| Spring DI(생성자 주입, 빈은 기본 싱글턴) | Koin(`@Singleton`, `@Factory`) | 객체를 만들어 필요한 곳에 넣어 준다 |
| `application.yml` + 프로필(`local`) | `local.properties`, 빌드 설정 | 환경마다 다른 값 |
| `@RestControllerAdvice` | 오류를 화면 메시지로 바꾸는 곳 | 예외를 HTTP 오류 응답으로 한 곳에서 바꾼다 |

차이도 있습니다. 앱은 `domain`·`data`를 Gradle 모듈로 나눴지만, 서버는 한 모듈 안에서 패키지로만 나누는 것이 Spring에서 흔합니다.

#### 통신 방식: HTTP, SSE, WebSocket

구간은 둘입니다. **앱 ↔ 우리 서버**, **우리 서버 ↔ Claude**. 둘 다 HTTP 위에서 주고받습니다.

- **HTTP 기본(요청 하나 → 응답 하나)**: 식당 주문과 같습니다. 주문서(요청)를 내면 음식(응답)이 한 번에 나오고 끝납니다.
    - 요청 = 메서드(`POST`) + 주소(`/ai/chat`) + 헤더(`X-Install-Id` 같은 꼬리표) + 본문(JSON).
    - 응답 = 상태 코드(`200` 성공, `400` 요청이 잘못됨, `429` 한도 초과, `500` 서버 오류) + 본문(JSON).
- **문제**: AI 답은 다 만들어지는 데 몇 초가 걸립니다(달팸 규모는 대략 2~10초, 길고 어려운 답은 수십 초). 일반 HTTP면 그동안 빈 화면이다가 마지막에 한꺼번에 보입니다.

| 방식 | 비유 | 방향 | 쓰는 곳 |
|---|---|---|---|
| 일반 HTTP | 음식이 다 되면 한 번에 가져옴 | 요청 1 → 응답 1 | 대부분의 API. 달팸의 **첫 분석**(카드에 필요한 JSON이 다 와야 그림) |
| 폴링 | 손님이 1초마다 "아직이에요?" 물어봄 | 요청을 계속 반복 | 오래된 방식. 요청이 낭비됨 |
| **SSE** | 주문 한 번에, 나오는 대로 하나씩 가져다줌 | 서버 → 앱 한 방향, 연결을 열어 둔 채 | 채팅 AI 글자 흘리기. 달팸의 **추가 질문** |
| WebSocket | 전화 통화. 양쪽이 아무 때나 말함 | 양방향 | 채팅방, 게임, 실시간 음성 |

SSE 응답은 이렇게 생겼습니다. `Content-Type: text/event-stream`으로 시작하고, 빈 줄로 구분된 이벤트가 여러 번 옵니다.

```
HTTP/1.1 200 OK
Content-Type: text/event-stream

event: delta
data: {"text":"스트레스나"}

event: delta
data: {"text":" 수면 변화가"}

event: done
data: {"remaining":2}
```

앱은 `delta`가 올 때마다 화면에 글자를 이어 붙이고, `done`에서 남은 횟수를 갱신합니다. 한도 초과처럼 시작부터 안 되는 경우는 스트림을 열지 않고 일반 응답(`429` + JSON)으로 끝냅니다.

| 구간 | 방식 | 누가 처리 |
|---|---|---|
| 앱 → 서버 | HTTP `POST` + JSON | 앱: Ktor Client(`data`) |
| 서버 → 앱 | 첫 분석은 일반 JSON, 추가 질문은 SSE | 서버: Spring MVC |
| 서버 ↔ Claude | HTTPS `POST`, 답은 SSE 스트리밍 | Claude Java SDK가 대신 처리 |

서버는 **중계 파이프**입니다. Claude에서 조각이 오면 바로 앱으로 넘깁니다. Claude API 자체도 스트리밍을 SSE로 보내므로, 같은 기술이 두 구간에 쓰입니다.

#### 앱 쪽 처리: 지금 Room 흐름과 같고, 출처만 네트워크

`PeriodRepository`가 Room에서 `Flow`로 기록을 흘려주던 구조를 그대로 씁니다. 데이터가 DB 대신 서버에서 올 뿐입니다.

```
화면(전송 버튼) → onAction(Send) → AiChatViewModel
  → AskAiQuestionUseCase (domain)
  → AiChatRepository 인터페이스 (domain)
  → AiChatRepositoryImpl (data, internal) → Ktor Client → 서버
  ← Flow<AiChatEvent> ← SSE 조각을 도메인 이벤트로 바꿈
  ← UiState 갱신 → Compose가 다시 그림
```

| 계층 | 할 일 | 비슷한 기존 코드 |
|---|---|---|
| `domain` | `AiChatRepository` 인터페이스. 첫 분석은 `suspend fun analyze(...)`(한 번 받는 결과), 추가 질문은 `fun ask(...): Flow<AiChatEvent>`(계속 오는 데이터, ADR 0007). 스냅샷 계산 UseCase | `PeriodRepository`, `ObserveCycleStatusUseCase` |
| `data` | Ktor Client(JSON + SSE), 서버 DTO(`@Serializable`), DTO ↔ 도메인 변환, 설치 ID(DataStore에 무작위 UUID 저장), 오류를 도메인 결과로 바꾸기(`429` → 한도 초과) | `PeriodRepositoryImpl`, `CyclePreferencesRepositoryImpl` |
| `shared` | `AiChatViewModel` + `AiChatUiState`(분석 카드, 대화 목록, 흘러오는 글, 남은 횟수, 전송 중, 오류, 동의 여부) + `AiChatAction` | `HomeViewModel` |

- **보내고 기다린다(계속 다시 부르지 않는다)**: 요청은 한 번만 보내고, 연결을 열어 둔 채 서버가 보내 주기를 기다립니다. 계속 다시 묻는 폴링이 아닙니다. 기다리는 동안 코루틴이 `suspend`로 쉬기만 해서 메인 스레드는 막히지 않고, 조각이 도착할 때마다 코루틴이 깨어나 처리합니다. 너무 오래 아무것도 안 오면 타임아웃으로 끊고 "다시 시도"를 보여 줍니다(서버는 예약한 한도를 돌려줍니다).

    ```
    앱    ──요청 1번──▶ 서버
    앱    (기다림…)
    앱 ◀── "스트레스나" ──    ← 깨어나 표시, 다시 기다림
    앱 ◀── " 수면 변화가" ──  ← 깨어나 이어 붙임
    앱 ◀── done(남은 2) ──    ← 연결 닫힘
    ```
- **스트리밍을 화면에 그리기**: ViewModel이 `viewModelScope.launch`에서 `ask()`의 Flow를 `collect`하면서 `Delta`마다 UiState의 글에 이어 붙입니다. 상태가 바뀔 때마다 Compose가 다시 그려서 글자가 흘러나오는 것처럼 보입니다.
- **화면을 나가면 연결도 끊긴다**: 화면을 벗어나면 `viewModelScope`가 취소되고, 코루틴 취소가 Ktor 요청까지 전해져 SSE 연결이 닫힙니다. 코루틴의 구조적 동시성 덕분에 따로 정리 코드가 필요 없습니다.
- **동의 먼저**: 동의하지 않았으면 Repository를 아예 부르지 않습니다(ADR 0010).
- **오늘의 대화 보관**: 기기에만 둡니다(Room 또는 DataStore). 다음 질문을 보낼 때 함께 보냅니다.
- **플랫폼 설정**: Ktor는 Android에서 OkHttp, iOS에서 Darwin 엔진을 씁니다. Android는 매니페스트에 `INTERNET` 권한이 필요합니다. iOS 시뮬레이터는 Mac과 네트워크를 같이 써서 `localhost`로 PC 서버에 닿습니다.

- 로컬에서 시험할 때: 에뮬레이터에서 PC 서버는 `http://10.0.2.2:8080`입니다. Android는 기본적으로 암호화 안 된 `http://`를 막으므로, 디버그 빌드에서만 허용하는 설정이 필요합니다. 배포 서버는 `https://`를 씁니다.

#### 한도는 왜 "예약 → 확정"인가

- 남은 횟수가 1일 때 요청 두 개가 동시에 오면, 둘 다 "1회 남음"을 보고 통과할 수 있습니다(경쟁 상태, race condition).
- 그래서 확인과 차감을 한 번의 원자적 연산으로 묶어 먼저 칸을 잡습니다(메모리 구현은 `ConcurrentHashMap.compute`). 실패하면 칸을 돌려줘서 사용자가 손해 보지 않게 합니다.

#### 서버는 상태를 갖지 않는다(stateless)

- 대화 기록은 앱이 매번 보냅니다. 그래서 서버를 여러 대로 늘려도 어느 서버가 받든 같은 답을 만듭니다.
- 예외는 한도 횟수입니다. 메모리에 두면 서버 한 대일 때만 맞습니다. 배포할 때 외부 저장소(예: TTL이 있는 DB)가 필요한 이유입니다.

#### 웹 스택: MVC + 가상 스레드 vs WebFlux + 코루틴

- 문제는 **오래 기다리는 요청**입니다. `/ai/chat` 요청 하나는 Claude 답이 끝날 때까지 몇 초에서 길게는 수십 초 연결을 붙잡습니다. 보통 API가 0.1초 안에 끝나는 것에 비하면 수십~수백 배 깁니다.
- **MVC(서블릿)**: 요청 하나에 스레드 하나를 붙입니다. 일반 스레드는 무거워서 보통 200개 정도만 둡니다. 30초씩 기다리는 요청이 200개면 다음 요청은 줄을 섭니다.
- **가상 스레드(JDK 21+)**: JVM이 만드는 아주 가벼운 스레드입니다. 기다리는 동안에는 실제 OS 스레드를 놓아줘서 수만 개를 띄워도 됩니다. 코드는 평범한 블로킹으로 씁니다. 코루틴이 하는 일을 JVM이 대신 해 준다고 보면 됩니다. Spring Boot는 `spring.threads.virtual.enabled=true` 한 줄로 켭니다.
- **WebFlux**: 적은 수의 이벤트 루프 스레드가 모든 요청을 돌려 가며 처리합니다. 대신 그 스레드를 **절대 막으면 안 됩니다.** Android의 "메인 스레드에서 네트워크 금지"가 서버 전체에 걸리는 셈입니다. 블로킹 코드가 하나 섞이면 서버 전체가 느려집니다.
- Spring MVC도 컨트롤러에서 `suspend` 함수와 `Flow` 반환을 받습니다. MVC를 고른다고 코루틴 문법을 버리는 것은 아닙니다.

#### 앱과 서버의 DTO: 공유할까, 따로 둘까

DTO는 앱과 서버가 주고받는 JSON의 모양입니다(예: `ChatRequest`).

| | 공유 모듈 (KMP, serialization만) | 서버·앱이 각자 정의 |
|---|---|---|
| 앱 쪽 필드 이름을 바꾸면 | 서버 코드가 **컴파일 에러** | 컴파일은 되고, 요청을 보내 봐야 파싱 오류 |
| 서버 JSON 라이브러리 | kotlinx-serialization (앱과 같음) | Spring 기본인 Jackson 3도 가능 |
| 어긋남을 잡는 방법 | 컴파일러 | JSON 예시를 넣은 테스트, 계약 테스트 |

**프로젝트가 커질수록 따로 두나?** "손으로 두 번 쓰기"로 가는 것이 아니라, **계약(스키마)을 한 곳에 두고 양쪽이 거기서 코드를 만들거나 검사**하는 쪽으로 갑니다.

- 스키마 우선: REST는 OpenAPI 스펙 파일 하나에서 앱·서버 코드를 생성합니다. gRPC(Protocol Buffers), GraphQL 스키마도 같은 생각입니다. 코드는 따로지만 원본은 하나라서 사실상 공유입니다.
- 따로 두게 되는 이유는 팀, 저장소, 언어, 배포 주기가 갈라지기 때문입니다. 서버가 Kotlin이 아니거나 Swift 앱, 웹 같은 클라이언트가 늘면 Kotlin 공유 모듈로는 묶을 수 없습니다.
- 커질수록 더 중요해지는 것은 **이미 깔린 옛 앱 버전**입니다. 서버는 한 번에 바뀌지만, 앱은 사용자가 업데이트할 때까지 몇 달씩 옛 버전이 남습니다. 공유 모듈은 "같은 커밋의 앱과 서버"만 검사하므로 옛 앱과의 호환은 잡지 못합니다. 그래서 DTO를 공개 계약으로 다루고 규칙을 둡니다.
    - 필드는 추가만 하고, 새 필드는 기본값이 있는 선택 필드로 둡니다.
    - 이름 바꾸기·삭제는 하지 않습니다. 크게 바꿀 때는 `/v2` 같은 새 경로를 엽니다.
    - 받는 쪽은 모르는 필드를 무시합니다(kotlinx-serialization의 `ignoreUnknownKeys = true`).

| 상황 | 흔한 방식 |
|---|---|
| 혼자·작은 팀, 앱과 서버가 모두 Kotlin | 공유 KMP 모듈, 또는 각자 정의 + JSON 예시 테스트 |
| 앱팀·서버팀과 저장소가 나뉨 | 각자 정의 + 계약 테스트(Pact 등), 또는 OpenAPI 생성 |
| 클라이언트·언어가 여럿 | 스키마 우선(OpenAPI, protobuf)에서 코드 생성 |

달팸은 엔드포인트 하나, 개발자 한 명, 앱·서버 모두 Kotlin이라 어느 방식이든 무리가 없습니다. 어느 쪽을 고르든 **옛 앱 호환 규칙은 필요합니다.**

**서버를 공부하는 게 목적이면 각자 정의가 낫습니다.**

- 실무의 Spring 서버는 대부분 DTO를 서버 안에 두고 Jackson으로 읽습니다. 자료, 예제, 다른 사람의 코드가 거의 다 이 모양입니다.
- 요청 검증(`@Valid`, Bean Validation), Jackson 설정, 오류 응답 형식처럼 서버 개발자가 매일 다루는 일을 직접 하게 됩니다. 공유 모듈을 쓰면 이 부분이 KMP 쪽 문제로 바뀝니다.
- "옛 앱이 보내는 JSON도 받아야 한다"는 API 호환을 컴파일러에 기대지 않고 직접 설계하게 됩니다. 저장소가 나뉜 팀에서 일할 때 그대로 쓰는 감각입니다.
- 공유 모듈은 KMP를 더 깊게 배우는 길입니다. 이 프로젝트의 앱 쪽에서는 이미 충분히 하고 있습니다.
- 비용은 DTO를 두 번 쓰는 것입니다. 지금은 클래스 몇 개라 작고, JSON 예시 테스트로 어긋남을 잡습니다.

#### Gradle: 같은 빌드 vs 별도 빌드

- 같은 빌드(`include(":server")`): `./gradlew` 하나로 앱과 서버를 함께 빌드하고, `libs.versions.toml` 하나로 Kotlin 버전이 맞춰집니다. Android 플러그인과 Spring 플러그인이 한 빌드에 같이 들어오고, 설정 시간이 조금 늘어납니다.
- 별도 빌드(`server/settings.gradle.kts`): 서버가 독립 프로젝트가 됩니다. 버전 카탈로그를 공유하려면 `from(files("../gradle/libs.versions.toml"))`로 따로 연결합니다.

#### 서버 코드는 어떤 IDE로?

- **Android Studio**: IntelliJ IDEA(무료 판)에 Android 기능을 더한 IDE라 Android가 아닌 Kotlin·Gradle 프로젝트도 열 수 있습니다. `server/`를 File → Open으로 따로 열면 Kotlin 편집, 자동 완성, 테스트 실행이 됩니다. Spring 전용 기능(빈 사이 이동, `application.yml` 자동 완성 등)은 없습니다.
    - **왜 되나**: IDE가 하는 일은 Kotlin 파일 편집과 Gradle 실행입니다. 서버는 Android가 아니라 PC의 JVM에서 도는 평범한 Kotlin 프로그램(`fun main`)이라 에뮬레이터도, Android 플러그인도 필요 없습니다.
    - **이미 해 본 것과 같다**: `:domain:jvmTest`도 에뮬레이터 없이 PC의 JVM에서 돕니다. 서버는 그런 JVM 프로그램이 끝나지 않고 8080 포트에서 요청을 계속 기다리는 것입니다.
    - **실행하면**: `fun main` 옆 ▶ 또는 `./gradlew bootRun` → Run 창에 `Tomcat started on port 8080` → 브라우저에서 `http://localhost:8080/...`으로 확인합니다. 멈추려면 ■(빨간 네모)를 누릅니다.
    - **앱에서 부를 때**: 에뮬레이터 안의 `localhost`는 에뮬레이터 자신입니다. PC에서 도는 서버는 `http://10.0.2.2:8080`으로 부릅니다.
    - 앱 프로젝트와 서버 프로젝트는 창 두 개로 따로 엽니다. 서버 창에서는 앱 쪽 Gradle 동기화가 돌지 않습니다.
- **VS Code**: Kotlin 지원이 JetBrains IDE보다 약합니다. Android Studio에서 막힐 때의 대안입니다.
- **IntelliJ IDEA**: 실무 백엔드 개발자가 가장 많이 씁니다. 기본 기능은 무료 판으로도 쓸 수 있고, Spring 전용 도구는 유료(Ultimate)입니다. 정확한 무료 범위는 JetBrains 안내를 확인합니다.
- 어느 IDE든 실행·테스트는 터미널의 `./gradlew bootRun`, `./gradlew test`가 기준입니다. IDE는 편집을 돕는 도구일 뿐이라, 서버를 독립 빌드로 두면 IDE를 바꿔도 프로젝트는 그대로입니다.

#### Flyway: DB 구조의 변경 이력

**DB 구조를 바꾸는 SQL을 번호 붙인 파일로 모아 두고, 아직 실행하지 않은 것만 순서대로 실행해 주는 도구**입니다. 코드의 변경 이력을 Git이 관리하듯, 테이블의 변경 이력을 Flyway가 관리합니다. 이런 일을 **DB 마이그레이션**이라고 합니다.

```
server/src/main/resources/db/migration/
  V1__create_users.sql           -- 사용자 테이블 만들기
  V2__create_refresh_tokens.sql  -- 토큰 테이블 만들기
  V3__add_deleted_at.sql         -- 사용자 테이블에 칸 추가
```

1. 서버가 켜질 때 Flyway가 DB의 `flyway_schema_history` 테이블을 봅니다. 몇 번까지 실행했는지가 적혀 있습니다.
2. V2까지 실행된 DB라면 V3만 실행하고 기록합니다. 빈 DB라면 V1부터 모두 실행합니다.
3. 그래서 내 PC, EC2, RDS의 테이블 구조가 같아집니다.

**없으면**: DB마다 손으로 `ALTER TABLE`을 실행해야 합니다. 한 곳을 빠뜨리면 "내 PC에서는 되는데 서버에서는 칸이 없다"는 오류가 납니다.

**꼭 지킬 규칙**: 이미 실행된 파일은 고치지 않습니다. Flyway가 파일 내용의 체크섬을 기억해, 바뀌면 오류를 내고 서버가 켜지지 않습니다. 잘못 만들었으면 다음 번호 파일로 바로잡습니다.

| 비슷한 것 | 관계 |
|---|---|
| Room의 `Migration` | 같은 개념의 앱 버전. 앱은 `version` 숫자와 마이그레이션 코드로, 서버는 번호 붙은 SQL 파일로 합니다 ([Room 3](#room-3)) |
| JPA(Hibernate)의 `ddl-auto: update` | 클래스를 보고 테이블을 자동으로 고침. 편하지만 무엇이 바뀌었는지 남지 않고 칸 이름 바꾸기·삭제를 제대로 못 해, 운영 DB에는 쓰지 않는 것이 보통입니다. Flyway를 쓰면 `validate`로 두어 클래스와 테이블이 맞는지만 검사합니다 |
| Liquibase | Flyway와 같은 일을 하는 도구. XML·YAML로도 쓸 수 있고 기능이 많은 대신 더 복잡합니다 |

**Git처럼 독보적인가?** 아닙니다. 표준이 된 것은 "번호 붙은 변경 파일을 순서대로 실행한다"는 **방식**이고, 도구는 언어마다 다릅니다.

| 언어·프레임워크 | 흔한 도구 |
|---|---|
| Java·Kotlin (Spring) | **Flyway**, Liquibase. Spring Boot가 둘 다 공식 지원 |
| Python | Django 내장 마이그레이션, Alembic(SQLAlchemy) |
| Ruby on Rails | Active Record 마이그레이션(내장) |
| Node.js·TypeScript | Prisma Migrate, TypeORM, Knex |
| C# (.NET) | EF Core 마이그레이션 |
| Go | golang-migrate, goose |

Git은 언어와 상관없이 모두가 쓰지만, 마이그레이션 도구는 프레임워크에 딸려 오는 경우가 많아 갈립니다. 하나를 익히면 나머지는 문법만 다릅니다.

달팸 서버에는 아직 없습니다. ADR 0018의 4단계에서 PostgreSQL과 함께 넣습니다. 위 파일 이름은 예시입니다.

### 서버 배포 (AWS)

로컬에서 돌던 Spring Boot 서버를 AWS(시드니 연습 계정)에 올리는 방법을 비교한 것입니다. 연습은 가짜 AI(`fake`)와 가상 기록으로만 합니다.

#### 한 줄 비교

- **EC2**: 빈 리눅스 컴퓨터를 한 대 빌려서 Java를 깔고 jar를 직접 실행합니다. 서버 운영을 **내가 다 합니다**.
- **ECS Fargate**: 서버를 Docker 이미지로 포장해서 맡기면, AWS가 컴퓨터를 골라 실행하고 죽으면 다시 띄웁니다. 컴퓨터는 **보이지 않습니다**.

| | EC2 한 대 | 컨테이너 + ECS Fargate |
|---|---|---|
| 올리는 것 | jar 파일 (`./gradlew build`) | Docker 이미지 (jar + Java를 한 덩어리로) |
| 실행하는 곳 | 내가 고른 가상 컴퓨터 (예: `t3.micro`) | AWS가 고르는 컴퓨터. 나는 CPU·메모리만 정함 |
| 서버 상시 실행 | `systemd` 서비스를 직접 만듦 | ECS 서비스가 "항상 1개 실행"을 지켜 줌 |
| 서버가 죽으면 | 직접 들어가서 다시 켬 (또는 `systemd`가 재시작) | 헬스 체크(`/actuator/health`)가 실패하면 새로 띄움 |
| 새 버전 올리기 | jar 복사 → 재시작, 그 사이 잠깐 멈춤 | 새 이미지 → 새 컨테이너가 정상이 되면 옛 것을 끔 (무중단) |
| HTTPS | Nginx 같은 웹 서버 + 인증서를 직접 붙임 (도메인 필요) | 앞단 로드밸런서가 맡음. Express Mode는 HTTPS 주소까지 만들어 줌 |
| 로그 보기 | 접속해서 `journalctl` | CloudWatch Logs에 자동으로 모임 |
| 비밀값 (API 키) | 서버 안 파일이나 환경변수에 직접 둠 | 작업 정의에서 Secrets Manager 값을 환경변수로 넣음 |
| OS 보안 패치 | 내 몫 | AWS 몫 |
| 내 PC에 필요한 것 | 없음 (SSH 또는 브라우저 접속) | Docker (Windows 10 Home은 WSL2 + Docker Desktop). 또는 클라우드에서 이미지 빌드 |
| 비용 (대략) | 한 달 약 $10~20 (작은 인스턴스 + 공용 IPv4) | 한 달 약 $30~40 (Fargate + 로드밸런서). 로드밸런서가 큰 몫 |

> 비용은 어림값입니다. 정확한 값은 시드니 리전 요금표와 Billing 콘솔로 확인합니다.

#### EC2로 하면 배우는 것 (바닥)

- **네트워크**: VPC, 서브넷, 보안 그룹(어느 포트를 누구에게 열지). "왜 접속이 안 되지?"의 절반은 보안 그룹입니다.
- **리눅스 서버 운영**: SSH(또는 Session Manager) 접속, Java 설치, `systemd`로 상시 실행과 재부팅 후 자동 시작, 디스크·메모리 확인, 로그 보기.
- **배포를 손으로 해 보기**: 빌드 → 복사 → 재시작. 손으로 해 봐야 다음 단계 도구가 무엇을 대신해 주는지 보입니다.
- **HTTPS가 왜 번거로운지**: 도메인, 인증서, 갱신.
- 배우지 않는 것: 실무에서 요즘 흔한 배포 방식(이미지, 무중단 배포, 자동 복구).

#### ECS로 하면 배우는 것 (실무 배포)

- **컨테이너**: Dockerfile, 이미지, 레지스트리(ECR). "내 PC에서는 되는데"를 없애는 방법입니다.
- **오케스트레이션의 기본 단어**: 작업 정의(무엇을 어떻게 실행할지), 서비스(몇 개를 유지할지), 헬스 체크, 롤링 배포.
- **IAM 역할 두 개**: 실행 역할(이미지 받기·로그 쓰기)과 작업 역할(서버 코드가 AWS를 부를 때 쓰는 권한). 헷갈리기 쉬운 부분입니다.
- **로드밸런서**: 바깥 요청을 받아 건강한 컨테이너로 나눠 줍니다.
- 여기서 익힌 것은 Kubernetes(EKS), Google Cloud Run 같은 다른 곳에도 거의 그대로 옮겨 갑니다.
- 배우지 않는 것: 리눅스·네트워크 바닥. AWS가 가려 주기 때문에, 문제가 생기면 원인을 짐작하기 어렵습니다.

#### 달팸에서 주의할 점 (둘 다)

- 한도(Quota)는 메모리에 있어서 **서버 1대일 때만 맞습니다.** 연습에서는 1대로 두고, 늘리려면 외부 저장소가 먼저 필요합니다.
- 실제 Claude를 켜면 API 키를 서버에 넣어야 하고, 호출마다 비용이 듭니다. 연습은 `fake`로 시작합니다.
- 앱 디버그 빌드는 `http://`도 허용하지만, 배포용 앱은 `https://`가 필요합니다.
- 다 쓴 리소스는 지웁니다. 특히 로드밸런서와 공용 IP는 켜 두기만 해도 요금이 나갑니다.

#### EC2에서도 Docker를 쓸 수 있다

위 표는 EC2에 jar를 **그대로** 올리는 경우입니다. EC2에 Docker를 깔고 컨테이너로 돌리는 것도 흔한 방식입니다(작은 회사, 사이드 프로젝트, 사내 도구).

- **Docker와 ECS는 다른 층입니다.** Docker는 "서버를 이미지로 포장하고 실행하는 도구", ECS는 "그 컨테이너를 여러 컴퓨터에서 대신 실행하고 지켜 주는 관리자"입니다. Docker 실력은 어디서 돌리든 똑같이 필요합니다.
- **EC2 + Docker로 연습하면**: 리눅스·네트워크 바닥과 Docker를 함께 배우고, 로드밸런서가 없어서 쌉니다. 무중단 배포·자동 복구는 여전히 내 몫입니다.
- **Windows 10 Home에서 편한 점**: 이미지는 EC2(리눅스) 위에서 빌드하면 되므로, 처음에는 내 PC에 Docker Desktop이 없어도 됩니다.
- **나중에 ECS로 갈 때**: 같은 이미지를 ECR에 올리기만 하면 됩니다. Dockerfile은 그대로 씁니다.

백엔드 개발자에게 보통 기대하는 Docker 능력:

| 능력 | 예 |
|---|---|
| Dockerfile 쓰기 | 멀티 스테이지 빌드(빌드용 이미지와 실행용 이미지 분리), 레이어 캐시를 살리는 순서, 작은 실행 이미지, root가 아닌 사용자로 실행 |
| 실행하고 들여다보기 | `docker build`·`run`·`logs`·`exec`, 포트 연결(`-p`), 환경변수(`-e`), 볼륨 |
| 로컬 개발 환경 | `docker compose`로 서버 + DB + Redis를 한 번에 띄우기 |
| 레지스트리 | 이미지에 태그를 붙여 ECR·Docker Hub에 올리고 받기 |
| 문제 찾기 | 컨테이너가 바로 죽을 때 로그·종료 코드 보기, 메모리 한도와 JVM 설정 |

#### 실무에서 ECS(컨테이너 관리 서비스)를 많이 쓰는 이유

핵심은 **서버가 여러 대, 서비스가 여러 개, 사람이 여러 명**이 되면 EC2를 손으로 관리하는 비용이 빠르게 커진다는 것입니다.

| 이유 | EC2를 직접 관리하면 | ECS가 해 주는 것 |
|---|---|---|
| 자동 복구 | 새벽에 서버가 죽으면 사람이 깨서 들어감 | 헬스 체크가 실패하면 새 컨테이너를 띄움 |
| 무중단 배포·롤백 | 스크립트를 직접 짜고, 실패하면 손으로 되돌림 | 롤링 배포. 새 버전이 계속 실패하면 자동으로 이전 버전으로 돌아감 |
| 확장 | 서버를 늘리고 줄이는 일을 직접 함 | CPU·요청 수에 따라 개수를 자동으로 조절하고, 여러 가용 영역에 나눠 띄움 |
| 같은 환경 보장 | 서버마다 설치한 것이 조금씩 달라짐("이 서버만 이상해") | 같은 이미지를 개발·스테이징·운영에 그대로 씀. 서버를 고치지 않고 새로 바꿈 |
| 보안 | OS 패치, SSH 키 관리, 서버 안 비밀값 파일 | Fargate면 OS 패치가 AWS 몫, SSH가 필요 없음. 서비스마다 IAM 역할, 비밀값은 Secrets Manager에서 주입 |
| 여러 서비스 | 서비스마다 서버를 따로 두거나 한 서버에 섞어 둠 | 서비스마다 작업 정의를 두고, 같은 자원을 나눠 씀 |
| 관측 | 로그를 서버마다 들어가서 봄 | CloudWatch에 로그·지표가 자동으로 모임 |
| CI/CD | 배포 스크립트를 직접 유지 | "이미지 빌드 → 푸시 → 서비스 갱신"이 표준 흐름이라 도구가 많음 |

- 흔히 **"애완동물이 아니라 가축처럼"**(pets vs cattle)이라고 말합니다. 서버 하나하나를 아끼며 고치지 않고, 이상하면 버리고 똑같은 새것으로 바꿉니다. 컨테이너가 이것을 쉽게 만듭니다.
- **ECS와 EKS**: 둘 다 컨테이너 관리 서비스입니다. ECS는 AWS 전용이고 단순합니다. EKS는 Kubernetes라 다른 클라우드로 옮기기 쉽지만 배울 것과 운영할 것이 많습니다. 큰 조직이나 여러 클라우드를 쓰는 곳은 EKS도 많이 씁니다.
- **EC2가 사라진 것은 아닙니다.** ECS도 Fargate 대신 EC2 위에서 돌릴 수 있습니다(대량으로 돌릴 때 더 쌈). GPU 작업, 특수 소프트웨어, 직접 관리하는 DB, 오래된 시스템은 지금도 EC2에 바로 올립니다.
- **작은 서비스 한 개**라면 EC2 + Docker로도 충분하고 더 쌉니다. ECS의 장점은 규모와 사람이 늘수록 커집니다.

#### 규모가 커지면 직접 만드는 게 더 싸지 않나?

"AWS가 관리해 주면 무조건 비싸다"는 반만 맞습니다. 무엇에 돈을 더 내는지부터 나눠 봅니다.

- **ECS 자체는 무료입니다.** 관리 기능(어디에 띄울지, 죽으면 다시 띄우기, 배포)에는 요금이 없습니다. EKS는 클러스터마다 시간당 요금이 있습니다.
- **더 내는 부분은 Fargate**입니다. 같은 CPU·메모리라면 EC2를 직접 쓰는 것보다 대체로 비쌉니다. 대신 서버 관리를 AWS가 합니다.
- 로드밸런서는 직접 운영해도 결국 필요합니다(서버가 2대 이상이면 앞에서 나눠 줄 무언가가 있어야 함).

**가장 큰 비용은 대개 사람입니다.** 컨테이너 관리 도구를 직접 만들고 유지하려면 개발자 여러 명, 장애 대응 당번, 버그 수정 시간이 듭니다. 개발자 한 명의 1년 비용은 작은·중간 규모 회사의 Fargate 추가 요금보다 큰 경우가 많습니다. 그래서 회사들은 "직접 만들어서" 줄이기보다 아래 방법으로 먼저 줄입니다.

| 줄이는 방법 | 내용 |
|---|---|
| 크기 맞추기 | CPU·메모리를 실제 사용량에 맞게 줄임. 가장 먼저, 가장 많이 함 |
| 자동 확장 | 바쁠 때만 늘리고 한가하면 줄임. 개발·테스트 환경은 밤에 끔 |
| 약정 할인 | Savings Plans·예약 인스턴스: 1~3년 쓰기로 약속하고 크게 할인받음 |
| Spot | AWS가 남는 컴퓨터를 아주 싸게 빌려줌(언제든 회수될 수 있음). 끊겨도 되는 작업에 씀 |
| Graviton | ARM 칩 인스턴스. 같은 일에 대체로 더 쌈 |
| ECS on EC2 | 관리는 ECS에 맡기고, 실행 컴퓨터만 Fargate 대신 EC2(+약정·Spot)로 바꿈 |
| 코드 최적화 | 캐시, 느린 쿼리 고치기, 불필요한 호출 줄이기. 개발로 줄이는 것은 주로 여기 |

이런 일을 묶어 **FinOps**(클라우드 비용 관리)라고 부르고, 큰 회사에는 담당 팀이 있습니다.

**정말 직접 하는 회사도 있습니다.**

- **처음부터 만들지는 않습니다.** 직접 운영할 때도 Kubernetes 같은 오픈소스를 가져다 쓰고, 그 위에 회사용 도구를 얹습니다(플랫폼 팀).
- **아주 큰 규모에서는 클라우드를 떠나기도 합니다.** Dropbox는 파일 저장을 S3에서 자체 시스템으로 옮겼고, 37signals(Basecamp)는 AWS에서 자체 서버로 옮겨 큰 비용을 아꼈다고 공개했습니다. 둘 다 사용량이 일정하고, 그것을 운영할 사람이 있었습니다.
- 37signals가 자체 서버에 컨테이너를 배포하려고 만든 도구가 **Kamal**입니다. "서버 + Docker + 무중단 배포 스크립트"라서, 우리가 EC2 + Docker 단계에서 손으로 하는 일을 자동화한 것과 같습니다.

**정리**

| 규모 | 흔한 선택 |
|---|---|
| 혼자·작은 팀 | 관리형(ECS Fargate 등). 사람 시간이 가장 비쌈 |
| 사용량이 커진 회사 | 관리형 + 비용 최적화(약정, Spot, ECS on EC2, 크기 맞추기) |
| 아주 큰 회사 | 직접 운영하는 부분을 늘림(Kubernetes 자체 운영, 일부는 자체 데이터센터) |

#### AI가 있으면 직접 운영이 충분히 싸지지 않나? (2026-12-20)

일부는 맞습니다. 저울이 직접 운영 쪽으로 조금 기웁니다.

- **AI가 줄여 주는 것**: 배포 스크립트, Dockerfile, 설정 파일, 모니터링 설정을 만드는 시간. "직접 만들기"의 첫 비용이 크게 줄었습니다.
- **AI가 줄여 주지 못하는 것**:
    - **책임**: 새벽 3시에 서버가 죽으면 누군가 깨어 있어야 합니다. 관리형 서비스에 내는 돈의 상당 부분은 "AWS가 대신 깨어 있기"입니다.
    - **이해**: AI가 만든 운영 코드도 장애가 나면 사람이 읽고 고쳐야 합니다. 이해하지 못한 자동화는 문제가 날 때 더 위험합니다.
    - **보안 패치와 사고 대응**: 계속 따라가야 하는 일이라 한 번 만들고 끝나지 않습니다.
- **규모를 숫자로 보기**: 달팸 연습 서버라면 Fargate 추가 요금은 한 달 몇 달러 수준입니다. 직접 운영으로 아낄 돈이 의미 있어지는 것은 서버가 아주 많아진 뒤입니다.

**그래도 공부에는 직접 운영이 좋습니다.** AI의 도움으로 직접 운영해 보면 서버, 네트워크, Docker, 배포 자동화를 깊게 배웁니다. 직접 해 본 사람은 관리형 서비스가 무엇을 대신해 주는지, 언제 직접 하는 게 이득인지 판단할 수 있습니다. 다만 채용 공고에는 ECS·EKS 경험이 자주 나오므로, 관리형도 한 번은 짧게 해 봅니다.

손으로 해 보는 단계는 "수동으로 계속하자"가 아니라, **무엇을 자동화해야 하는지 알기 위한 단계**입니다. 손으로 배포해 보고 → 스크립트로 자동화해 보면, ECS를 쓸 때와 직접 만들 때의 비용·노력을 스스로 비교할 수 있게 됩니다.

#### EC2의 역할과 DB를 두는 곳 (2026-12-23)

EC2는 **AWS에서 빌린, 24시간 켜져 있는 컴퓨터 한 대**입니다. 그 자체는 빈 리눅스라서 무엇을 올리느냐가 역할을 정합니다. 달팸에서는 우리 Spring Boot 서버(jar)를 돌리는 자리입니다.

```
앱 → (인터넷) → EC2: Spring Boot ─┬→ Google (로그인 확인)
                                  ├→ Claude API (상태 요약)
                                  └→ PostgreSQL (사용자·토큰·한도·기록)
```

- 앱이 DB에 바로 붙지 않습니다. 항상 서버를 거칩니다. 로그인 확인, 권한 검사, 한도 세기를 서버가 하고, DB 비밀번호가 앱에 들어가지 않습니다.
- DB도 결국 프로그램이라 **어느 컴퓨터에서 돌릴지**를 따로 정합니다.

| | 서버와 같은 EC2에 DB | RDS (관리형 DB) |
|---|---|---|
| 모양 | EC2 한 대에 Spring Boot + PostgreSQL(보통 Docker) | EC2는 서버만, DB는 AWS가 관리하는 별도 컴퓨터 |
| 비용 | 추가 요금이 거의 없음 | DB 인스턴스와 저장 공간 요금이 따로 듦 |
| 백업 | 직접 만듦(`pg_dump`를 S3로 보내기 등). 복구 연습도 내 몫 | 자동 백업, 원하는 시점으로 복구 |
| 패치·장애 대응 | 내 몫 | 대부분 AWS 몫. Multi-AZ를 켜면 고장 때 예비로 넘어감 |
| EC2가 망가지거나 지워지면 | 서버와 **데이터를 함께** 잃을 수 있음 | 서버만 새로 띄우면 됨 |
| 자원 | 서버와 DB가 메모리·CPU를 나눠 씀. 한쪽이 많이 쓰면 둘 다 느려짐 | 서로 영향이 적음 |
| 서버를 2대로 늘릴 때 | DB부터 밖으로 빼야 함 | 그대로 두 서버가 같은 DB를 봄 |
| 배우는 것 | DB 설치·설정·백업·볼륨 | 실무에서 흔한 구성, 서브넷·보안 그룹 |

**보통 어떻게 하나**

- **회사 서비스**: 서버와 DB를 나누고, DB는 RDS·Aurora 같은 관리형을 쓰는 것이 흔합니다. 서버는 버리고 새로 띄워도 되지만(상태 없음), 데이터는 잃으면 되돌릴 수 없어서 따로 둡니다.
- **개인 프로젝트·초기 서비스**: 한 대에 `docker compose`로 서버와 DB를 같이 올리는 일도 많습니다. 싸고 단순합니다. 백업만은 꼭 다른 곳(S3)에 둡니다.
- **로컬 개발**: 내 PC에서 Docker로 PostgreSQL을 띄웁니다. 운영과 같은 종류의 DB를 쓰는 것이 핵심입니다.
- **집 PC를 서버로 쓰기**: 되기는 하지만 전원·인터넷이 끊기면 서비스도 멈추고, 집 네트워크를 밖에 열어야 해서 실제 서비스에는 잘 쓰지 않습니다.

**어디에 두든 지킬 것**

- DB 포트(5432)를 인터넷에 열지 않습니다. 같은 EC2라면 그 안에서만, RDS라면 서버의 보안 그룹에서만 접속하게 합니다.
- DB를 Docker로 띄우면 데이터는 **볼륨**에 둡니다. 볼륨 없이 띄우면 컨테이너를 지울 때 데이터도 사라집니다.
- 테이블 구조는 손으로 만들지 않고 [Flyway](#flyway-db-구조의-변경-이력) 파일로 관리합니다. 그러면 로컬, EC2, RDS 어디서나 같은 구조가 만들어지고, 옮길 때는 접속 주소와 비밀번호만 바꾸고 데이터를 옮기면 됩니다.

**달팸 추천 순서**: ① 로컬 Docker PostgreSQL로 개발(ADR 0018의 4단계) → ② 같은 EC2에 Docker로 함께 올려 가상 기록으로 연습(백업·복구까지) → ③ 실제 사용자를 받기 전에 RDS로 옮기기. ADR 0018이 정한 최종 DB는 RDS입니다. 건강 기록이라 백업과 저장 암호화를 갖춘 곳에 두는 편이 안전합니다.

**순서 추천**: ① EC2에 jar를 손으로 한 번 올리기(바닥) → ② 같은 EC2에서 Docker로 바꾸기(Docker) → ③ 같은 이미지를 ECR에 올려 ECS로 옮기기(실무 배포). 단계마다 "무엇을 대신해 주게 되었나"가 하나씩 보입니다.

---

## 3. ADR과 실제 코드가 다른 점

공부하다 보면 "문서엔 이렇게 써 있는데 코드는 왜 다르지?"가 생깁니다. 발견하면 여기에 적고, 어느 쪽을 맞출지 정합니다.

| 항목 | ADR | 지금 코드 | 메모 |
|---|---|---|---|
| ViewModel 이벤트 받기 | `sealed interface XxxAction` + `onAction(action)` 하나 (0007) | ✅ 일치 (2026-11-26 함수 여러 개 → `HomeAction` + `onAction()`) | 처음엔 버튼이 적어 함수로 짰으나, 규칙과 코드가 갈리지 않게 ADR 쪽으로 맞춤. 비교는 [UDF와 ViewModel](#udf와-viewmodel) |
| DI | Koin + **Compiler Plugin** (0008) | ✅ 일치 (2026-11-23 DSL → Annotations 전환) | DSL을 먼저 익힌 뒤 바꿨음. 플러그인 버그로 Koin 조립 테스트 2개는 `commonTest` 밖에 있음 |
| ViewModel 주입 | UseCase만 주입받는다 (0006) | `QaViewModel`은 아무것도 주입받지 않음 (2026-12-13) | 가져올 데이터가 없는 화면이라 규칙과 어긋나지 않는다고 판단. 이유는 [1-3](#1-3-usecase를-어떻게-쓰나-adr-0006) |

---

## 4. 질문 기록

언제 무엇을 궁금해했는지 보는 색인입니다. 답은 링크된 섹션에 있습니다. 같은 질문을 다시 하면 새 줄을 만들지 않고 기존 줄에 날짜만 덧붙입니다.

| 날짜 | 질문 | 답이 있는 곳 |
|---|---|---|
| 2026-11-07 | ADR 0006의 "ADR"이 뭐야? | [프로젝트 운영](#프로젝트-운영) |
| 2026-11-23 | iOS 테스트만 컴파일이 안 되는 건 무슨 상황이야? 클래스 어노테이션과 함수 등록 중 뭘 골라? | [Koin Annotations](#koin-annotations-compiler-plugin) |
| 2026-11-23 | 나중에 Mac에서 하면 괜찮은 거야? | [Koin Annotations](#koin-annotations-compiler-plugin), [KMP](#kmp) |
| 2026-11-26 | ViewModel 이벤트를 함수 여러 개로 받은 이유가 있어? ADR대로 `onAction`으로 맞추는 게 맞아? | [UDF와 ViewModel](#udf와-viewmodel) |
| 2026-11-29 | Navigation 3는 Fragment + XML, Navigation Compose 2.x와 뭐가 달라? | [Navigation 3](#navigation-3) |
| 2026-11-29 | Navigation 3 호환성은? 그냥 개발 트렌드야? | [Navigation 3](#navigation-3) (호환성과 실무에서의 위치) |
| 2026-11-29 | 이제 화면용 XML은 거의 필요 없어? 화면이 바뀌면 부르는 함수만 바뀌는 거야? | [Compose 화면 구조](#compose-화면-구조) |
| 2026-11-29 | ViewModel은 보통 몇 개 두는 거야? | [UDF와 ViewModel](#udf와-viewmodel) |
| 2026-11-29 | "incompatible version (AGP 9.5.1)" 경고, Rabbit으로 옮겨야 해? | [프로젝트 운영](#프로젝트-운영) |
| 2026-11-29 | Android Studio는 버전업 때마다 새로 설치해야 해? | [프로젝트 운영](#프로젝트-운영) |
| 2026-12-13 | 가임기를 넓게 두면 피임에 써도 괜찮은 방법 아니야? 배란일도 기간으로 두면 100% 안전한 기간이 있지 않아? 정자와 난자가 못 만나면 임신이 안 되는 거잖아? 사용자가 배란을 느껴서 알 수 있어? | [주기 예측과 피임](#주기-예측과-피임) |
| 2026-12-13 | 고정 글만 보여 주는 Q&A 화면에도 UseCase가 필요해? ViewModel이 아무것도 주입받지 않아도 돼? | [1-3. UseCase를 어떻게 쓰나](#1-3-usecase를-어떻게-쓰나-adr-0006) |
| 2026-12-13 | 아코디언의 펼침 상태는 `rememberSaveable`과 ViewModel 중 어디에 둬? | [Compose 화면 구조](#compose-화면-구조) |
| 2026-12-13 | 사람마다 주기가 다르니 평균 주기 입력칸도 넣어야 해? | [DataStore](#datastore) (기록이 설정보다 우선) |
| 2026-12-14 | 서버 웹 스택(MVC vs WebFlux), DTO 위치, Gradle 구성을 더 설명해 줘 | 서버 (Spring Boot): [웹 스택: MVC + 가상 스레드 vs WebFlux + 코루틴](#웹-스택-mvc--가상-스레드-vs-webflux--코루틴), [앱과 서버의 DTO: 공유할까, 따로 둘까](#앱과-서버의-dto-공유할까-따로-둘까), [Gradle: 같은 빌드 vs 별도 빌드](#gradle-같은-빌드-vs-별도-빌드) |
| 2026-12-14 | 프로젝트가 커질수록 DTO는 따로 둬? 서버를 공부하기에는 뭐가 나아? | 서버 (Spring Boot): [앱과 서버의 DTO: 공유할까, 따로 둘까](#앱과-서버의-dto-공유할까-따로-둘까) |
| 2026-12-14 | 서버에 대해 조금 더 설명해 줘 (요청 흐름, Spring 구조, SSE, 한도) | 서버 (Spring Boot): [요청 하나가 지나가는 길 (POST /ai/chat)](#요청-하나가-지나가는-길-post-aichat), [Spring을 앱 구조에 빗대기](#spring을-앱-구조에-빗대기), [통신 방식: HTTP, SSE, WebSocket](#통신-방식-http-sse-websocket), [한도는 왜 "예약 → 확정"인가](#한도는-왜-예약--확정인가) |
| 2026-12-14 | IntelliJ는 유료라던데, 서버도 Android Studio나 VS Code로 할 수 있어? Android Studio에서 서버 작업이 된다는 게 이해가 안 가 | 서버 (Spring Boot): [서버 코드는 어떤 IDE로?](#서버-코드는-어떤-ide로) |
| 2026-12-14 | AI를 연결하는 방식의 종류를 알고 싶어 | AI 연결 방식: [1. 모델이 어디서 도나, 누가 부르나 (구조)](#1-모델이-어디서-도나-누가-부르나-구조), [2. 모델을 어떻게 부르나 (호출 방식)](#2-모델을-어떻게-부르나-호출-방식), [3. 코드에서 무엇으로 부르나 (라이브러리)](#3-코드에서-무엇으로-부르나-라이브러리) |
| 2026-12-14 | 대화형으로 하고 싶으면 보통 어떻게 해? Claude 말고도 비교해 줘 | AI 연결 방식: [대화형(채팅)으로 만들 때](#대화형채팅으로-만들-때), [제공사별 대화 API 모양](#제공사별-대화-api-모양) |
| 2026-12-14 | 다른 서비스는 어떻게 활용해? 다 보내는 방식이야? | AI 연결 방식: [실제 서비스는 무엇을 보내나: "다 보내기"가 아니라 "맥락 조립"](#실제-서비스는-무엇을-보내나-다-보내기가-아니라-맥락-조립) |
| 2026-12-14 | 나에게 특화되도록 AI 모델을 만들지는 않아? | AI 연결 방식: [나(또는 우리 서비스)에게 맞춘 AI는 어떻게 만드나](#나또는-우리-서비스에게-맞춘-ai는-어떻게-만드나) |
| 2026-12-14 | AI 비용은 어떻게 처리해? 감당이 돼? | AI 연결 방식: [AI 비용 어림하기](#ai-비용-어림하기-2026-12-기준-추정), [비용을 줄이는 방법](#비용을-줄이는-방법-효과-큰-순), [진짜 위험은 평소 사용이 아니라 남용입니다](#진짜-위험은-평소-사용이-아니라-남용입니다) |
| 2026-12-14 | effort low에 Haiku로 하면 좀 편할까? | AI 연결 방식: [Haiku + effort low로 하면](#haiku--effort-low로-하면) |
| 2026-12-14 | 통신 방식이 이해가 잘 안 가 | 서버 (Spring Boot): [통신 방식: HTTP, SSE, WebSocket](#통신-방식-http-sse-websocket) |
| 2026-12-14 | 그럼 앱에서는 어떻게 처리해? 보내고 기다려, 아니면 계속 호출하면서 기다려? | 서버 (Spring Boot): [앱 쪽 처리: 지금 Room 흐름과 같고, 출처만 네트워크](#앱-쪽-처리-지금-room-흐름과-같고-출처만-네트워크) |
| 2026-12-14 | 속도는 그렇게 안 느릴 것 같은데 어때? | AI 연결 방식: [응답 속도](#응답-속도-추정) |
| 2026-12-16 | 다른 PC라서 API 키가 안 되는 거야? 보통 이런 건 어떻게 해? | [프로젝트 운영](#프로젝트-운영) (PC가 여러 대일 때 API 키) |
| 2026-12-20 | EC2로 하면 배울 게 많을까? ECS(컨테이너)와 EC2의 차이를 자세히 알고 싶어 | 서버 배포 (AWS): [한 줄 비교](#한-줄-비교), [EC2로 하면 배우는 것 (바닥)](#ec2로-하면-배우는-것-바닥), [ECS로 하면 배우는 것 (실무 배포)](#ecs로-하면-배우는-것-실무-배포) |
| 2026-12-20 | 백엔드 개발자에게 요구하는 Docker 능력을 키워야 하는데, EC2에서는 Docker가 필요 없어? | 서버 배포 (AWS): [EC2에서도 Docker를 쓸 수 있다](#ec2에서도-docker를-쓸-수-있다) |
| 2026-12-20 | 실무에서는 ECS를 더 많이 쓴다는데 이유가 뭐야? | 서버 배포 (AWS): [실무에서 ECS(컨테이너 관리 서비스)를 많이 쓰는 이유](#실무에서-ecs컨테이너-관리-서비스를-많이-쓰는-이유) |
| 2026-12-20 | 규모가 커지면 직접 개발해서 비용을 줄이지 않아? AWS가 관리해 주면 무조건 더 비싸지 않아? | 서버 배포 (AWS): [규모가 커지면 직접 만드는 게 더 싸지 않나?](#규모가-커지면-직접-만드는-게-더-싸지-않나) |
| 2026-12-20 | AI가 이렇게 활성화됐으면 직접 운영을 늘려서 비용을 줄여도 충분하지 않아? 공부도 될 것 같고 | 서버 배포 (AWS): [AI가 있으면 직접 운영이 충분히 싸지지 않나?](#ai가-있으면-직접-운영이-충분히-싸지지-않나-2026-12-20) |
| 2026-12-23 | EC2의 역할은 뭐야? DB를 서버와 같은 컴퓨터에 올리는 방식은 어때? 보통은 어떻게 해? | 서버 배포 (AWS): [EC2의 역할과 DB를 두는 곳](#ec2의-역할과-db를-두는-곳-2026-12-23) |
| 2026-12-23 | Flyway가 뭐야? | 서버 (Spring Boot): [Flyway: DB 구조의 변경 이력](#flyway-db-구조의-변경-이력) |
| 2026-12-23 | Git처럼 Flyway가 DB에서는 독보적인가? | 서버 (Spring Boot): [Flyway: DB 구조의 변경 이력](#flyway-db-구조의-변경-이력) |

<!-- 새 질문은 표 맨 아래에 한 줄 추가: | YYYY-MM-DD | 질문 한 줄 | [섹션 이름](#앵커) | -->


---

## 5. 다음에 비교해 볼 것

학습 순서: Koin DSL ✅ → ViewModel·상태 ✅ → 다국어 ✅ → Koin Annotations ✅ → Navigation 3 ✅ → DataStore ✅ → 알림 ✅ → **서버(Spring Boot)**

| 다음 단계 | 무엇과 비교하나 |
|---|---|
| Navigation 3 | Fragment + Navigation XML, Navigation Compose 2.x |
| DataStore ✅ | `SharedPreferences` → [DataStore](#datastore) |
| 예정일 알림 ✅ | `AlarmManager` vs `WorkManager`, Android 13+ 알림 권한, iOS `UNUserNotificationCenter` |
| 서버 | Spring MVC + 가상 스레드 vs WebFlux, Jackson vs kotlinx-serialization, Spring Boot vs Ktor Server ([서버 (Spring Boot)](#서버-spring-boot)) |
