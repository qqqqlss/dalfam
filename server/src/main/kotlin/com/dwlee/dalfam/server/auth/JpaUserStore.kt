package com.dwlee.dalfam.server.auth

import jakarta.persistence.EntityManager
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.temporal.ChronoUnit
import java.util.UUID

/** PostgreSQL에 사용자를 저장한다(ADR 0020). */
@Component
class JpaUserStore(
    private val identities: UserIdentityRepository,
    private val entityManager: EntityManager,
    private val clock: Clock,
) : UserStore {

    /**
     * 처음 온 계정이 동시에 두 번 로그인하면 둘 다 "없음"을 보고 만들려 한다. 외부 계정을 먼저 넣은 쪽만 남기고, 진 쪽은
     * 방금 만든 사용자를 지운 뒤 이긴 쪽의 사용자를 돌려준다.
     *
     * 유니크 오류를 잡아 다시 찾는 방법은 쓰지 않는다. PostgreSQL의 오류 메시지에 계정 ID(sub)가 들어 있어 로그에 남는다.
     */
    @Transactional
    override fun findOrCreate(provider: IdentityProvider, subject: String): UserLookup {
        val id = UserIdentityId(provider, subject)
        identities.findUser(id)?.let { return UserLookup(it.toUser(), created = false) }

        // DB는 마이크로초까지만 저장한다. 처음 만들 때와 다시 읽을 때 값이 같도록 미리 자른다.
        val user = UserEntity(id = UUID.randomUUID(), createdAt = clock.instant().truncatedTo(ChronoUnit.MICROS))
        entityManager.persist(user)
        if (identities.insertIfAbsent(provider.name, subject, user.id) == 1) {
            return UserLookup(user.toUser(), created = true)
        }

        entityManager.remove(user)
        val winner = checkNotNull(identities.findUser(id)) { "먼저 만든 사용자를 찾지 못했다" }
        return UserLookup(winner.toUser(), created = false)
    }

    private fun UserEntity.toUser() = User(id = id, createdAt = createdAt)
}
