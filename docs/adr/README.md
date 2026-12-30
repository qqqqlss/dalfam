# 아키텍처 결정 기록 (ADR)

되돌리기 어렵거나 구조에 영향을 주는 결정과 그 이유를 남긴다. "무엇을"은 코드와 `CLAUDE.md`에, "왜"는 여기에.

## 작성법

1. `0000-template.md`를 복사해 다음 번호로 만든다 (`0005-제목.md`).
2. 결정을 바꿀 때는 기존 문서를 고치지 않고 새 ADR을 쓴 뒤, 이전 문서의 상태를 "NNNN으로 대체"로 바꾼다.

## 목록

| 번호 | 제목 | 상태 |
|---|---|---|
| [0001](0001-kotlin-multiplatform.md) | Kotlin Multiplatform + Compose Multiplatform, Android 우선 | 채택 |
| [0002](0002-local-only-health-data.md) | 생리 기록은 기기 로컬에만 저장 | 0018로 대체 |
| [0003](0003-monorepo-shared-dto.md) | 모노레포와 공유 DTO | 채택 (공유 DTO는 0011로 대체) |
| [0004](0004-public-repo-secrets.md) | public 저장소 운영과 비밀값 관리 | 채택 |
| [0005](0005-git-flow.md) | 브랜치 전략: Git Flow | 채택 |
| [0006](0006-clean-architecture-modules.md) | 클린 아키텍처: 계층별 Gradle 모듈과 UseCase | 채택 |
| [0007](0007-coroutines-udf.md) | 비동기는 코루틴, UI 상태는 단방향 데이터 흐름(UDF) | 채택 |
| [0008](0008-libraries-and-tech-policy.md) | 라이브러리 선택과 최신 기술 도입 기준 | 채택 |
| [0009](0009-period-reminder-scheduling.md) | 예정일 알림: 시각을 정해 예약하고, 바뀌면 다시 예약 | 채택 |
| [0010](0010-ai-cycle-status-chat.md) | AI 주기 상태 요약 대화: 요약만 보내고, 하루 횟수를 서버가 센다 | 채택 (만드는 순서는 0015, 보내는 데이터는 0013, 모델은 0014, 한도 단위는 0018) |
| [0011](0011-server-spring-boot-setup.md) | 서버 구성: 일반적인 Spring Boot 프로젝트로 따로 둔다 | 채택 (배포 리전은 0019) |
| [0012](0012-ai-status-only-before-release.md) | AI 기능 순서: 출시 전 테스트는 상태 요약만, 끝나면 대화형으로 | 순서는 0015로 대체 (API 주소는 유지) |
| [0013](0013-send-start-dates-to-ai.md) | AI 상태 요약: 기록으로 가능성을 따져 걱정을 덜어 준다 | 채택 |
| [0014](0014-haiku-for-status.md) | AI 상태 요약 모델: Haiku 5.5만 쓴다 | 채택 |
| [0015](0015-ai-chat-before-release-test.md) | AI 기능 순서: 추가 질문(대화형)까지 만들고 출시 전 테스트를 한다 | 채택 |
| [0016](0016-theme-color-and-cycle-colors.md) | 테마 색은 고를 수 있게, 주기의 뜻을 가진 색은 고정 | 채택 |
| [0017](0017-ai-cost-guards.md) | AI 비용 안전장치: 계정별 한도 바깥에 서버 하루 예산과 제공사 월 한도를 겹친다 | 채택 (금액을 두는 곳은 0020) |
| [0018](0018-google-login-and-record-sync.md) | 구글 계정 로그인과 생리 기록 서버 동기화 | 채택 (서울 리전 조건은 0019로 대체) |
| [0019](0019-server-region-sydney.md) | 서버 리전은 시드니: 서울 조건을 없애고, 국외 이전을 알리고 동의받는다 | 채택 |
| [0020](0020-server-database-and-sync.md) | 서버 DB: PostgreSQL 18, 테이블과 동기화 규칙 | 채택 |
