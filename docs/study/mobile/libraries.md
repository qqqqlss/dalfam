# 라이브러리 비교 (ADR 0008)

[공부 노트 목차](../README.md)

## 세 줄 요약 (직접 쓰기)

1. (아직 안 씀)
2. (아직 안 씀)
3. (아직 안 씀)

## 확인 질문

- Retrofit, Hilt, `java.time`을 `commonMain`에서 못 쓰는 공통 이유는?
- Room 3, Koin, Navigation 3를 고른 이유를 한 줄씩 말할 수 있나?

## 본문

| 분야 | 올드 | 대안 | **선택** |
|---|---|---|---|
| 로컬 DB | `SQLiteOpenHelper` 직접 사용 (SQL·변환을 손으로, 컴파일 검사 없음) | Room 2.x, SQLDelight(SQL 먼저 쓰고 코드 생성), Realm(앞날 불투명) | **Room 3** — KMP 중심, KSP 전용, 모든 API가 코루틴 |
| DI | 직접 생성·싱글턴 (테스트에서 가짜로 바꾸기 어려움) | Dagger 2 / Hilt(실무 표준, KMP 미지원), Metro(컴파일 타임, KMP 지원, 1순위 대안), kotlin-inject | **Koin + Compiler Plugin** (어노테이션 방식) |
| 화면 이동 | Fragment + Navigation XML | Navigation Compose 2.x(백스택을 라이브러리가 숨김), Voyager, Decompose | **Navigation 3** — 백스택을 내가 가진 리스트로 관리 |
| 설정 저장 | `SharedPreferences` (동기 API, 메인 스레드를 막을 수 있음, Android 전용) | — | **DataStore** |
| 네트워크 | — | Retrofit + OkHttp (실무 표준, JVM 전용) | **Ktor Client** (+ Retrofit 같은 선언 방식이 필요하면 Ktorfit) |
| 직렬화 | Gson (Kotlin null 안전성 무시) | Moshi (JVM 전용) | **kotlinx-serialization** |
| 날짜 | `Date`, `Calendar` | `java.time` (JVM 전용) | **kotlinx-datetime** + `kotlin.time.Instant` |
| 테스트 대역 | Mockito (JVM 전용) | MockK (KMP 지원 제한적) | **Fake 객체** (Google도 권장), 꼭 필요하면 Mokkery |
