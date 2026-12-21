package com.dwlee.dalfam.server.auth

import org.springframework.stereotype.Component
import java.time.Clock
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** 로그인에 쓴 외부 계정의 제공사. iOS 출시 전에 APPLE을 더한다(ADR 0018). */
enum class IdentityProvider { GOOGLE }

/** 달팸 사용자. 이름·이메일은 두지 않는다. 한도와 기록은 [id]로 묶는다. */
data class User(val id: UUID, val createdAt: Instant)

/** @property created 이번에 새로 만든 사용자인지 */
data class UserLookup(val user: User, val created: Boolean)

/** 사용자 저장소. 데이터베이스 구현은 동기화 단계(ADR 0018의 4번)에서 만든다. */
interface UserStore {

    /** 외부 계정([provider], [subject])에 이어진 사용자를 찾고, 없으면 만든다. 동시에 와도 한 명만 만든다. */
    fun findOrCreate(provider: IdentityProvider, subject: String): UserLookup
}

/**
 * 로컬용 메모리 구현. 서버를 다시 켜면 사용자가 사라지고, 같은 구글 계정이 새 사용자로 다시 만들어진다.
 * 배포에는 쓰지 않는다.
 */
@Component
class InMemoryUserStore(private val clock: Clock) : UserStore {

    private val users = ConcurrentHashMap<Pair<IdentityProvider, String>, User>()

    override fun findOrCreate(provider: IdentityProvider, subject: String): UserLookup {
        var created = false
        // computeIfAbsent는 같은 키에 대해 한 번만 만든다.
        val user = users.computeIfAbsent(provider to subject) {
            created = true
            User(id = UUID.randomUUID(), createdAt = clock.instant())
        }
        return UserLookup(user, created)
    }
}
