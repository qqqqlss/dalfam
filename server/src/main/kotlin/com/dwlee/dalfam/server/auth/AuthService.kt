package com.dwlee.dalfam.server.auth

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Clock
import java.util.UUID

/**
 * 로그인과 토큰 갱신(ADR 0018). 로그에는 사용자 ID까지만 남기고, 토큰 값은 남기지 않는다.
 */
@Service
class AuthService(
    private val googleVerifier: GoogleIdTokenVerifier,
    private val users: UserStore,
    private val refreshTokens: RefreshTokenStore,
    private val tokenIssuer: TokenIssuer,
    private val clock: Clock,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    /** 구글 ID 토큰을 확인하고, 처음 온 계정이면 사용자를 만든 뒤 토큰을 발급한다. */
    fun loginWithGoogle(idToken: String): TokenPair {
        val identity = googleVerifier.verify(idToken)
        val lookup = users.findOrCreate(IdentityProvider.GOOGLE, identity.subject)
        log.info("구글 로그인 userId={} newUser={}", lookup.user.id, lookup.created)
        return issue(lookup.user.id)
    }

    /**
     * 리프레시 토큰을 새 토큰 한 쌍으로 바꾼다. 받은 토큰은 다시 쓸 수 없다(회전).
     *
     * 이미 쓴 토큰이 다시 오면, 토큰이 새어 앱과 다른 누군가가 함께 쓰고 있다고 보고 그 사용자의 토큰을 모두 끊는다.
     * 진짜 앱도 다시 로그인해야 하지만, 훔친 쪽이 계속 쓰는 것을 막는다.
     */
    fun refresh(refreshToken: String): TokenPair {
        when (val use = refreshTokens.use(hashRefreshToken(refreshToken))) {
            RefreshTokenUse.Unknown -> throw InvalidRefreshTokenException()
            is RefreshTokenUse.Reused -> {
                refreshTokens.revokeAll(use.token.userId)
                log.warn("이미 쓴 리프레시 토큰이 다시 왔다. 토큰을 모두 끊는다 userId={}", use.token.userId)
                throw InvalidRefreshTokenException()
            }
            is RefreshTokenUse.Fresh -> {
                if (!clock.instant().isBefore(use.token.expiresAt)) throw InvalidRefreshTokenException()
                return issue(use.token.userId)
            }
        }
    }

    /** 이 기기의 리프레시 토큰을 끊는다. 모르는 토큰이어도 조용히 끝낸다(이미 로그아웃한 것과 같다). */
    fun logout(refreshToken: String) {
        refreshTokens.revoke(hashRefreshToken(refreshToken))
    }

    private fun issue(userId: UUID): TokenPair {
        val (pair, stored) = tokenIssuer.issue(userId)
        refreshTokens.save(stored)
        return pair
    }
}
