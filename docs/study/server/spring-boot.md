# Spring Boot

[공부 노트 목차](../README.md)

## 확인 질문

- 요청 하나가 Controller에서 응답까지 지나가는 길을 말할 수 있나?
- 한도를 "예약 → 확정"으로 나누지 않으면 무슨 문제가 생기나?
- MVC + 가상 스레드와 WebFlux는 "오래 기다리는 요청"을 각각 어떻게 다루나?

## 한눈에

- Controller가 받고, Service가 판단하고, 저장소가 보관합니다. 앱의 화면 → UseCase → Repository와 비슷합니다.
- 한도는 **먼저 한 칸을 잡고**, 실패하면 돌려줍니다.
- 서버는 상태를 갖지 않는 것이 기본입니다. 지금은 한도 횟수와 리프레시 토큰이 메모리에 있는 예외입니다.
- 오래 기다리는 요청은 **MVC + 가상 스레드**로 다룹니다.

> 결정은 ADR 0011(서버)과 ADR 0018(로그인)에 있습니다. 지금 코드에는 `/ai/status`(첫 분석)만 있고, `/ai/chat`(추가 질문)은 계획입니다.

## 본문

### 1. Spring을 앱 구조에 빗대기

| Spring | 앱에서 비슷한 것 | 하는 일 |
|---|---|---|
| `@RestController` | 행동을 받아 ViewModel에 넘기는 입구 | HTTP 요청을 받아 Service에 넘기고 응답을 만듦 |
| `@Service` | UseCase | 업무 규칙(한도 판정, 프롬프트 조립) |
| 저장소(`QuotaStore`) | Repository | 데이터를 어디에 두는지 숨김 |
| Spring DI (생성자 주입, 기본 싱글턴) | Koin(`@Singleton`, `@Factory`) | 객체를 만들어 필요한 곳에 넣어 줌 |
| `application.yml` + 프로필(`local`) | `local.properties`, 빌드 설정 | 환경마다 다른 값 |
| `@RestControllerAdvice` | 오류를 화면 메시지로 바꾸는 곳 | 예외를 HTTP 오류 응답으로 한 곳에서 바꿈 |

차이도 있습니다. 앱은 `domain`·`data`를 Gradle 모듈로 나눴지만, 서버는 한 모듈 안에서 패키지로만 나누는 것이 흔합니다.

### 2. 요청 하나가 지나가는 길

달팸의 Controller는 받아서 넘기기만 합니다.

```kotlin
@PostMapping("/ai/status")
fun analyze(
    @AuthenticationPrincipal jwt: Jwt,
    @Valid @RequestBody request: StatusRequest,
): StatusResponse =
    statusService.analyze(UUID.fromString(jwt.subject), request.kind, request.snapshot).toResponse()
```

누가 보냈는지는 본문이 아니라 **액세스 토큰**으로 압니다. 토큰의 `subject`가 우리 사용자 ID입니다.

계획 중인 `POST /ai/chat`은 이렇게 흐릅니다.

1. **Spring Security**가 Controller보다 먼저 액세스 토큰의 서명·만료·발급자를 확인합니다. 없거나 틀리면 `401`.
2. **Controller**가 JSON을 DTO로 바꾸고 `@Valid`로 검사합니다(질문 300자, 대화 턴 수). 틀리면 `400`.
3. **QuotaService**가 `사용자 ID + 한국 날짜 + 종류`의 한도에서 한 칸을 **예약**합니다. 없으면 `429 DAILY_LIMIT_REACHED`.
4. **ChatService**가 시스템 프롬프트 + 요약 스냅샷 + 대화 기록으로 Claude 요청을 만듭니다.
5. **AiClient**(Claude SDK)가 스트리밍으로 부르고, 받은 조각을 바로 **SSE**로 앱에 흘려보냅니다.
6. 답이 끝까지 오면 예약을 **확정**하고, 오류·시간 초과면 **돌려줍니다**. 마지막 이벤트에 남은 횟수를 담습니다.

### 3. 한도는 왜 "예약 → 확정"인가

남은 횟수가 1일 때 요청 두 개가 동시에 오면, 둘 다 "1회 남음"을 보고 통과할 수 있습니다. 이것을 **경쟁 상태**(race condition)라고 합니다.

그래서 확인과 차감을 한 번의 원자적 연산으로 묶어 먼저 칸을 잡습니다.

```kotlin
// compute는 같은 키에 대해 한 번에 한 스레드만 실행한다
counts.compute(key) { _, count ->
    val used = count ?: 0
    acquired = used < limit
    if (acquired) used + 1 else count
}
```

실패하면 칸을 돌려줘서 사용자가 손해 보지 않습니다. 메모리 구현은 `ConcurrentHashMap.compute`를 씁니다.

### 4. 서버는 상태를 갖지 않는다 (stateless)

대화 기록은 앱이 매번 보냅니다. 그래서 서버를 여러 대로 늘려도 어느 서버가 받든 같은 답을 만듭니다.

누가 보냈는지도 세션에 기억하지 않습니다. 요청마다 토큰을 확인합니다(`SessionCreationPolicy.STATELESS`).

예외는 **한도 횟수, 하루 AI 금액, 리프레시 토큰**입니다. 지금은 메모리에 있어서 서버 한 대일 때만 맞고, 다시 켜면 사라집니다. 사용자는 DB(PostgreSQL)로 옮겼고, 나머지도 ADR 0020의 순서대로 옮깁니다.

### 5. 웹 스택: MVC + 가상 스레드 vs WebFlux

문제는 **오래 기다리는 요청**입니다. 보통 API는 0.1초 안에 끝나지만, AI 요청은 답이 끝날 때까지 몇 초에서 수십 초 동안 연결을 붙잡습니다.

| 방식 | 기다리는 방법 | 특징 |
|---|---|---|
| MVC + 일반 스레드 | 요청 하나에 스레드 하나 | 무거워서 보통 200개 정도. 30초짜리 요청이 200개면 다음은 줄을 섬 |
| **MVC + 가상 스레드 (달팸)** | 요청 하나에 아주 가벼운 스레드 하나 | 기다리는 동안 OS 스레드를 놓아줌. 수만 개도 됨. 코드는 평범한 블로킹 |
| WebFlux | 적은 수의 이벤트 루프가 모든 요청을 처리 | 그 스레드를 **절대 막으면 안 됨** |

- **가상 스레드**(JDK 21+)는 코루틴이 하는 일을 JVM이 대신 해 준다고 보면 됩니다. `spring.threads.virtual.enabled=true` 한 줄로 켭니다.
- **WebFlux**는 Android의 "메인 스레드에서 네트워크 금지"가 서버 전체에 걸리는 셈입니다. 블로킹 코드가 하나 섞이면 전체가 느려집니다.
- MVC를 골라도 코루틴 문법을 버리는 것은 아닙니다. 컨트롤러에서 `suspend` 함수와 `Flow` 반환을 받습니다.

### 6. 골격 파일 둘러보기 (2026-12-14)

Spring Initializr가 만들어 주는 것과 같은 모양입니다.

| 파일 | 하는 일 | 앱에서 비슷한 것 |
|---|---|---|
| `server/settings.gradle.kts` | 이 폴더가 독립 프로젝트(`dalfam-server`)라고 알림 | 루트 `settings.gradle.kts` |
| `server/gradle/libs.versions.toml` | 플러그인 버전과 라이브러리 이름 | 루트 버전 카탈로그 |
| `server/build.gradle.kts` | 플러그인 4개 + starter 의존성 + Java 21 | 각 모듈의 `build.gradle.kts` |
| `DalfamServerApplication.kt` | `@SpringBootApplication` + `fun main` | `MainActivity` + Koin 시작 |
| `application.yml` | 앱 이름, 가상 스레드, 열어 둘 actuator 주소 | `local.properties`, 빌드 설정 |
| `HealthEndpointTest.kt` | 서버를 통째로 띄워 `/actuator/health`가 `UP`인지 확인 | `AppModulesTest` |

### 7. 처음 보는 용어

| 용어 | 뜻 |
|---|---|
| **starter** | 필요한 라이브러리를 한 줄로 가져오는 꾸러미. `spring-boot-starter-webmvc`에 Tomcat, Spring MVC, Jackson이 들어 있음 |
| **BOM** | 서로 맞는 버전 목록. 라이브러리 이름만 쓰면 버전이 채워짐. Compose BOM과 같은 생각 |
| **`kotlin("plugin.spring")`** | Spring은 클래스를 상속해 프록시를 만드는데 Kotlin 클래스는 기본이 `final`. `@Component` 등이 붙은 클래스를 자동으로 `open`으로 바꿈 |
| **`@SpringBootApplication`** | 설정 클래스 표시 + 자동 설정 + 이 패키지 아래 `@Component` 찾기(Koin의 `@ComponentScan`) |
| **Actuator** | 서버 상태를 보는 주소. 로드밸런서가 `/actuator/health`로 살아 있는지 확인 |
| **MockMvc** | 포트를 열지 않고 요청을 흉내 내 Controller까지 보내는 테스트 도구 |

- BOM을 읽어 주는 것은 dependency-management 플러그인입니다.
- `/actuator/env` 같은 나머지 주소는 설정값이 보일 수 있어 닫아 둡니다.

### 8. 실행하고 확인하기

```bash
cd server
./gradlew test       # 테스트
./gradlew bootRun    # 실행. "Tomcat started on port 8080"이 나오면 성공
curl http://localhost:8080/actuator/health    # {"status":"UP"}
```

처음 골격을 만들었을 때 켜지는 데 약 4초 걸렸습니다.

### 9. Gradle: 같은 빌드 vs 별도 빌드

| | 같은 빌드 (`include(":server")`) | **별도 빌드 (달팸)** |
|---|---|---|
| 모양 | 앱의 모듈 중 하나 | `server/settings.gradle.kts`가 있는 독립 프로젝트 |
| 좋은 점 | `./gradlew` 하나로 함께 빌드, Kotlin 버전이 맞춰짐 | 일반 Spring 프로젝트와 같은 모양 |
| 아쉬운 점 | Android와 Spring 플러그인이 한 빌드에 섞이고 설정 시간이 늘어남 | 버전 카탈로그를 공유하려면 `from(files("../gradle/libs.versions.toml"))`로 따로 연결 |

### 10. 서버 코드는 어떤 IDE로?

| IDE | 쓸 만한가 |
|---|---|
| **Android Studio** | Kotlin 편집, 자동 완성, 테스트 실행이 됨. Spring 전용 기능은 없음 |
| VS Code | Kotlin 지원이 약함. Android Studio에서 막힐 때의 대안 |
| IntelliJ IDEA | 실무 백엔드 개발자가 가장 많이 씀. 기본은 무료, Spring 전용 도구는 유료(Ultimate). 무료 범위는 JetBrains 안내를 확인 |

**Android Studio에서 서버 작업이 되는 이유**

Android Studio는 IntelliJ IDEA에 Android 기능을 더한 IDE입니다. 서버는 PC의 JVM에서 도는 평범한 Kotlin 프로그램(`fun main`)이라 에뮬레이터도 Android 플러그인도 필요 없습니다. `:domain:jvmTest`가 PC에서 도는 것과 같고, 끝나지 않고 8080 포트에서 요청을 기다린다는 점만 다릅니다.

**쓰는 법**

1. File → Open으로 `server/`만 따로 엽니다. 앱 프로젝트와는 창 두 개가 됩니다.
2. `fun main` 옆 ▶ 또는 `./gradlew bootRun`으로 실행합니다.
3. 브라우저에서 `http://localhost:8080/...`으로 확인하고, ■로 멈춥니다.

없는 기능은 빈 사이 이동, `application.yml` 자동 완성 같은 것입니다. 어느 IDE든 기준은 터미널의 `./gradlew`라서, IDE를 바꿔도 프로젝트는 그대로입니다. 앱에서 PC 서버를 부르는 법은 [통신 방식](communication.md#6-로컬에서-앱과-서버-잇기)에 있습니다.
