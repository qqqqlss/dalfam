package com.dwlee.dalfam.server.auth

import com.nimbusds.jose.JWSAlgorithm
import com.nimbusds.jose.JWSHeader
import com.nimbusds.jose.crypto.RSASSASigner
import com.nimbusds.jose.jwk.RSAKey
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator
import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.SignedJWT
import org.springframework.security.oauth2.jwt.JwtException
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import java.time.Instant
import java.util.Date
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * 구글 대신 테스트가 만든 RSA 키로 서명한 토큰으로, 검사 규칙(서명·발급자·대상·만료)을 확인한다.
 * 실제 구글 공개키를 받아 오는 부분은 Spring Security의 몫이라 여기서 보지 않는다.
 */
class GoogleIdTokenVerifierTest {
    private val googleKey: RSAKey = RSAKeyGenerator(2048).keyID("google-key").generate()
    private val verifier = NimbusGoogleIdTokenVerifier(
        NimbusJwtDecoder.withPublicKey(googleKey.toRSAPublicKey()).build().apply {
            setJwtValidator(googleIdTokenValidator(listOf(CLIENT_ID)))
        },
    )

    @Test
    fun `맞는 토큰이면 구글 계정의 sub를 돌려준다`() {
        assertEquals(GoogleIdentity("google-user-1"), verifier.verify(token()))
    }

    @Test
    fun `발급자는 https가 붙지 않은 모양도 받는다`() {
        assertEquals(GoogleIdentity("google-user-1"), verifier.verify(token(issuer = "accounts.google.com")))
    }

    @Test
    fun `다른 앱용으로 발급된 토큰은 거절한다`() {
        assertFailsWith<InvalidIdTokenException> { verifier.verify(token(audience = "someone-elses-app")) }
    }

    @Test
    fun `구글이 아닌 곳에서 발급한 토큰은 거절한다`() {
        assertFailsWith<InvalidIdTokenException> { verifier.verify(token(issuer = "https://evil.example.com")) }
    }

    @Test
    fun `만료된 토큰은 거절한다`() {
        assertFailsWith<InvalidIdTokenException> {
            verifier.verify(token(expiresAt = Instant.now().minusSeconds(3600)))
        }
    }

    @Test
    fun `다른 키로 서명한 토큰은 거절한다`() {
        val otherKey = RSAKeyGenerator(2048).keyID("google-key").generate()
        assertFailsWith<InvalidIdTokenException> { verifier.verify(token(signingKey = otherKey)) }
    }

    @Test
    fun `sub가 없는 토큰은 거절한다`() {
        assertFailsWith<InvalidIdTokenException> { verifier.verify(token(subject = null)) }
    }

    @Test
    fun `JWT가 아닌 값은 거절한다`() {
        assertFailsWith<InvalidIdTokenException> { verifier.verify("not-a-jwt") }
    }

    @Test
    fun `클라이언트 ID를 설정하지 않았으면 모두 거절한다`() {
        val unconfigured = NimbusGoogleIdTokenVerifier(
            NimbusJwtDecoder.withPublicKey(googleKey.toRSAPublicKey()).build().apply {
                setJwtValidator(googleIdTokenValidator(emptyList()))
            },
        )
        assertFailsWith<InvalidIdTokenException> { unconfigured.verify(token()) }
    }

    @Test
    fun `공개키를 받아 오지 못하면 잠시 쓸 수 없다고 알린다`() {
        val offline = NimbusGoogleIdTokenVerifier { throw JwtException("JWK set을 받아 오지 못했다") }
        assertFailsWith<AuthUnavailableException> { offline.verify(token()) }
    }

    private fun token(
        subject: String? = "google-user-1",
        issuer: String = "https://accounts.google.com",
        audience: String = CLIENT_ID,
        expiresAt: Instant = Instant.now().plusSeconds(3600),
        signingKey: RSAKey = googleKey,
    ): String {
        val claims = JWTClaimsSet.Builder()
            .subject(subject)
            .issuer(issuer)
            .audience(audience)
            .issueTime(Date.from(expiresAt.minusSeconds(3600)))
            .expirationTime(Date.from(expiresAt))
            .build()
        val header = JWSHeader.Builder(JWSAlgorithm.RS256).keyID(signingKey.keyID).build()
        return SignedJWT(header, claims).apply { sign(RSASSASigner(signingKey)) }.serialize()
    }

    private companion object {
        const val CLIENT_ID = "dalfam-web.apps.googleusercontent.com"
    }
}
