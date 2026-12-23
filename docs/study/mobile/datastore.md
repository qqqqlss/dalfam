# DataStore

[공부 노트 목차](../README.md)

## 세 줄 요약 (직접 쓰기)

1. (아직 안 씀)
2. (아직 안 씀)
3. (아직 안 씀)

## 확인 질문

- Room과 DataStore는 각각 어떤 데이터에 맞나?
- `SharedPreferences`의 어떤 문제를 DataStore가 풀어 주나?
- 같은 파일에 DataStore를 두 개 만들면 어떻게 되나?

## 본문

달팸은 생리 기록은 Room, 설정값(평소 주기·생리 기간)은 DataStore에 둡니다(2026-12-13, `datastore-preferences-core` 1.3.0). 목록·검색이 필요한 데이터는 DB, 키 몇 개짜리 설정은 DataStore가 맞습니다.

### SharedPreferences와 비교

| | SharedPreferences (올드) | Preferences DataStore (지금) |
|---|---|---|
| 플랫폼 | Android 전용 | KMP(commonMain). iOS도 같은 코드 |
| 읽기 | `prefs.getInt("key", 28)` 동기 호출. 첫 호출이 메인 스레드에서 파일을 읽어 버벅일 수 있음 | `dataStore.data: Flow<Preferences>`. 바뀌면 새 값이 저절로 옴 |
| 쓰기 | `edit().putInt().apply()`(언제 끝나는지 모름) / `commit()`(메인 스레드를 막음) 중 고르기 | `dataStore.edit { }` 하나. `suspend`라 끝날 때까지 기다리고, 블록 하나가 통째로 저장됨(트랜잭션) |
| 실패 | 조용히 실패하기도 함 | 읽기 실패는 Flow의 `IOException`으로 옴 → `catch`로 처리 |
| 키 | 문자열. Int 자리에 String을 넣어도 컴파일됨 | `intPreferencesKey("...")`처럼 **타입이 붙은 키**. 잘못 넣으면 컴파일 에러 |
| 변경 감지 | `OnSharedPreferenceChangeListener` 등록·해제 | 그냥 Flow 구독 |

### Preferences DataStore vs Typed(Proto) DataStore

| | Preferences | Typed (`DataStore<T>`) |
|---|---|---|
| 저장 모양 | 키-값 묶음 | 내가 만든 클래스 하나(`data class Settings(...)`) 통째로 |
| 직렬화 | 라이브러리가 함 | `Serializer<T>`를 직접 씀(kotlinx-serialization JSON, protobuf 등) |
| 좋은 점 | 준비할 게 없음. 키 몇 개면 충분 | 값 사이 규칙(둘 다 있어야 함 등)을 타입으로 표현. 기본값을 한 곳에 둠 |
| 달팸 | ✅ 값 2개라 이쪽 | 설정이 많아지고 서로 엮이면 고려 |

### 달팸에서 쓰는 법과 주의점

- **파일 하나에 DataStore 하나**: 같은 파일에 DataStore를 두 개 만들면 서로 덮어쓰지 않도록 라이브러리가 예외를 던집니다. 그래서 Koin에 `@Singleton`으로 하나만 등록합니다(`DataModule.preferencesDataStore`). 테스트에서 "앱을 껐다 켠" 상황을 흉내 낼 때도 앞의 것을 먼저 닫습니다(scope `cancel`).
- **파일 경로는 플랫폼마다**: Room DB 빌더와 같은 방식입니다. Android는 `context.filesDir`, iOS는 Application Support 폴더. 각 `DataPlatformModule`이 `PreferencesFile`을 만들고, 공통 코드가 `PreferenceDataStoreFactory.createWithPath`로 DataStore를 만듭니다. 경로는 `okio.Path`입니다(KMP용 파일 라이브러리).
- **스레드**: DataStore를 만들 때 넘기는 `CoroutineScope`(주입받은 IO Dispatcher)에서 파일을 읽고 씁니다. 그래서 Repository에서 `withContext`를 따로 쓰지 않습니다.
- **null(모름)은 키를 지워서 표현**: `prefs[key]`는 키가 없으면 null을 돌려줍니다. 0이나 -1 같은 "없음 표시 값"을 넣지 않습니다.
- **`catch`는 `IOException`만**: 파일을 못 읽으면 빈 설정으로 계속 가고, 다른 예외(코루틴 취소 포함)는 다시 던집니다(ADR 0007, `CancellationException`을 삼키지 않는다).
- **기록이 설정보다 우선**: `CalculateCycleStatsUseCase`가 `기록 평균 ?: 사용자 설정 ?: 기본값(28/5)` 순으로 고릅니다. 실제 기록이 기억보다 정확하기 때문입니다. 그래서 설정은 기록이 모자란 처음에만 영향을 줍니다.
