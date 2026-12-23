# 코루틴

[공부 노트 목차](../README.md)

## 세 줄 요약 (직접 쓰기)

1. (아직 안 씀)
2. (아직 안 씀)
3. (아직 안 씀)

## 확인 질문

- `suspend`와 `Flow`는 각각 언제 쓰나?
- "main-safe"는 무슨 뜻이고, 달팸에서는 누가 책임지나?
- 코루틴 안에서 `runCatching`을 쓰면 왜 안 되나?

## 본문

### 비교: 비동기 (ADR 0007)

| 구분 | 방식 | 특징 / 고르지 않은 이유 |
|---|---|---|
| 올드 | 콜백, `AsyncTask` | 콜백 중첩, 취소·에러 처리가 흩어짐. `AsyncTask`는 삭제됨 |
| 대안 | RxJava | 강력하지만 학습 비용이 크고 KMP 미지원. Room 3는 코루틴 API만 제공 |
| **선택** | **코루틴** (`suspend` = 한 번 받는 결과, `Flow` = 계속 바뀌는 데이터) | Room 3·DataStore·Ktor가 모두 코루틴 기반 |

### 개념

- **main-safe**: 스레드 전환은 `data`가 책임집니다. `PeriodRepositoryImpl`이 `withContext(ioDispatcher)`·`flowOn(ioDispatcher)`로 바꾸고, 부르는 쪽은 그냥 부릅니다.
- **Dispatcher 주입**: `Dispatchers.IO`를 코드에 직접 쓰지 않고 Koin으로 넣어 줍니다. 테스트에서 테스트용 Dispatcher로 바꾸기 위해서입니다.
- **`viewModelScope`**: ViewModel이 버려지면 그 안의 코루틴이 자동으로 취소됩니다. `GlobalScope`와 운영 코드의 `runBlocking`은 금지입니다.
- **`runCatching`은 코루틴 안에서 쓰지 않는다**: `CancellationException`(취소 신호)까지 잡아 버려서 취소가 제대로 안 됩니다.
