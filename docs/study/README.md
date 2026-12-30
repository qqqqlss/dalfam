# 달팸 공부 노트

달팸을 만들면서 질문하고 알게 된 것을 모아 두는 노트입니다. 파일 하나에 개념 하나를 둡니다.

- **ADR**(`docs/adr/`)에는 "무엇을 왜 정했나"를 남깁니다. 프로젝트 기록이라 결정이 바뀌면 새 번호로 씁니다.
- **이 노트**에는 "그래서 나는 무엇을 배웠나"를 남깁니다. 내 공부용이라 언제든 고치고 덧붙입니다.
- 무엇을 언제 궁금해했는지는 [질문 기록](questions.md)에 있습니다.

## 복습하는 법

1. 파일을 열면 본문보다 **확인 질문**에 먼저 답해 봅니다. Claude에게 "코루틴 확인 질문 내 줘"처럼 말하고, 묻고 답하면서 확인해도 됩니다.
2. 막히는 질문만 본문에서 찾아 읽습니다.
3. 막힘없이 설명할 수 있으면 아래 지도의 단계를 "설명할 수 있음"으로 바꿉니다.

## 학습 지도

단계는 **배움**(읽고 비교해 봄) → **써 봄**(달팸 코드에 있음) → **설명할 수 있음**(확인 질문에 막힘없이 답함) 순서입니다.

### 모바일

| 노트 | 내용 | 단계 |
|---|---|---|
| [KMP](mobile/kmp.md) | 플랫폼 비교, `expect`/`actual`, 웹을 따로 만들 때 | 써 봄 |
| [Compose 화면 구조](mobile/compose.md) | 화면 = 함수 호출, 상태를 두는 곳, 남아 있는 XML | 써 봄 |
| [UDF와 ViewModel](mobile/udf-viewmodel.md) | 단방향 흐름, `UiState`, `onAction` | 써 봄 |
| [코루틴](mobile/coroutines.md) | `suspend`와 `Flow`, main-safe, Dispatcher 주입 | 써 봄 |
| [Navigation 3](mobile/navigation3.md) | Fragment·Navigation 2.x와 비교, 백스택 | 써 봄 |
| [Koin](mobile/koin.md) | DSL, Annotations, Hilt 비교 | 써 봄 |
| [Room 3](mobile/room.md) | DAO, 스키마, 타입 변환 | 써 봄 |
| [DataStore](mobile/datastore.md) | SharedPreferences와 비교, 주의점 | 써 봄 |
| [예정일 알림](mobile/notification.md) | AlarmManager와 WorkManager, 권한, 재부팅 | 써 봄 |
| [라이브러리 비교](mobile/libraries.md) | 분야별 올드 → 대안 → 선택 | 써 봄 |

### 서버

| 노트 | 내용 | 단계 |
|---|---|---|
| [Spring Boot](server/spring-boot.md) | 골격, 요청 흐름, 한도, 웹 스택, Gradle, IDE | 써 봄 |
| [통신 방식](server/communication.md) | HTTP, SSE, WebSocket, 앱 쪽 처리 | 써 봄 (SSE는 아직) |
| [앱과 서버의 DTO](server/dto.md) | 공유와 각자 정의, 옛 앱 호환 | 써 봄 |
| [Flyway](server/flyway.md) | DB 구조의 변경 이력, 언어별 도구 | 써 봄 |

### 인프라

| 노트 | 내용 | 단계 |
|---|---|---|
| [배포 순서와 서버·DB 묶음](infra/deploy-path.md) | EC2 → Docker → ECS, 서버와 DB의 흔한 묶음. **여기부터 읽기** | 배움 |
| [EC2의 역할과 DB를 두는 곳](infra/database-location.md) | 같은 EC2와 RDS 비교, 지킬 것 | 배움 |
| [EC2와 ECS 비교](infra/ec2-vs-ecs.md) | 각각 배우는 것, 비용, 주의할 점 | 배움 |
| [Docker](infra/docker.md) | ECS와의 관계, 기대하는 능력, 개발 PC에 필요한 이유, 장단점, WSL | 배움 |
| [컨테이너 운영과 비용](infra/container-operations.md) | ECS를 쓰는 이유, Kubernetes, 직접 운영 | 배움 |

### AI

| 노트 | 내용 | 단계 |
|---|---|---|
| [AI 연결 방식](ai/connection.md) | 구조, 호출 방식, 라이브러리 | 써 봄 |
| [대화형 AI와 맥락 조립](ai/chat.md) | 대화 기록을 두는 곳, 무엇을 보내나 | 배움 |
| [나에게 맞춘 AI](ai/customization.md) | 프롬프트, RAG, 파인튜닝 | 배움 |
| [AI 비용과 속도](ai/cost-and-speed.md) | 비용 어림, 모델 고르기, 남용 막기 | 써 봄 |

### 공통

| 노트 | 내용 | 단계 |
|---|---|---|
| [아키텍처와 UseCase](common/architecture.md) | 계층 나누기, 의존성 역전, UseCase | 써 봄 |
| [테스트](common/testing.md) | Fake, `DateProvider`, `runTest`, Testcontainers | 써 봄 |
| [협업과 프로젝트 운영](common/project-ops.md) | 브랜치, ADR, AGP 버전, API 키, 노트 도구 | 써 봄 |
| [주기 예측과 피임](common/cycle-prediction.md) | 계산 규칙과 한계, 앱의 입장 | 써 봄 |
| [ADR과 실제 코드가 다른 점](common/adr-gaps.md) | 문서와 코드가 갈린 곳 | — |

> 비교표 읽는 법: **올드**는 예전 Android에서 흔히 쓰던 방식, **대안**은 지금도 쓸 만한 다른 선택지, **선택**은 달팸이 고른 것입니다.
> 달팸은 KMP라서 "Android 전용(JVM 전용)이면 `commonMain`에서 못 쓴다"는 이유가 자주 나옵니다.

## 다음에 비교해 볼 것

학습 순서: Koin DSL ✅ → ViewModel·상태 ✅ → 다국어 ✅ → Koin Annotations ✅ → Navigation 3 ✅ → DataStore ✅ → 알림 ✅ → **서버(Spring Boot)**

| 다음 단계 | 무엇과 비교하나 |
|---|---|
| Navigation 3 | Fragment + Navigation XML, Navigation Compose 2.x |
| DataStore ✅ | `SharedPreferences` → [DataStore](mobile/datastore.md) |
| 예정일 알림 ✅ | `AlarmManager` vs `WorkManager`, Android 13+ 알림 권한, iOS `UNUserNotificationCenter` |
| 서버 | Spring MVC + 가상 스레드 vs WebFlux, Jackson vs kotlinx-serialization, Spring Boot vs Ktor Server ([서버 (Spring Boot)](server/spring-boot.md)) |

## 노트 관리 규칙

반복해서 읽을 노트라 **같은 내용은 한 곳에만** 둡니다.

1. 질문의 답은 맞는 주제 파일에 넣습니다. 이미 비슷한 항목이 있으면 새로 쓰지 않고 그 항목을 고치거나 보강합니다.
2. [질문 기록](questions.md)에는 날짜, 질문, 답이 있는 파일 링크만 남깁니다. 답 본문은 쓰지 않습니다.
3. 새 개념은 맞는 폴더에 새 파일로 만들고, 위 학습 지도에도 추가합니다. 파일은 "확인 질문 → 한눈에 → 본문" 순서로 씁니다.
4. 읽기 쉽게 씁니다.
   - 본문은 번호를 붙인 소제목으로 나누고, 한 문단은 한두 문장으로 씁니다.
   - 표는 목록 밖에 두고 4칸을 넘기지 않습니다. 비교는 표, 순서는 번호 목록으로 씁니다.
   - 달팸 코드에서 가져온 짧은 예시를 넣습니다.
5. 파일이 200줄쯤 넘으면 개념을 나눌 수 있는지 봅니다.
6. 소제목을 바꾸면 그 소제목으로 연결된 링크도 함께 고칩니다.
