# 달팸 서버 규칙

AI 주기 상태 요약(ADR 0010)을 중계하는 Spring Boot 서버. 출시 전 테스트까지는 `/ai/status`(상태 요약)만 만들고, 끝나면 `/ai/chat`(추가 질문)을 더한다(ADR 0012). 구성의 이유는 ADR 0011에 있다.
루트 `CLAUDE.md`의 건강 데이터·비밀값·브랜치·커밋 규칙은 여기에도 그대로 적용한다. "공통 코드"·"아키텍처" 규칙은 앱 전용이다.

## 프로젝트
- 루트와 별개인 독립 Gradle 빌드다. 자기 wrapper(`server/gradlew`)와 버전 카탈로그(`server/gradle/libs.versions.toml`)를 쓴다.
- 버전은 카탈로그에만 쓴다. Spring Boot BOM이 관리하는 라이브러리는 버전을 적지 않는다.
- Java toolchain은 21이다. Kotlin 버전은 앱과 맞춰 함께 올린다.

## 코드
- 패키지는 기능 먼저(`status/`, `quota/`), 그 안은 `XxxController` → `XxxService` → 저장소. AI 호출은 `ai/`, 여러 기능이 쓰는 코드는 `common/`.
- 앱과 코드를 공유하지 않는다. DTO는 서버에 따로 두고 Jackson으로 읽는다. 요청 검증은 `@Valid`.
- API는 공개 계약이다. 필드는 추가만 하고(기본값 있는 선택 필드), 이름 바꾸기·삭제는 하지 않는다. 요청·응답 예시는 `src/test/resources/contract/`에 두고 테스트로 검사한다.
- 오류 응답은 `@RestControllerAdvice` 한 곳에서 만든다.
- Claude 호출은 인터페이스 뒤에 둔다. 테스트에서 실제 API를 부르지 않는다.

## 민감정보
- 스냅샷, 질문, 답을 로그·예외 메시지에 넣지 않는다. Spring이 처리하지 못한 요청 오류는 받은 값까지 로그에 남기므로 `ApiExceptionHandler`에서 받는다. 남기는 것은 설치 ID, 종류, 토큰 수, 응답 시간, 결과 코드뿐이다.
- API 키는 환경변수 `ANTHROPIC_API_KEY`로만 받는다. `application.yml`에 비밀값을 쓰지 않는다.

## 명령

```bash
cd server
./gradlew test       # 테스트
./gradlew bootRun    # 로컬 서버(http://localhost:8080, 상태 확인: /actuator/health)
./gradlew build      # 실행 jar: build/libs/
```
