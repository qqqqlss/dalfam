-- 달팸 사용자와 로그인에 쓴 외부 계정(ADR 0020).
-- 이미 실행된 파일은 고치지 않는다. 바꿀 것이 있으면 다음 번호 파일을 만든다.

create table users (
    id           uuid        primary key,
    created_at   timestamptz not null,
    -- 기록을 바꿀 때마다 하나씩 올린다. 동기화 API(ADR 0020의 6번)에서 쓴다.
    sync_version bigint      not null default 0
);

-- 한 사용자에 구글과 Apple을 함께 연결할 수 있게 users와 나눈다.
create table user_identities (
    provider text not null,
    -- 제공사가 준 계정 ID(sub).
    subject  text not null,
    user_id  uuid not null references users (id) on delete cascade,
    -- 같은 외부 계정으로 사용자가 두 명 생기는 것을 DB가 막는다.
    primary key (provider, subject)
);

-- PostgreSQL은 외래 키에 인덱스를 자동으로 만들지 않는다. 없으면 사용자를 지울 때마다 이 테이블을 모두 읽는다.
create index user_identities_user_id_idx on user_identities (user_id);
