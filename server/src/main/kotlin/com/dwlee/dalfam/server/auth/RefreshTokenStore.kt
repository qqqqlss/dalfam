package com.dwlee.dalfam.server.auth

import org.springframework.stereotype.Component
import java.time.Instant
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * 저장해 둔 리프레시 토큰. 토큰 값은 두지 않고 해시([hash])만 둔다. 저장소가 새어도 토큰으로 쓸 수 없다.
 */
data class RefreshToken(val hash: String, val userId: UUID, val expiresAt: Instant)

/** 리프레시 토큰을 쓰려 한 결과. */
sealed interface RefreshTokenUse {
    /** 처음 쓰는 토큰이다. 이제 쓴 것으로 표시됐다. */
    data class Fresh(val token: RefreshToken) : RefreshTokenUse

    /** 이미 쓴 토큰이 다시 왔다. 토큰이 새어 다른 사람이 쓰고 있을 수 있다. */
    data class Reused(val token: RefreshToken) : RefreshTokenUse

    /** 모르는 토큰(발급한 적 없거나 끊긴 토큰). */
    data object Unknown : RefreshTokenUse
}

/** 리프레시 토큰 저장소. 데이터베이스 구현은 동기화 단계(ADR 0018의 4번)에서 만든다. */
interface RefreshTokenStore {

    fun save(token: RefreshToken)

    /**
     * 토큰을 쓴 것으로 표시한다. 확인과 표시를 한 번에 해야 한다. 나누면 같은 토큰으로 동시에 온 두 요청이 모두
     * [RefreshTokenUse.Fresh]를 받는다. 쓴 토큰도 만료될 때까지 남겨 두어 다시 오면 알아챈다.
     */
    fun use(hash: String): RefreshTokenUse

    /** 토큰 하나를 끊는다(로그아웃). */
    fun revoke(hash: String)

    /** 사용자의 토큰을 모두 끊는다. 쓴 토큰이 다시 오거나 계정을 지울 때. */
    fun revokeAll(userId: UUID)
}

/**
 * 로컬용 메모리 구현. 서버를 다시 켜면 모든 사용자가 다시 로그인해야 한다. 만료된 토큰도 지우지 않으므로
 * 배포에는 쓰지 않는다.
 */
@Component
class InMemoryRefreshTokenStore : RefreshTokenStore {

    private class Entry(val token: RefreshToken, val used: Boolean)

    private val entries = ConcurrentHashMap<String, Entry>()

    override fun save(token: RefreshToken) {
        entries[token.hash] = Entry(token, used = false)
    }

    override fun use(hash: String): RefreshTokenUse {
        var result: RefreshTokenUse = RefreshTokenUse.Unknown
        // compute는 같은 키에 대해 한 번에 한 스레드만 실행한다.
        entries.computeIfPresent(hash) { _, entry ->
            result = if (entry.used) RefreshTokenUse.Reused(entry.token) else RefreshTokenUse.Fresh(entry.token)
            Entry(entry.token, used = true)
        }
        return result
    }

    override fun revoke(hash: String) {
        entries.remove(hash)
    }

    override fun revokeAll(userId: UUID) {
        entries.values.removeIf { it.token.userId == userId }
    }
}
