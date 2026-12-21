package com.dwlee.dalfam.server.auth

import com.dwlee.dalfam.server.common.TimeConfig
import com.nimbusds.jose.jwk.source.ImmutableSecret
import com.nimbusds.jose.proc.SecurityContext
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals

class AuthServiceTest {
    private val clock = MutableClock(Instant.parse("2026-12-21T03:00:00Z"), TimeConfig().clock().zone)
    private val properties = AuthProperties(
        google = AuthProperties.Google(clientIds = listOf("client")),
        jwt = AuthProperties.Jwt(
            issuer = "dalfam",
            secret = TEST_JWT_SECRET,
            accessTokenTtl = Duration.ofMinutes(15),
            refreshTokenTtl = Duration.ofDays(30),
        ),
    )
    private val refreshTokens = InMemoryRefreshTokenStore()
    private val service = AuthService(
        // 테스트에서는 ID 토큰 문자열을 그대로 구글 계정의 sub로 본다.
        googleVerifier = { idToken -> GoogleIdentity(idToken) },
        users = InMemoryUserStore(clock),
        refreshTokens = refreshTokens,
        tokenIssuer = TokenIssuer(
            encoder = NimbusJwtEncoder(ImmutableSecret<SecurityContext>(jwtSecretKey(TEST_JWT_SECRET))),
            clock = clock,
            properties = properties,
        ),
        clock = clock,
    )

    @Test
    fun `토큰의 만료는 설정한 수명을 따른다`() {
        val tokens = service.loginWithGoogle("google-user-1")

        assertEquals(clock.now.plus(Duration.ofMinutes(15)), tokens.accessTokenExpiresAt)
        assertEquals(clock.now.plus(Duration.ofDays(30)), tokens.refreshTokenExpiresAt)
    }

    @Test
    fun `갱신하면 새 리프레시 토큰을 주고, 받은 토큰은 다시 쓸 수 없다`() {
        val first = service.loginWithGoogle("google-user-1")

        val second = service.refresh(first.refreshToken)

        assertNotEquals(first.refreshToken, second.refreshToken)
        assertFailsWith<InvalidRefreshTokenException> { service.refresh(first.refreshToken) }
    }

    @Test
    fun `이미 쓴 토큰이 다시 오면 그 사용자의 토큰을 모두 끊는다`() {
        val stolen = service.loginWithGoogle("google-user-1").refreshToken
        val appToken = service.refresh(stolen).refreshToken

        assertFailsWith<InvalidRefreshTokenException> { service.refresh(stolen) }

        // 진짜 앱이 가진 최신 토큰도 끊겨 다시 로그인해야 한다.
        assertFailsWith<InvalidRefreshTokenException> { service.refresh(appToken) }
    }

    @Test
    fun `토큰을 끊어도 다른 사용자의 토큰은 그대로다`() {
        val stolen = service.loginWithGoogle("google-user-1").refreshToken
        service.refresh(stolen)
        val otherUser = service.loginWithGoogle("google-user-2").refreshToken

        assertFailsWith<InvalidRefreshTokenException> { service.refresh(stolen) }

        service.refresh(otherUser)
    }

    @Test
    fun `만료된 리프레시 토큰은 받지 않는다`() {
        val tokens = service.loginWithGoogle("google-user-1")

        clock.now = tokens.refreshTokenExpiresAt

        assertFailsWith<InvalidRefreshTokenException> { service.refresh(tokens.refreshToken) }
    }

    @Test
    fun `만료 직전의 리프레시 토큰은 받는다`() {
        val tokens = service.loginWithGoogle("google-user-1")

        clock.now = tokens.refreshTokenExpiresAt.minusSeconds(1)

        service.refresh(tokens.refreshToken)
    }

    @Test
    fun `로그아웃한 리프레시 토큰은 받지 않는다`() {
        val tokens = service.loginWithGoogle("google-user-1")

        service.logout(tokens.refreshToken)

        assertFailsWith<InvalidRefreshTokenException> { service.refresh(tokens.refreshToken) }
    }

    @Test
    fun `모르는 토큰으로 로그아웃해도 실패하지 않는다`() {
        service.logout("unknown-token")
    }

    @Test
    fun `리프레시 토큰은 값이 아니라 해시로 저장한다`() {
        val tokens = service.loginWithGoogle("google-user-1")

        assertEquals(RefreshTokenUse.Unknown, refreshTokens.use(tokens.refreshToken))
    }

    private class MutableClock(var now: Instant, private val zone: ZoneId) : Clock() {
        override fun instant() = now
        override fun getZone() = zone
        override fun withZone(zone: ZoneId) = MutableClock(now, zone)
    }
}

/** 테스트에서만 쓰는 서명 비밀값. "dalfam-test-secret-key-32-bytes!"(32바이트)를 Base64로 적었다. */
const val TEST_JWT_SECRET = "ZGFsZmFtLXRlc3Qtc2VjcmV0LWtleS0zMi1ieXRlcyE="
