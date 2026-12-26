# 라이브러리 비교 (ADR 0008)

[공부 노트 목차](../README.md)

## 확인 질문

- Retrofit, Hilt, `java.time`을 `commonMain`에서 못 쓰는 공통 이유는?
- Room 3, Koin, Navigation 3를 고른 이유를 한 줄씩 말할 수 있나?

## 한눈에

- 탈락한 이유는 대부분 하나입니다. **JVM이나 Android 전용이라 `commonMain`에서 못 씁니다.**
- 실무 Android에서는 Hilt, Retrofit, Room 2.x를 많이 만나므로 이름과 역할은 알아 둡니다.

## 본문

### 1. 달팸의 선택

| 분야 | 선택 | 한 줄 이유 |
|---|---|---|
| 로컬 DB | **Room 3** | KMP 중심, KSP 전용, 모든 API가 코루틴 |
| DI | **Koin + Compiler Plugin** | KMP 지원, 어노테이션 방식 |
| 화면 이동 | **Navigation 3** | 백스택을 내가 가진 리스트로 관리 |
| 설정 저장 | **DataStore** | 코루틴 기반, KMP 지원 |
| 네트워크 | **Ktor Client** | KMP 지원. Retrofit 같은 선언 방식이 필요하면 Ktorfit |
| 직렬화 | **kotlinx-serialization** | KMP 지원, Kotlin null 안전성 |
| 날짜 | **kotlinx-datetime** + `kotlin.time.Instant` | KMP 지원 |
| 테스트 대역 | **Fake 객체** | Google도 권장. 꼭 필요하면 Mokkery |

### 2. 고르지 않은 것

| 분야 | 올드 | 대안 |
|---|---|---|
| 로컬 DB | `SQLiteOpenHelper`: SQL·변환을 손으로, 컴파일 검사 없음 | Room 2.x / SQLDelight(SQL을 먼저 쓰고 코드 생성) / Realm(앞날 불투명) |
| DI | 직접 생성·싱글턴: 테스트에서 가짜로 바꾸기 어려움 | Dagger 2·Hilt(실무 표준, KMP 미지원) / Metro(컴파일 타임, KMP 지원, 1순위 대안) / kotlin-inject |
| 화면 이동 | Fragment + Navigation XML | Navigation Compose 2.x(백스택을 라이브러리가 숨김) / Voyager / Decompose |
| 설정 저장 | `SharedPreferences`: 동기 API라 메인 스레드를 막을 수 있음, Android 전용 | — |
| 네트워크 | — | Retrofit + OkHttp(실무 표준, JVM 전용) |
| 직렬화 | Gson: Kotlin null 안전성 무시 | Moshi(JVM 전용) |
| 날짜 | `Date`, `Calendar` | `java.time`(JVM 전용) |
| 테스트 대역 | Mockito(JVM 전용) | MockK(KMP 지원 제한적) |

### 3. 더 자세한 비교

[Room 3](room.md), [Koin](koin.md), [Navigation 3](navigation3.md), [DataStore](datastore.md)에 있습니다.

### 4. Firebase Remote Config를 쓸까

앱을 새로 배포하지 않고 앱의 동작을 바꾸는 서비스입니다. 콘솔에서 값을 바꾸면 앱이 받아 갑니다.

| 하고 싶은 일 | 맞는 도구 |
|---|---|
| AI 버튼 숨기기, 업데이트 안내, 문구 실험 | Remote Config |
| 하루 예산을 넘으면 AI 막기 | 서버 코드(`AiBudget`) |
| 예산 금액 바꾸기 | 서버 설정(`application.yml`, 환경변수) |

- **왜 비용을 막는 데는 못 쓰나**: 앱이 받는 값은 앱이 지켜 줄 때만 효과가 있습니다. 앱을 거치지 않고 서버를 부르면 소용이 없습니다. 막는 일은 서버가 합니다.
- **바로 바뀌나**: Android는 기본으로 12시간에 한 번만 새로 받습니다. 실시간 업데이트를 쓰면 더 빨리 받습니다.
- **`commonMain`에서 쓰려면**: Google 공식 SDK는 플랫폼별입니다. 공통 코드에서는 커뮤니티 라이브러리(GitLive `firebase-config`)를 쓰거나 `expect`/`actual`로 감쌉니다.

달팸은 아직 쓰지 않습니다. 필요해지면 KMP 지원과 Google로 나가는 데이터를 확인하고 ADR로 정합니다.
