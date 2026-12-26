# Room 3

[공부 노트 목차](../README.md)

## 확인 질문

- DAO에서 `Flow`와 `suspend`를 어떻게 나눠 쓰나?
- 스키마를 바꾸면 무엇을 함께 해야 하나?

## 한눈에

- 계속 지켜볼 것은 `Flow`, 한 번 하는 것은 `suspend`로 씁니다.
- SQLite를 앱에 함께 묶어 Android와 iOS가 같은 것을 씁니다.
- 스키마를 바꾸면 `version`을 올리고 마이그레이션을 추가합니다.

## 본문

### 1. DAO는 두 가지로 나눠 쓴다

```kotlin
@Dao
internal interface PeriodDao {
    @Query("SELECT * FROM period ORDER BY start_date ASC")
    fun observeAll(): Flow<List<PeriodEntity>>      // 계속 지켜보기

    @Insert
    suspend fun insert(entity: PeriodEntity): Long  // 한 번 하기
}
```

`observeAll()`은 DB가 바뀔 때마다 새 목록을 흘려줍니다.

### 2. DB를 만들 때 정하는 것

| 설정 | 하는 일 |
|---|---|
| `BundledSQLiteDriver` | SQLite를 앱에 묶어 두 플랫폼이 같은 버전을 씀 |
| `setQueryCoroutineContext` | 쿼리를 돌릴 Dispatcher를 정함. 주입받은 IO Dispatcher를 넘김 |
| `@ColumnTypeConverters` | `LocalDate`처럼 DB가 모르는 타입을 저장할 수 있는 타입으로 바꿈 |
| `exportSchema = true` | 스키마를 `data/schemas/`에 JSON으로 내보냄 |

### 3. 스키마를 바꿀 때

1. `version`을 올립니다.
2. 마이그레이션을 추가합니다.
3. 새로 나온 스키마 JSON을 함께 커밋합니다.

서버에서 같은 일을 하는 도구가 [Flyway](../server/flyway.md)입니다.
