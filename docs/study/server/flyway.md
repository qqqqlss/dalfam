# Flyway

[공부 노트 목차](../README.md)

## 확인 질문

- Flyway는 어떤 파일을 실행할지 어떻게 아나?
- 이미 실행된 파일을 고치면 안 되는 이유는?
- 운영 DB에 `ddl-auto: update`를 쓰지 않는 이유는?
- 테이블을 만드는 일과 엔티티를 검사하는 일은 각각 누가 하나?

## 한눈에

- DB 구조를 바꾸는 SQL을 **번호 붙인 파일**로 모아 두고, 아직 실행하지 않은 것만 순서대로 실행해 주는 도구입니다.
- 코드의 변경 이력을 Git이 관리하듯, **테이블의 변경 이력**을 관리합니다. 이런 일을 DB 마이그레이션이라고 합니다.
- 이미 실행된 파일은 고치지 않고, 다음 번호 파일로 바로잡습니다.

> 달팸 서버에는 `V1__create_users.sql`이 있습니다(ADR 0020의 1번). 아래 V2, V3은 예시입니다.

## 본문

### 1. 어떻게 동작하나

```
server/src/main/resources/db/migration/
  V1__create_users.sql           -- 사용자 테이블 만들기
  V2__create_refresh_tokens.sql  -- 토큰 테이블 만들기
  V3__add_deleted_at.sql         -- 사용자 테이블에 칸 추가
```

1. 서버가 켜질 때 DB의 `flyway_schema_history` 테이블을 봅니다. 몇 번까지 실행했는지가 적혀 있습니다.
2. V2까지 실행된 DB라면 V3만 실행하고 기록합니다. 빈 DB라면 V1부터 모두 실행합니다.
3. 그래서 내 PC, EC2, RDS의 테이블 구조가 같아집니다.

### 2. 없으면 생기는 일

DB마다 손으로 `ALTER TABLE`을 실행해야 합니다. 한 곳을 빠뜨리면 "내 PC에서는 되는데 서버에서는 칸이 없다"는 오류가 납니다.

### 3. 꼭 지킬 규칙

**이미 실행된 파일은 고치지 않습니다.** Flyway가 파일 내용의 체크섬을 기억해, 바뀌면 오류를 내고 서버가 켜지지 않습니다.

잘못 만들었으면 다음 번호 파일로 바로잡습니다.

### 4. 비슷한 것과 비교

| 비슷한 것 | 같은 점 | 다른 점 |
|---|---|---|
| Room의 `Migration` | 같은 개념의 앱 버전 | 앱은 `version` 숫자와 마이그레이션 코드, 서버는 번호 붙은 SQL 파일 ([Room 3](../mobile/room.md#3-스키마를-바꿀-때)) |
| JPA(Hibernate)의 `ddl-auto: update` | 테이블을 맞춰 줌 | 클래스를 보고 자동으로 고침. 무엇이 바뀌었는지 남지 않음 |
| Liquibase | 같은 일을 하는 도구 | XML·YAML로도 씀. 기능이 많은 대신 더 복잡함 |

`ddl-auto: update`는 칸 이름 바꾸기와 삭제를 제대로 못 해서 운영 DB에는 쓰지 않는 것이 보통입니다. Flyway를 쓰면 `validate`로 두어 클래스와 테이블이 맞는지만 검사합니다.

달팸 서버를 켤 때의 순서는 이렇습니다.

1. Flyway가 아직 실행하지 않은 SQL 파일을 실행합니다.
2. Hibernate가 `UserEntity` 같은 엔티티와 테이블을 비교합니다. 칸이 없거나 타입이 다르면 서버가 켜지지 않습니다.
3. 두 번째로 켜면 Flyway가 `Schema "public" is up to date`를 남기고 넘어갑니다.

### 5. Git처럼 독보적인가

아닙니다. 표준이 된 것은 "번호 붙은 변경 파일을 순서대로 실행한다"는 **방식**이고, 도구는 언어마다 다릅니다.

| 언어·프레임워크 | 흔한 도구 |
|---|---|
| Java·Kotlin (Spring) | **Flyway**, Liquibase. Spring Boot가 둘 다 공식 지원 |
| Python | Django 내장 마이그레이션, Alembic(SQLAlchemy) |
| Ruby on Rails | Active Record 마이그레이션(내장) |
| Node.js·TypeScript | Prisma Migrate, TypeORM, Knex |
| C# (.NET) | EF Core 마이그레이션 |
| Go | golang-migrate, goose |

마이그레이션 도구는 프레임워크에 딸려 오는 경우가 많아 갈립니다. 하나를 익히면 나머지는 문법만 다릅니다.
