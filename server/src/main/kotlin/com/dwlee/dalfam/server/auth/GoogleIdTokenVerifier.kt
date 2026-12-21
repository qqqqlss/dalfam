package com.dwlee.dalfam.server.auth

import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator
import org.springframework.security.oauth2.core.OAuth2TokenValidator
import org.springframework.security.oauth2.jwt.BadJwtException
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.security.oauth2.jwt.JwtClaimNames
import org.springframework.security.oauth2.jwt.JwtClaimValidator
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtException
import org.springframework.security.oauth2.jwt.JwtTimestampValidator

/** 구글 계정에서 우리가 쓰는 것. 이메일은 바뀔 수 있어 받지 않고, 바뀌지 않는 [subject]만 쓴다(ADR 0018). */
data class GoogleIdentity(val subject: String)

/** 앱이 구글 로그인으로 받은 ID 토큰을 확인한다. 테스트에서 실제 구글을 부르지 않게 인터페이스로 둔다. */
fun interface GoogleIdTokenVerifier {

    /**
     * @throws InvalidIdTokenException 서명·발급자·대상(`aud`)·만료 중 하나라도 맞지 않을 때
     * @throws AuthUnavailableException 구글의 공개키를 받아 오지 못했을 때
     */
    fun verify(idToken: String): GoogleIdentity
}

/**
 * 구글 공개키(JWK)로 서명을 확인하는 구현. [decoder]에는 [googleIdTokenValidator]를 붙여 둔다.
 * 공개키는 처음 확인할 때 받아 와 캐시하므로 서버를 켤 때는 구글에 연결하지 않는다.
 */
class NimbusGoogleIdTokenVerifier(private val decoder: JwtDecoder) : GoogleIdTokenVerifier {

    override fun verify(idToken: String): GoogleIdentity {
        val jwt = try {
            decoder.decode(idToken)
        } catch (e: BadJwtException) {
            // 예외 메시지에 토큰 내용이 들어 있을 수 있어 이어 붙이지 않는다.
            throw InvalidIdTokenException()
        } catch (e: JwtException) {
            throw AuthUnavailableException()
        }
        val subject = jwt.subject?.takeIf { it.isNotBlank() } ?: throw InvalidIdTokenException()
        return GoogleIdentity(subject)
    }

    companion object {
        const val JWK_SET_URI = "https://www.googleapis.com/oauth2/v3/certs"

        /** 구글은 두 가지 모양의 발급자를 쓴다. */
        val ISSUERS = setOf("https://accounts.google.com", "accounts.google.com")
    }
}

/** 만료, 발급자, 대상(우리 클라이언트 ID)을 확인한다. 다른 앱용으로 발급된 구글 토큰은 `aud`가 달라 걸러진다. */
fun googleIdTokenValidator(clientIds: Collection<String>): OAuth2TokenValidator<Jwt> =
    DelegatingOAuth2TokenValidator(
        JwtTimestampValidator(),
        JwtClaimValidator<Any>(JwtClaimNames.ISS) { it?.toString() in NimbusGoogleIdTokenVerifier.ISSUERS },
        JwtClaimValidator<Collection<String>>(JwtClaimNames.AUD) { audience ->
            audience != null && audience.any { it in clientIds }
        },
    )
