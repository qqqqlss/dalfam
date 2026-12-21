package com.dwlee.dalfam.server.auth

import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwsHeader
import org.springframework.security.oauth2.jwt.JwtClaimsSet
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtEncoderParameters
import org.springframework.stereotype.Component
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Clock
import java.time.Instant
import java.util.Base64
import java.util.UUID

/**
 * 발급한 토큰 한 쌍. 리프레시 토큰은 값 그대로 앱에 한 번만 건네고, 서버에는 해시만 남긴다.
 * 두 토큰의 만료는 같은 발급 시각([issuedAt])에서 잰다.
 */
data class TokenPair(
    val issuedAt: Instant,
    val accessToken: String,
    val accessTokenExpiresAt: Instant,
    val refreshToken: String,
    val refreshTokenExpiresAt: Instant,
)

/** 우리 서버의 토큰을 만든다(ADR 0018). 액세스 토큰은 JWT, 리프레시 토큰은 무작위 값이다. */
@Component
class TokenIssuer(
    private val encoder: JwtEncoder,
    private val clock: Clock,
    properties: AuthProperties,
) {
    private val jwt = properties.jwt
    private val random = SecureRandom()

    /** 같은 시각으로 액세스·리프레시 토큰을 함께 만든다. 저장할 리프레시 토큰(해시)은 [RefreshToken]으로 돌려준다. */
    fun issue(userId: UUID): Pair<TokenPair, RefreshToken> {
        val now = clock.instant()
        val (accessToken, accessExpiresAt) = accessToken(userId, now)
        val (refreshToken, stored) = refreshToken(userId, now)
        val pair = TokenPair(
            issuedAt = now,
            accessToken = accessToken,
            accessTokenExpiresAt = accessExpiresAt,
            refreshToken = refreshToken,
            refreshTokenExpiresAt = stored.expiresAt,
        )
        return pair to stored
    }

    /**
     * 액세스 토큰. 사용자 ID만 담는다(`sub`). 서버는 서명과 만료만 보고 받아 주므로 저장하지 않는다.
     * 그래서 끊을 수 없고, 대신 수명을 짧게 둔다.
     */
    private fun accessToken(userId: UUID, now: Instant): Pair<String, Instant> {
        val expiresAt = now.plus(jwt.accessTokenTtl)
        val claims = JwtClaimsSet.builder()
            .issuer(jwt.issuer)
            .subject(userId.toString())
            .issuedAt(now)
            .expiresAt(expiresAt)
            .build()
        val header = JwsHeader.with(MacAlgorithm.HS256).build()
        return encoder.encode(JwtEncoderParameters.from(header, claims)).tokenValue to expiresAt
    }

    /** 리프레시 토큰. 추측할 수 없게 32바이트 무작위 값을 쓴다. */
    private fun refreshToken(userId: UUID, now: Instant): Pair<String, RefreshToken> {
        val bytes = ByteArray(32).also(random::nextBytes)
        val value = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        val expiresAt = now.plus(jwt.refreshTokenTtl)
        return value to RefreshToken(hash = hashRefreshToken(value), userId = userId, expiresAt = expiresAt)
    }
}

/**
 * 리프레시 토큰을 저장할 때 쓰는 해시. 토큰이 이미 추측할 수 없는 무작위 값이라 비밀번호처럼 느린 해시는 필요 없다.
 */
fun hashRefreshToken(value: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
    return Base64.getUrlEncoder().withoutPadding().encodeToString(digest)
}
