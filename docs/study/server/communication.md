# 통신 방식 (HTTP, SSE, WebSocket)

[공부 노트 목차](../README.md)

## 세 줄 요약 (직접 쓰기)

1. (아직 안 씀)
2. (아직 안 씀)
3. (아직 안 씀)

## 확인 질문

- 일반 HTTP, 폴링, SSE, WebSocket의 차이를 비유로 설명할 수 있나?
- 달팸의 첫 분석은 일반 JSON, 추가 질문은 SSE로 정한 이유는?
- 화면을 나가면 네트워크 연결은 어떻게 끊기나?

## 본문

### 두 구간과 네 가지 방식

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

### 앱 쪽 처리: 지금 Room 흐름과 같고, 출처만 네트워크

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
