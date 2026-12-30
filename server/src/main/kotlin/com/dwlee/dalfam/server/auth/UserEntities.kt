package com.dwlee.dalfam.server.auth

import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import java.time.Instant
import java.util.UUID

/** `users` 테이블의 한 줄. 저장소 밖으로는 [User]로 바꿔 내보낸다. */
@Entity
@Table(name = "users")
class UserEntity(
    @Id
    val id: UUID,

    @Column(name = "created_at", nullable = false)
    val createdAt: Instant,
)

/** 외부 계정의 기본 키. JPA가 키를 비교하므로 equals·hashCode가 있어야 한다. */
@Embeddable
data class UserIdentityId(
    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false)
    val provider: IdentityProvider,

    @Column(name = "subject", nullable = false)
    val subject: String,
)

/** `user_identities` 테이블의 한 줄. 외부 계정 하나가 어느 사용자의 것인지 잇는다. */
@Entity
@Table(name = "user_identities")
class UserIdentityEntity(
    @EmbeddedId
    val id: UserIdentityId,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    val user: UserEntity,
)

interface UserIdentityRepository : JpaRepository<UserIdentityEntity, UserIdentityId> {

    @Query("select i.user from UserIdentityEntity i where i.id = :id")
    fun findUser(id: UserIdentityId): UserEntity?

    /**
     * 외부 계정을 사용자에 잇는다. 이미 이어져 있으면 아무것도 하지 않고 0을 돌려준다.
     *
     * 같은 계정을 다른 요청이 넣는 중이면 그 트랜잭션이 끝날 때까지 기다린다. 앞서 저장한 사용자가 DB에 먼저 있어야
     * 외래 키가 맞으므로, 실행하기 전에 flush한다.
     */
    @Modifying(flushAutomatically = true)
    @Query(
        "insert into user_identities (provider, subject, user_id) values (:provider, :subject, :userId) on conflict do nothing",
        nativeQuery = true,
    )
    fun insertIfAbsent(provider: String, subject: String, userId: UUID): Int
}
