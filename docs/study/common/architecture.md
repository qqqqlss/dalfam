# 아키텍처와 UseCase

[공부 노트 목차](../README.md)

## 확인 질문

- `domain`이 Room을 몰라도 되는 이유를 "의존성 역전"으로 설명할 수 있나?
- 패키지로만 나누는 것과 Gradle 모듈로 나누는 것은 무엇이 다른가?
- `QaViewModel`에는 왜 UseCase가 없나?

## 한눈에

- 의존성은 안쪽(비즈니스 규칙)으로만 향합니다. `domain`은 아무것도 모릅니다.
- 계층은 폴더가 아니라 **Gradle 모듈**로 나눕니다. 규칙을 컴파일러가 지켜 줍니다.
- ViewModel은 항상 UseCase를 거칩니다.
- `domain`은 "무엇이 참인가", 화면은 "무엇을 보여 주나"를 맡습니다.

## 본문

### 1. 의존 방향

```
androidApp → shared → domain
             shared → data → domain
```

**의존성 역전**: `domain`이 `PeriodRepository` **인터페이스**를 정하고, `data`가 `PeriodRepositoryImpl`로 **구현**합니다. 그래서 `domain`은 Room을 몰라도 됩니다.

### 2. 계층을 어떻게 나누나 (ADR 0006)

| 구분 | 방식 | 특징 / 고르지 않은 이유 |
|---|---|---|
| 올드 | `app` 모듈 하나, Activity가 DB·네트워크까지 | 테스트 불가, 화면이 바뀌면 로직도 같이 바뀜 |
| 대안 | 모듈 하나 + 계층별 패키지(`domain/`, `data/`) | 흔한 입문 구조. 하지만 `domain`에서 Room을 import해도 빌드가 통과함 |
| 대안 | 모듈 하나 + 기능별 패키지 | 응집도는 좋지만 의존 방향을 강제하지 못함 |
| 대안 | 기능 × 계층 모듈(Now in Android) | 팀이 크거나 빌드가 느릴 때 이득. 혼자 하는 초기엔 설정 비용이 큼 |
| **선택** | **계층별 Gradle 모듈(`domain`/`data`/`shared`)** | 의존 방향을 어기면 **컴파일 에러** |

**패키지는 의존을 막지 못합니다.** Kotlin에는 package-private이 없습니다. 패키지는 찾기 쉽게 하는 용도이고, 막는 건 모듈의 몫입니다.

### 3. 모듈 안 패키지는 기능 → 계층

`domain/cycle/usecase/...`처럼 기능으로 먼저 나눕니다.

| 구분 | 방식 | 특징 |
|---|---|---|
| 대안 | 계층별(`model/`, `usecase/`) | 파일이 적을 땐 간단. 기능이 늘면 한 폴더에 관계없는 파일이 쌓임 |
| 대안 | 기능별, 하위 폴더 없음 | 파일이 10개를 넘으면 찾기 어려움. 작은 기능엔 이 형태 그대로 씀 |
| **선택** | **기능 → 계층** | 기능 하나를 고칠 때 한 폴더 안에서 끝남 |

### 4. UseCase를 어떻게 쓰나 (ADR 0006)

| 구분 | 방식 | 특징 / 고르지 않은 이유 |
|---|---|---|
| 대안 | 로직이 있을 때만 UseCase (Google 가이드: domain 계층은 선택) | 실용적이지만 "이건 필요한가"를 매번 판단해야 함 |
| 대안 | UseCase 없이 Repository만 (계층형 MVVM) | 계산 로직이 ViewModel에 쌓임 |
| 대안 | 기능별 묶음 클래스(`CycleInteractor`) | 클래스가 커지고 의존성이 늘어남 |
| **선택** | **ViewModel은 항상 UseCase를 거침** | 기준이 단순함. 대신 값을 전달만 하는 UseCase도 생김 |

**가져올 데이터가 없으면 UseCase도 없습니다** (2026-12-13, `QaViewModel`)

규칙의 뜻은 "데이터는 UseCase를 거쳐서만 가져온다"입니다. 여성 건강 상식 Q&A는 앱에 들어 있는 고정 문구이고, ViewModel이 든 것은 "어떤 질문이 펼쳐졌나"뿐입니다. 그래서 아무것도 주입받지 않습니다.

- `GetQaTopicsUseCase`를 만들면 `domain`이 화면 문구 목록을 알게 됩니다. 규칙을 지키려다 계층이 섞이는 셈입니다.
- 글을 서버나 DB에서 받게 되면 그때 `ObserveHealthArticlesUseCase` 같은 것을 만듭니다. "단순 조회도 UseCase를 만든다"는 이때 적용됩니다.

### 5. 구현은 숨기고, 모델은 계층마다 따로

- **`internal`로 숨깁니다.** `PeriodRepositoryImpl`, `PeriodDao`, `DalfamDatabase`는 `data` 밖에서 보이지 않습니다. 밖에서는 Koin 모듈(`DataModule`)과 인터페이스로만 씁니다.
- **계층마다 자기 모델을 씁니다.** 변환 함수(`toDomain()`, `toEntity()`)는 바깥 계층인 `data`에 둡니다.

| 계층 | 모델 |
|---|---|
| `data` | `PeriodEntity` (Room) |
| `domain` | `Period` |
| `shared` | `HomeUiState` |

### 6. 달력으로 보는 역할 나누기

**무엇이 참인가 / 무엇을 보여 주나**

- `domain`의 `PeriodCalendar`는 한 날짜가 생리 기간이면서 가임기일 수도 있게 겹쳐 담습니다.
- 한 칸에 무엇을 앞세울지(기록 > 예정 > 배란 예상 > 가임기)는 `CalendarScreen`의 `DayMark`가 정합니다. 표시 순서는 디자인과 함께 바뀌는 것이라 `domain`에 두지 않습니다.

**UseCase 재사용**

달력과 홈은 같은 `PredictCycleUseCase`를 씁니다. 계산 규칙이 한 곳에만 있어서 두 화면이 다른 날짜를 말할 일이 없습니다.

세 주기를 내다볼 때는 앞 결과로 다음 값을 만드는 `generateSequence`를 썼습니다. `for`와 가변 변수 없이, 필요한 만큼만 계산합니다.

```kotlin
generateSequence(predictCycle(current.startDate, stats)) { previous ->
    predictCycle(previous.nextPeriodStart, stats)
}.take(PREDICTED_CYCLES).toList()
```
