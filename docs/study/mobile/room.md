# Room 3

[공부 노트 목차](../README.md)

## 세 줄 요약 (직접 쓰기)

1. (아직 안 씀)
2. (아직 안 씀)
3. (아직 안 씀)

## 확인 질문

- DAO에서 `Flow`와 `suspend`를 어떻게 나눠 쓰나?
- 스키마를 바꾸면 무엇을 함께 해야 하나?

## 본문

- **DAO**: 계속 지켜볼 것은 `Flow`(`observeAll`), 한 번 하는 것은 `suspend`(`insert`, `getAll`).
- **`BundledSQLiteDriver`**: SQLite를 앱에 같이 묶어 Android·iOS가 같은 SQLite를 씁니다.
- **`setQueryCoroutineContext`**: 쿼리를 어느 Dispatcher에서 돌릴지 정합니다. 주입받은 IO Dispatcher를 넘깁니다.
- **`exportSchema = true`**: 스키마를 `data/schemas/`에 JSON으로 내보내 커밋합니다. 스키마를 바꾸면 `version`을 올리고 마이그레이션을 추가합니다.
- **`@ColumnTypeConverters`**: `LocalDate`처럼 DB가 모르는 타입을 저장할 수 있는 타입으로 바꿉니다.
