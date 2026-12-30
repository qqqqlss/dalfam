# 달팸 서버 규칙

AI 주기 상태 요약(ADR 0010)을 중계하는 Spring Boot 서버. `/ai/status`(상태 요약)에 이어 `/ai/chat`(추가 질문)까지 만들고 출시 전 테스트를 한다(ADR 0015). 구글 계정 로그인과 기록 동기화도 맡는다(ADR 0018). 구성의 이유는 ADR 0011에 있다.
루트 `CLAUDE.md`의 건강 데이터·비밀값·브랜치·커밋 규칙은 여기에도 그대로 적용한다. "공통 코드"·"아키텍처" 규칙은 앱 전용이다.

## 프로젝트
- 루트와 별개인 독립 Gradle 빌드다. 자기 wrapper(`server/gradlew`)와 버전 카탈로그(`server/gradle/libs.versions.toml`)를 쓴다.
- 버전은 카탈로그에만 쓴다. Spring Boot BOM이 관리하는 라이브러리는 버전을 적지 않는다.
- Java toolchain은 21이다. Kotlin 버전은 앱과 맞춰 함께 올린다.

## 코드
- 패키지는 기능 먼저(`status/`, `quota/`, `auth/`), 그 안은 `XxxController` → `XxxService` → 저장소. AI 호출은 `ai/`, 여러 기능이 쓰는 코드는 `common/`.
- 앱과 코드를 공유하지 않는다. DTO는 서버에 따로 두고 Jackson으로 읽는다. 요청 검증은 `@Valid`.
- API는 공개 계약이다. 필드는 추가만 하고(기본값 있는 선택 필드), 이름 바꾸기·삭제는 하지 않는다. 요청·응답 예시는 `src/test/resources/contract/`에 두고 테스트로 검사한다.
- 오류 응답은 `@RestControllerAdvice` 한 곳에서 만든다.
- Claude 호출은 인터페이스(`AiClient`) 뒤에 둔다. 테스트에서 실제 API를 부르지 않는다. SDK가 만드는 요청은 로컬 가짜 HTTP 서버로 확인한다(`ClaudeAiClientTest`).
- 어떤 AI를 쓸지는 `dalfam.ai.provider`가 정한다. 기본은 `fake`(키·비용 없음), 실제 Claude는 `claude`. 모델과 effort도 설정에 있다.
- 서버 전체의 하루 AI 예산(ADR 0017)은 `AiBudget`이 센다. 돈이 드는 `AiClient`를 만들거나 새 호출을 더하면, 부르기 바로 전에 `requireAvailable()`로 확인하고 부른 뒤에 `record()`로 금액을 더한다. 실패해도 돈이 들었을 수 있으면 더한다.
- 모델을 바꾸면 `dalfam.ai.budget.prices`에 단가도 적는다. 공식 가격표에서 옮겨 적고, 없으면 서버가 켜지지 않는다. 금액은 메모리에 있어 서버를 다시 켜면 0부터 센다.
- 로그인(`auth/`): 앱이 보낸 구글 ID 토큰을 확인하고(`GoogleIdTokenVerifier`), 우리 토큰을 발급한다. 액세스 토큰은 HS256 JWT(15분), 리프레시 토큰은 무작위 값(30일)이고 쓸 때마다 바뀐다. 이미 쓴 리프레시 토큰이 다시 오면 그 사용자의 토큰을 모두 끊는다. 테스트에서 실제 구글을 부르지 않는다.
- 서버 DB는 PostgreSQL 18이다(ADR 0020). 사용자는 DB에 있고, 리프레시 토큰·AI 한도·하루 예산은 아직 메모리에 있다. 서버를 다시 켜면 모두 다시 로그인해야 하지만 사용자 ID는 그대로다.
- 테이블은 `src/main/resources/db/migration/`의 Flyway SQL로만 바꾼다. develop에 머지된 파일은 고치지 않고 다음 번호 파일을 만든다. Hibernate는 엔티티와 테이블이 맞는지만 검사한다(`ddl-auto: validate`).
- JPA 엔티티(`XxxEntity`)는 저장소 밖으로 내보내지 않고 도메인 모델(`User` 등)로 바꾼다.
- DB가 필요한 테스트는 `@Import(TestDatabase::class)`로 실제 PostgreSQL을 띄운다(Testcontainers). DB 없이 Service만 볼 때는 테스트 폴더의 메모리 구현을 쓴다. 이미지 버전을 바꾸면 `compose.yaml`과 `TestDatabase.kt`를 함께 고친다.
- AI 지시문은 `src/main/resources/prompts/`에 둔다. 상황에 따라 달라지는 규칙은 파일을 나누고, 코드가 상황을 판단해 맞는 것만 보낸다. 진료 상담 이유처럼 틀리면 안 되는 것은 AI에 맡기지 않고 코드로 만든다.

## 민감정보
- 스냅샷, 질문, 답을 로그·예외 메시지에 넣지 않는다. Spring이 처리하지 못한 요청 오류는 받은 값까지 로그에 남기므로 `ApiExceptionHandler`에서 받는다. 남기는 것은 사용자 ID, 종류, 토큰 수, 응답 시간, 결과 코드뿐이다.
- 토큰(구글 ID 토큰, 액세스·리프레시 토큰)과 구글 계정 정보는 로그·예외 메시지에 넣지 않는다. 남기는 것은 사용자 ID까지다. 리프레시 토큰은 저장소에도 해시만 둔다.
- SDK 예외의 메시지에는 주고받은 내용이 들어 있을 수 있다. 원인 예외로 이어 붙이지 않고 결과 코드만 남긴다.
- PostgreSQL의 유니크 오류 메시지에는 겹친 값(구글 계정 ID 등)이 들어 있고, Hibernate가 그 메시지를 로그에 남긴다. 겹칠 수 있는 저장은 오류를 잡지 말고 `on conflict`로 처리한다.
- DB 비밀번호는 환경변수 `DALFAM_DB_PASSWORD`로만 받는다. 로컬에서는 `server/.env`에 적고, `docker compose`와 `bootRun`이 같은 값을 읽는다.
- API 키는 환경변수 `ANTHROPIC_API_KEY`로만 받는다. `application.yml`에 비밀값을 쓰지 않는다. 로컬에서는 커밋되지 않는 `server/.env`에 적고, `bootRun`이 서버 프로세스에만 넣는다. PC 전체 환경변수로 두면 같은 이름을 읽는 다른 도구(Claude Code 등)도 그 키를 쓸 수 있다.
- 토큰 서명 비밀값은 환경변수 `DALFAM_AUTH_JWT_SECRET`(32바이트 이상을 Base64로)으로만 받는다. 없거나 짧으면 서버가 켜지지 않는다. 로컬에서는 `server/.env`에 적는다. 바꾸면 발급한 토큰이 모두 무효가 된다.
- 구글 로그인을 받으려면 Google Cloud Console에서 만든 OAuth **웹** 클라이언트 ID를 `DALFAM_AUTH_GOOGLE_CLIENT_IDS`로 넣는다(비밀값은 아니다). 비어 있으면 모든 구글 로그인을 거절한다.

## 명령

```bash
cd server
docker compose up -d # 로컬 PostgreSQL 켜기. server/.env에 DALFAM_DB_PASSWORD가 있어야 한다. 끄기: docker compose down
./gradlew test       # 테스트. Docker가 켜져 있어야 한다(테스트용 DB는 스스로 띄우고 지운다)
./gradlew bootRun    # 로컬 서버(http://localhost:8080, 상태 확인: /actuator/health). 로컬 PostgreSQL이 켜져 있고, server/.env에 DALFAM_AUTH_JWT_SECRET과 DALFAM_DB_PASSWORD가 있어야 한다
./gradlew build      # 실행 jar: build/libs/

# 실제 Claude로 실행(호출마다 비용이 든다). 먼저 server/.env에 ANTHROPIC_API_KEY=... 한 줄을 적는다.
./gradlew bootRun --args='--dalfam.ai.provider=claude'

# 가상의 기록 19개를 실제 Claude에 물어 eval/status-answers.md에 답을 남긴다(비용이 든다). 지시문이나 모델을 바꾸면 돌려서 답을 읽고 견준다.
./gradlew evalStatus

# 앱(디버그 빌드)에서 로컬 서버를 부르려면 휴대폰·에뮬레이터의 localhost를 PC로 잇는다. 기기를 다시 연결하면 다시 한다.
adb reverse tcp:8080 tcp:8080
```
