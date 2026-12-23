# Spring Boot

[공부 노트 목차](../README.md)

## 세 줄 요약 (직접 쓰기)

1. (아직 안 씀)
2. (아직 안 씀)
3. (아직 안 씀)

## 확인 질문

- 요청 하나가 Controller에서 응답까지 지나가는 길을 말할 수 있나?
- 한도를 "예약 → 확정"으로 나누지 않으면 무슨 문제가 생기나?
- MVC + 가상 스레드와 WebFlux는 "오래 기다리는 요청"을 각각 어떻게 다루나?

## 본문

AI 요약 대화(ADR 0010)를 위해 처음 서버를 붙이며 정리한 것입니다. 결정은 ADR 0011에 남깁니다.

### 골격 파일 둘러보기 (2026-12-14)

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

### 요청 하나가 지나가는 길 (`POST /ai/chat`)

1. **Controller**가 JSON을 DTO로 바꾸고 `@Valid`로 검사합니다(질문 300자, 대화 턴 수). 틀리면 `400`.
2. **QuotaService**가 `설치 ID + 한국 날짜 + 종류`의 한도에서 한 칸을 **예약**합니다. 남은 칸이 없으면 `429 DAILY_LIMIT_REACHED`.
3. **ChatService**가 시스템 프롬프트 + 요약 스냅샷 + 앱이 보낸 대화 기록으로 Claude 요청을 만듭니다.
4. **AiClient**(Claude SDK)가 스트리밍으로 부르고, 받은 조각을 바로 **SSE**로 앱에 흘려보냅니다.
5. 답이 끝까지 오면 예약을 **확정**하고, 오류·시간 초과면 **돌려줍니다**. 마지막 이벤트에 남은 횟수를 담습니다.

### Spring을 앱 구조에 빗대기

| Spring | 앱에서 비슷한 것 | 하는 일 |
|---|---|---|
| `@RestController` | 화면이 행동을 받아 ViewModel에 넘기는 입구 | HTTP 요청을 받아 Service에 넘기고 응답을 만든다 |
| `@Service` | UseCase | 업무 규칙(한도 판정, 프롬프트 조립) |
| 저장소(`QuotaStore`) | Repository | 데이터를 어디에 두는지 숨긴다 |
| Spring DI(생성자 주입, 빈은 기본 싱글턴) | Koin(`@Singleton`, `@Factory`) | 객체를 만들어 필요한 곳에 넣어 준다 |
| `application.yml` + 프로필(`local`) | `local.properties`, 빌드 설정 | 환경마다 다른 값 |
| `@RestControllerAdvice` | 오류를 화면 메시지로 바꾸는 곳 | 예외를 HTTP 오류 응답으로 한 곳에서 바꾼다 |

차이도 있습니다. 앱은 `domain`·`data`를 Gradle 모듈로 나눴지만, 서버는 한 모듈 안에서 패키지로만 나누는 것이 Spring에서 흔합니다.

### 한도는 왜 "예약 → 확정"인가

- 남은 횟수가 1일 때 요청 두 개가 동시에 오면, 둘 다 "1회 남음"을 보고 통과할 수 있습니다(경쟁 상태, race condition).
- 그래서 확인과 차감을 한 번의 원자적 연산으로 묶어 먼저 칸을 잡습니다(메모리 구현은 `ConcurrentHashMap.compute`). 실패하면 칸을 돌려줘서 사용자가 손해 보지 않게 합니다.

### 서버는 상태를 갖지 않는다(stateless)

- 대화 기록은 앱이 매번 보냅니다. 그래서 서버를 여러 대로 늘려도 어느 서버가 받든 같은 답을 만듭니다.
- 예외는 한도 횟수입니다. 메모리에 두면 서버 한 대일 때만 맞습니다. 배포할 때 외부 저장소(예: TTL이 있는 DB)가 필요한 이유입니다.

### 웹 스택: MVC + 가상 스레드 vs WebFlux + 코루틴

- 문제는 **오래 기다리는 요청**입니다. `/ai/chat` 요청 하나는 Claude 답이 끝날 때까지 몇 초에서 길게는 수십 초 연결을 붙잡습니다. 보통 API가 0.1초 안에 끝나는 것에 비하면 수십~수백 배 깁니다.
- **MVC(서블릿)**: 요청 하나에 스레드 하나를 붙입니다. 일반 스레드는 무거워서 보통 200개 정도만 둡니다. 30초씩 기다리는 요청이 200개면 다음 요청은 줄을 섭니다.
- **가상 스레드(JDK 21+)**: JVM이 만드는 아주 가벼운 스레드입니다. 기다리는 동안에는 실제 OS 스레드를 놓아줘서 수만 개를 띄워도 됩니다. 코드는 평범한 블로킹으로 씁니다. 코루틴이 하는 일을 JVM이 대신 해 준다고 보면 됩니다. Spring Boot는 `spring.threads.virtual.enabled=true` 한 줄로 켭니다.
- **WebFlux**: 적은 수의 이벤트 루프 스레드가 모든 요청을 돌려 가며 처리합니다. 대신 그 스레드를 **절대 막으면 안 됩니다.** Android의 "메인 스레드에서 네트워크 금지"가 서버 전체에 걸리는 셈입니다. 블로킹 코드가 하나 섞이면 서버 전체가 느려집니다.
- Spring MVC도 컨트롤러에서 `suspend` 함수와 `Flow` 반환을 받습니다. MVC를 고른다고 코루틴 문법을 버리는 것은 아닙니다.

### Gradle: 같은 빌드 vs 별도 빌드

- 같은 빌드(`include(":server")`): `./gradlew` 하나로 앱과 서버를 함께 빌드하고, `libs.versions.toml` 하나로 Kotlin 버전이 맞춰집니다. Android 플러그인과 Spring 플러그인이 한 빌드에 같이 들어오고, 설정 시간이 조금 늘어납니다.
- 별도 빌드(`server/settings.gradle.kts`): 서버가 독립 프로젝트가 됩니다. 버전 카탈로그를 공유하려면 `from(files("../gradle/libs.versions.toml"))`로 따로 연결합니다.

### 서버 코드는 어떤 IDE로?

- **Android Studio**: IntelliJ IDEA(무료 판)에 Android 기능을 더한 IDE라 Android가 아닌 Kotlin·Gradle 프로젝트도 열 수 있습니다. `server/`를 File → Open으로 따로 열면 Kotlin 편집, 자동 완성, 테스트 실행이 됩니다. Spring 전용 기능(빈 사이 이동, `application.yml` 자동 완성 등)은 없습니다.
    - **왜 되나**: IDE가 하는 일은 Kotlin 파일 편집과 Gradle 실행입니다. 서버는 Android가 아니라 PC의 JVM에서 도는 평범한 Kotlin 프로그램(`fun main`)이라 에뮬레이터도, Android 플러그인도 필요 없습니다.
    - **이미 해 본 것과 같다**: `:domain:jvmTest`도 에뮬레이터 없이 PC의 JVM에서 돕니다. 서버는 그런 JVM 프로그램이 끝나지 않고 8080 포트에서 요청을 계속 기다리는 것입니다.
    - **실행하면**: `fun main` 옆 ▶ 또는 `./gradlew bootRun` → Run 창에 `Tomcat started on port 8080` → 브라우저에서 `http://localhost:8080/...`으로 확인합니다. 멈추려면 ■(빨간 네모)를 누릅니다.
    - **앱에서 부를 때**: 에뮬레이터 안의 `localhost`는 에뮬레이터 자신입니다. PC에서 도는 서버는 `http://10.0.2.2:8080`으로 부릅니다.
    - 앱 프로젝트와 서버 프로젝트는 창 두 개로 따로 엽니다. 서버 창에서는 앱 쪽 Gradle 동기화가 돌지 않습니다.
- **VS Code**: Kotlin 지원이 JetBrains IDE보다 약합니다. Android Studio에서 막힐 때의 대안입니다.
- **IntelliJ IDEA**: 실무 백엔드 개발자가 가장 많이 씁니다. 기본 기능은 무료 판으로도 쓸 수 있고, Spring 전용 도구는 유료(Ultimate)입니다. 정확한 무료 범위는 JetBrains 안내를 확인합니다.
- 어느 IDE든 실행·테스트는 터미널의 `./gradlew bootRun`, `./gradlew test`가 기준입니다. IDE는 편집을 돕는 도구일 뿐이라, 서버를 독립 빌드로 두면 IDE를 바꿔도 프로젝트는 그대로입니다.
