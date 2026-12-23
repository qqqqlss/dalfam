# 통신 방식 (HTTP, SSE, WebSocket)

[공부 노트 목차](../README.md)

## 확인 질문

- 일반 HTTP, 폴링, SSE, WebSocket의 차이를 비유로 설명할 수 있나?
- 달팸의 첫 분석은 일반 JSON, 추가 질문은 SSE로 정한 이유는?
- 화면을 나가면 네트워크 연결은 어떻게 끊기나?

## 한눈에

- 구간은 둘입니다. **앱 ↔ 우리 서버**, **우리 서버 ↔ Claude**. 둘 다 HTTP 위에서 주고받습니다.
- 답이 한 번에 필요하면 일반 HTTP, 글자를 흘려보내려면 SSE입니다.
- 앱은 한 번 보내고 기다립니다. 계속 다시 묻지 않습니다.
- 앱 쪽 구조는 Room과 같고, 데이터의 출처만 네트워크로 바뀝니다.

> 지금 코드에는 일반 JSON으로 받는 첫 분석(`/ai/status`)만 있습니다. SSE와 추가 질문은 계획입니다.

## 본문

### 1. HTTP 기본

식당 주문과 같습니다. 주문서(요청)를 내면 음식(응답)이 한 번에 나오고 끝납니다.

| | 들어 있는 것 |
|---|---|
| 요청 | 메서드(`POST`) + 주소(`/ai/chat`) + 헤더(`Authorization` 같은 꼬리표) + 본문(JSON) |
| 응답 | 상태 코드 + 본문(JSON) |

| 상태 코드 | 뜻 |
|---|---|
| `200` | 성공 |
| `400` | 요청이 잘못됨 |
| `401` | 로그인이 필요하거나 토큰이 만료됨 |
| `429` | 한도 초과 |
| `500` | 서버 오류 |

### 2. 네 가지 방식

AI 답은 다 만들어지는 데 몇 초가 걸립니다(달팸 규모는 대략 2~10초, 길고 어려운 답은 수십 초). 일반 HTTP면 그동안 빈 화면이다가 한꺼번에 보입니다. 그래서 다른 방식이 필요합니다.

| 방식 | 비유 | 방향 | 쓰는 곳 |
|---|---|---|---|
| 일반 HTTP | 음식이 다 되면 한 번에 | 요청 1 → 응답 1 | 대부분의 API. 달팸의 **첫 분석** |
| 폴링 | 손님이 1초마다 "아직이에요?" | 요청을 계속 반복 | 오래된 방식. 요청이 낭비됨 |
| **SSE** | 주문 한 번에, 나오는 대로 하나씩 | 서버 → 앱, 연결을 열어 둠 | AI 글자 흘리기. 달팸의 **추가 질문** |
| WebSocket | 전화 통화 | 양방향 | 채팅방, 게임, 실시간 음성 |

첫 분석이 일반 HTTP인 이유는 카드를 그리려면 JSON이 다 와야 하기 때문입니다.

### 3. SSE 응답의 모양

`Content-Type: text/event-stream`으로 시작하고, 빈 줄로 구분된 이벤트가 여러 번 옵니다.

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

앱은 `delta`가 올 때마다 글자를 이어 붙이고, `done`에서 남은 횟수를 갱신합니다. 한도 초과처럼 시작부터 안 되는 경우는 스트림을 열지 않고 일반 응답(`429` + JSON)으로 끝냅니다.

### 4. 구간마다 쓰는 방식

| 구간 | 방식 | 누가 처리 |
|---|---|---|
| 앱 → 서버 | HTTP `POST` + JSON | 앱: Ktor Client(`data`) |
| 서버 → 앱 | 첫 분석은 일반 JSON, 추가 질문은 SSE | 서버: Spring MVC |
| 서버 ↔ Claude | HTTPS `POST`, 스트리밍은 SSE | Claude Java SDK |

서버는 **중계 파이프**입니다. Claude API도 스트리밍을 SSE로 보내므로, 조각이 오면 바로 앱으로 넘깁니다.

### 5. 앱 쪽 처리

`PeriodRepository`가 Room에서 `Flow`로 기록을 흘려주던 구조를 그대로 씁니다. 추가 질문의 계획입니다.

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
| `domain` | Repository 인터페이스, 스냅샷 계산 UseCase | `PeriodRepository`, `ObserveCycleStatusUseCase` |
| `data` | Ktor Client, 서버 DTO와 변환, 로그인 토큰 싣기, 오류를 도메인 결과로 바꾸기 | `PeriodRepositoryImpl`, `CyclePreferencesRepositoryImpl` |
| `shared` | `AiChatViewModel` + `AiChatUiState` + `AiChatAction` | `HomeViewModel` |

- 첫 분석은 한 번 받는 결과라 `suspend fun analyze(...)`, 추가 질문은 계속 오는 데이터라 `fun ask(...): Flow<AiChatEvent>`입니다(ADR 0007).
- 로그인 토큰은 Ktor의 `Auth` 플러그인이 요청마다 싣습니다(`Authorization: Bearer ...`). `401`이 오면 리프레시 토큰으로 새 토큰을 받아 같은 요청을 다시 보냅니다(`BearerAuth.kt`).
- `429`는 "한도 초과"라는 도메인 결과로 바꿉니다.
- `AiChatUiState`에는 분석 카드, 대화 목록, 흘러오는 글, 남은 횟수, 전송 중, 오류, 동의 여부가 들어갑니다.

**보내고 기다린다**

요청은 한 번만 보내고 연결을 열어 둡니다. 기다리는 동안 코루틴이 `suspend`로 쉬기만 해서 메인 스레드는 막히지 않습니다.

```
앱    ──요청 1번──▶ 서버
앱    (기다림…)
앱 ◀── "스트레스나" ──    ← 깨어나 표시, 다시 기다림
앱 ◀── " 수면 변화가" ──  ← 깨어나 이어 붙임
앱 ◀── done(남은 2) ──    ← 연결 닫힘
```

너무 오래 아무것도 안 오면 타임아웃으로 끊고 "다시 시도"를 보여 줍니다. 서버는 예약한 한도를 돌려줍니다.

**알아 둘 것**

- **화면에 그리기**: `viewModelScope.launch`에서 `ask()`를 `collect`하면서 `Delta`마다 글에 이어 붙입니다. 상태가 바뀔 때마다 다시 그려져서 글자가 흘러나오는 것처럼 보입니다.
- **화면을 나가면 연결도 끊깁니다.** `viewModelScope`가 취소되면 그 취소가 Ktor 요청까지 전해집니다. 구조적 동시성 덕분에 정리 코드가 필요 없습니다.
- **동의가 먼저입니다.** 동의하지 않았으면 Repository를 아예 부르지 않습니다(ADR 0010).
- **오늘의 대화는 기기에만** 둡니다(Room 또는 DataStore). 다음 질문을 보낼 때 함께 보냅니다.

### 6. 로컬에서 앱과 서버 잇기

Ktor는 Android에서 OkHttp, iOS에서 Darwin 엔진을 씁니다. Android는 매니페스트에 `INTERNET` 권한이 필요합니다.

| 앱을 돌리는 곳 | PC 서버에 닿는 법 |
|---|---|
| Android 에뮬레이터·휴대폰 | `adb reverse tcp:8080 tcp:8080` 실행 뒤 `http://localhost:8080` |
| iOS 시뮬레이터 | 그대로 `http://localhost:8080` (Mac과 네트워크를 같이 씀) |

- 에뮬레이터 안의 `localhost`는 원래 에뮬레이터 자신입니다. `adb reverse`가 PC로 이어 줍니다. 다시 연결하면 다시 실행합니다.
- 흔히 쓰는 `http://10.0.2.2:8080`은 달팸에서 쓸 수 없습니다. Android 17(targetSdk 37)이 로컬 네트워크 접속을 막습니다(`DataPlatformModule`).
- Android는 암호화 안 된 `http://`를 기본으로 막습니다. 디버그 빌드에서만 허용하고, 배포 서버는 `https://`를 씁니다.
