package com.dwlee.dalfam.server.auth

import java.time.Clock
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** DB 없이 [AuthService]만 시험할 때 쓰는 가짜 저장소. */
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
