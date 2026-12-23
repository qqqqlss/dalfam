# DataStore

[공부 노트 목차](../README.md)

## 확인 질문

- Room과 DataStore는 각각 어떤 데이터에 맞나?
- `SharedPreferences`의 어떤 문제를 DataStore가 풀어 주나?
- 같은 파일에 DataStore를 두 개 만들면 어떻게 되나?

## 한눈에

- 목록·검색이 필요한 데이터는 **Room**, 키 몇 개짜리 설정은 **DataStore**입니다.
- 읽기는 `Flow`, 쓰기는 `edit { }` 하나입니다.
- 파일 하나에 DataStore는 반드시 하나만 만듭니다.
- 값이 없음(모름)은 키를 지워서 표현합니다.

> 2026-12-13, `datastore-preferences-core` 1.3.0

## 본문

### 1. SharedPreferences와 비교

| | SharedPreferences (올드) | Preferences DataStore (지금) |
|---|---|---|
| 플랫폼 | Android 전용 | KMP. iOS도 같은 코드 |
| 읽기 | `getInt("key", 28)` 동기 호출 | `data: Flow<Preferences>` |
| 쓰기 | `apply()`와 `commit()` 중 고르기 | `edit { }` 하나 (`suspend`) |
| 실패 | 조용히 실패하기도 함 | `IOException`으로 옴 → `catch`로 처리 |
| 키 | 문자열. 타입이 틀려도 컴파일됨 | `intPreferencesKey("...")`. 틀리면 컴파일 에러 |
| 변경 감지 | 리스너 등록·해제 | Flow 구독 |

- **읽기**: SharedPreferences는 첫 호출이 메인 스레드에서 파일을 읽어 버벅일 수 있습니다. DataStore는 값이 바뀌면 새 값이 저절로 옵니다.
- **쓰기**: `apply()`는 언제 끝나는지 모르고, `commit()`은 메인 스레드를 막습니다. `edit { }`는 끝날 때까지 기다리고, 블록 하나가 통째로 저장됩니다(트랜잭션).

### 2. 두 종류의 DataStore

| | Preferences (달팸) | Typed (`DataStore<T>`) |
|---|---|---|
| 저장 모양 | 키-값 묶음 | 내가 만든 클래스 하나를 통째로 |
| 직렬화 | 라이브러리가 함 | `Serializer<T>`를 직접 씀 (JSON, protobuf 등) |
| 좋은 점 | 준비할 게 없음 | 값 사이의 규칙을 타입으로 표현. 기본값을 한 곳에 둠 |
| 맞는 때 | 키 몇 개 | 설정이 많고 서로 엮일 때 |

### 3. 달팸에서 쓰는 법

```kotlin
dataStore.data
    .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
    .map { prefs -> CyclePreferences(typicalCycleLength = prefs[TYPICAL_CYCLE_LENGTH], ...) }
```

- **`catch`는 `IOException`만** 잡습니다. 파일을 못 읽으면 빈 설정으로 계속 가고, 코루틴 취소를 포함한 다른 예외는 다시 던집니다(ADR 0007).
- **모름은 키를 지워서** 표현합니다. 키가 없으면 `prefs[key]`가 null을 돌려줍니다. 0이나 -1 같은 표시 값을 넣지 않습니다.
- **`withContext`가 필요 없습니다.** DataStore를 만들 때 넘긴 `CoroutineScope`(IO Dispatcher)에서 파일을 읽고 씁니다.

### 4. 파일 하나에 DataStore 하나

같은 파일에 두 개를 만들면 서로 덮어쓰지 않도록 라이브러리가 예외를 던집니다. 그래서 Koin에 `@Singleton`으로 하나만 등록합니다(`DataModule.preferencesDataStore`).

테스트에서 "앱을 껐다 켠" 상황을 흉내 낼 때도 앞의 것을 먼저 닫습니다(scope `cancel`).

### 5. 파일 경로는 플랫폼마다 다르다

| 플랫폼 | 경로 |
|---|---|
| Android | `context.filesDir` |
| iOS | Application Support 폴더 |

각 `DataPlatformModule`이 `PreferencesFile`을 만들고, 공통 코드가 `PreferenceDataStoreFactory.createWithPath`로 DataStore를 만듭니다. Room DB 빌더와 같은 방식입니다. 경로 타입은 KMP용 파일 라이브러리의 `okio.Path`입니다.

### 6. 기록이 설정보다 우선한다

`CalculateCycleStatsUseCase`는 이 순서로 값을 고릅니다.

```kotlin
averageCycleLength = cycleLengths.averageOrNull()   // 1. 실제 기록 평균
    ?: preferences.typicalCycleLength               // 2. 사용자 설정
    ?: CycleStats.DEFAULT_CYCLE_LENGTH              // 3. 기본값 (28일)
```

실제 기록이 기억보다 정확하기 때문입니다. 그래서 설정은 기록이 모자란 처음에만 영향을 줍니다. 생리 기간도 같은 순서이고 기본값은 5일입니다.
