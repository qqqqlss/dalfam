# 코루틴

[공부 노트 목차](../README.md)

## 확인 질문

- `suspend`와 `Flow`는 각각 언제 쓰나?
- "main-safe"는 무슨 뜻이고, 달팸에서는 누가 책임지나?
- 코루틴 안에서 `runCatching`을 쓰면 왜 안 되나?

## 한눈에

- 한 번 받는 결과는 `suspend`, 계속 바뀌는 데이터는 `Flow`입니다.
- 스레드 전환은 `data`가 맡습니다. 부르는 쪽은 그냥 부릅니다.
- Dispatcher는 직접 쓰지 않고 주입받습니다.
- 코루틴 안에서 `runCatching`은 쓰지 않습니다.

## 본문

### 1. 왜 코루틴인가 (ADR 0007)

| 구분 | 방식 | 특징 / 고르지 않은 이유 |
|---|---|---|
| 올드 | 콜백, `AsyncTask` | 콜백 중첩, 취소·에러 처리가 흩어짐. `AsyncTask`는 삭제됨 |
| 대안 | RxJava | 강력하지만 학습 비용이 크고 KMP 미지원. Room 3는 코루틴 API만 제공 |
| **선택** | **코루틴** | Room 3·DataStore·Ktor가 모두 코루틴 기반 |

### 2. `suspend`와 `Flow`

| | 언제 | 예 |
|---|---|---|
| `suspend` | 한 번 받고 끝나는 결과 | 저장하기, 목록 한 번 읽기 |
| `Flow` | 계속 바뀌는 데이터 | DB 기록 지켜보기 |

### 3. 스레드는 `data`가 바꾼다 (main-safe)

**main-safe**는 메인 스레드에서 그냥 불러도 화면이 멈추지 않는다는 뜻입니다. `PeriodRepositoryImpl`이 안에서 스레드를 바꿔 줍니다.

```kotlin
override fun observePeriods(): Flow<List<Period>> =
    dao.observeAll()
        .map { entities -> entities.map { it.toDomain() } }
        .flowOn(ioDispatcher)                       // Flow는 flowOn

override suspend fun getPeriods(): List<Period> =
    withContext(ioDispatcher) { ... }               // suspend는 withContext
```

### 4. Dispatcher는 주입받는다

`Dispatchers.IO`를 코드에 직접 쓰지 않고 Koin으로 넣어 줍니다. 테스트에서 테스트용 Dispatcher로 바꾸기 위해서입니다.

### 5. 취소를 지킨다

- **`viewModelScope`**: ViewModel이 버려지면 그 안의 코루틴도 자동으로 취소됩니다.
- **금지**: `GlobalScope`, 운영 코드의 `runBlocking`.
- **`runCatching`을 쓰지 않는 이유**: 취소 신호인 `CancellationException`까지 잡아 버려서, 취소가 제대로 되지 않습니다.
