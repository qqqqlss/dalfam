# 0011. 서버 구성: 일반적인 Spring Boot 프로젝트로 따로 둔다

- 상태: 채택 (배포 리전은 0019)
- 날짜: 2026-12-14
- 관련: 0003의 "공유 DTO"를 대체한다(모노레포는 유지). 0010의 서버를 만드는 방법을 정한다.

## 배경

ADR 0010으로 `/ai/chat` 서버가 처음 필요해졌다. ADR 0003은 서버를 같은 저장소에 두고, DTO를 `shared`에 두어
앱과 서버가 함께 컴파일되게 하자고 정했다. 하지만 `shared`에는 Compose가 있어 서버가 그대로 의존할 수 없다.

이 서버로 **일반적인 백엔드 개발 방식**을 익히는 것도 목표다. 앱 쪽은 KMP와 클린 아키텍처로 충분히 공부하고 있다.
서버는 실무 Spring 프로젝트와 같은 모양으로 두어, 다른 Spring 서버를 만나도 바로 적응할 수 있게 한다.

## 결정

**프로젝트: `server/`는 독립된 Gradle 빌드다**
- Spring Initializr로 만든 프로젝트와 같은 모양으로 둔다. `server/`에 자기 `settings.gradle.kts`, Gradle Wrapper,
  버전 카탈로그(`server/gradle/libs.versions.toml`)가 있다. 루트 빌드는 `server`를 포함하지 않는다.
- `server/` 폴더를 앱과 다른 창으로 따로 연다(Android Studio의 File → Open). 특정 IDE에 기대지 않도록 실행과
  테스트는 터미널의 `cd server; ./gradlew bootRun`, `./gradlew test`를 기준으로 한다.
- Spring Boot 4.2.0, Kotlin(JVM), Java toolchain 21(LTS). 라이브러리 버전은 Spring Boot BOM을 따르고
  (`io.spring.dependency-management`), BOM에 없는 것과 플러그인만 서버 카탈로그에 적는다.

**웹: Spring MVC + 가상 스레드**
- `spring.threads.virtual.enabled=true`로 켠다. Claude 답을 기다리는 10~30초 동안 일반 스레드를 붙잡지 않는다.
- 추가 질문의 답은 SSE(`text/event-stream`)로 흘려보낸다.

**JSON과 DTO: 서버가 자기 DTO를 갖고 Jackson으로 읽는다**
- Spring 기본인 Jackson 3(+ Kotlin 모듈)을 쓴다. 요청 검증은 Bean Validation(`@Valid`)으로 한다.
- 앱은 자기 DTO를 `data`에 kotlinx-serialization으로 따로 둔다. 둘은 코드를 공유하지 않는다.
- 어긋남은 **JSON 예시**로 잡는다. 요청·응답 예시를 `server/src/test/resources/contract/`에 두고 서버 테스트가
  읽어 검사한다. 앱 DTO를 만들 때 같은 예시로 앱 쪽 테스트를 더한다.
- 옛 앱 버전이 몇 달씩 남으므로 API는 공개 계약으로 다룬다.
  - 필드는 추가만 하고, 새 필드는 기본값이 있는 선택 필드로 둔다.
  - 이름 바꾸기·삭제는 하지 않는다. 크게 바꿔야 하면 `/v2` 같은 새 경로를 연다.
  - 받는 쪽은 모르는 필드를 무시한다(Jackson은 Spring Boot 기본값, 앱은 `ignoreUnknownKeys = true`).

**코드 구성: 기능 패키지 + Spring 계층**
- 단일 모듈이다. 패키지는 기능으로 먼저 나누고(`chat/`, `quota/`), 그 안은 Spring의 흔한 계층
  (`XxxController` → `XxxService` → 저장소)으로 둔다. 앱처럼 Gradle 모듈과 UseCase로 나누지 않는다.
- 오류 응답은 `@RestControllerAdvice` 한 곳에서 만든다(0010의 `429 DAILY_LIMIT_REACHED` 등).

**Claude 호출: 공식 Java SDK**
- `com.anthropic:anthropic-java`를 쓴다. Kotlin은 Java SDK를 그대로 쓴다.
- SDK는 `AiClient` 같은 우리 인터페이스 뒤에 둔다. 테스트는 가짜 구현을 넣어 실제 API를 부르지 않는다.
- 모델, effort, 스트리밍, 거절 시 fallback은 0010을 따른다.

**한도 저장소**
- `QuotaStore` 인터페이스를 두고, 로컬에서는 메모리 구현을 쓴다. AWS에서 쓸 저장소는 배포 ADR에서 정한다.

**설정과 비밀값**
- `application.yml`에는 비밀값 없이 기본값만 둔다. 로컬 설정은 커밋하지 않는 `application-local.yml`에 둔다.
- API 키는 환경변수 `ANTHROPIC_API_KEY`로만 받는다.
- 로그에는 0010대로 설치 ID, 종류, 토큰 수, 응답 시간, 결과 코드만 남긴다.

**테스트와 CI**
- JUnit 5 + Spring Boot Test(`@WebMvcTest`, MockMvc)로 쓴다. 가짜 구현을 먼저 쓰고, 꼭 필요할 때만 MockK를 쓴다
  (서버는 JVM 전용이라 0008의 KMP 제약이 없다).
- CI에 서버 작업을 따로 둔다(Ubuntu, `cd server; ./gradlew test`).

## 고려한 대안

- 루트 빌드에 `include(":server")` — Kotlin 버전과 카탈로그를 하나로 관리할 수 있다. 하지만 Android 플러그인과 Spring
  플러그인이 한 빌드에 섞이고, 서버만 따로 여는 일반적인 작업 방식과 멀어진다.
- DTO를 공유하는 KMP 모듈(`:contract`) — 필드가 어긋나면 컴파일 에러로 잡는다. 하지만 같은 커밋끼리만 검사해서
  옛 앱과의 호환은 잡지 못하고, 서버 쪽 JSON·검증을 KMP 방식으로 하게 되어 실무 Spring과 멀어진다.
- WebFlux + 코루틴 — 논블로킹이라 앱의 코루틴과 모양이 비슷하다. 하지만 이벤트 루프를 막으면 안 되는 규칙이 서버
  전체에 걸리고, 이 서버의 부하에는 가상 스레드로 충분하다.
- Ktor Server — Kotlin다운 가벼운 서버지만, 실무 백엔드에서는 Spring이 훨씬 흔하다.
- Claude API를 Ktor Client로 직접 호출 — 스트리밍 파싱, 재시도, fallback을 직접 짜야 한다.
- 서버도 kotlinx-serialization — 0003의 원래 계획이지만, Spring 자료와 기능(Actuator 등)은 Jackson이 기본이다.

## 결과

- 2026-12-14 수정: 처음에는 JDK 25로 적었으나, 골격을 만들며 Java toolchain 21로 바꿨다. 이 PC의 `JAVA_HOME`이
  JDK 21이라 터미널 `./gradlew`가 바로 돌고, Spring Initializr 기본값과도 같다. 가상 스레드는 21부터 정식이다.

- 서버의 Kotlin 버전은 앱과 따로 관리한다. 한쪽을 올릴 때 다른 쪽도 확인한다.
- 0003은 "모노레포"는 그대로, "공유 DTO"만 이 ADR로 대체한다. `CLAUDE.md`의 DTO 규칙도 바꾼다.
- 서버 전용 규칙(패키지, 테스트, 설정)은 코드를 만들 때 `server/CLAUDE.md`에 둔다.
- 서버 배포(AWS 서울 리전, 한도 저장소, 비밀값 관리)는 별도 ADR로 정한다.
