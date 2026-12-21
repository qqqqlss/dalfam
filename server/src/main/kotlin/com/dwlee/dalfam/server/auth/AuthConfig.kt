package com.dwlee.dalfam.server.auth

import com.nimbusds.jose.jwk.source.ImmutableSecret
import com.nimbusds.jose.proc.SecurityContext
import org.slf4j.LoggerFactory
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.oauth2.jose.jws.MacAlgorithm
import org.springframework.security.oauth2.jwt.JwtDecoder
import org.springframework.security.oauth2.jwt.JwtEncoder
import org.springframework.security.oauth2.jwt.JwtValidators
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

/** 토큰을 만들고 확인하는 도구들(ADR 0018). */
@Configuration
class AuthConfig {

    private val log = LoggerFactory.getLogger(javaClass)

    @Bean
    fun jwtSecretKey(properties: AuthProperties): SecretKey = jwtSecretKey(properties.jwt.secret)

    @Bean
    fun jwtEncoder(key: SecretKey): JwtEncoder = NimbusJwtEncoder(ImmutableSecret<SecurityContext>(key))

    /** 우리가 발급한 액세스 토큰을 확인한다. 서명(HS256), 만료, 발급자를 본다. */
    @Bean
    fun jwtDecoder(key: SecretKey, properties: AuthProperties): JwtDecoder =
        NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build().apply {
            setJwtValidator(JwtValidators.createDefaultWithIssuer(properties.jwt.issuer))
        }

    /**
     * 구글 ID 토큰 확인. 구글용 디코더는 빈으로 내놓지 않는다. 내놓으면 우리 토큰을 확인할 디코더와 섞인다.
     */
    @Bean
    fun googleIdTokenVerifier(properties: AuthProperties): GoogleIdTokenVerifier {
        val clientIds = properties.google.clientIds
        if (clientIds.isEmpty()) {
            log.warn("dalfam.auth.google.client-ids가 비어 있어 모든 구글 로그인을 거절한다")
        }
        val decoder = NimbusJwtDecoder.withJwkSetUri(NimbusGoogleIdTokenVerifier.JWK_SET_URI).build().apply {
            setJwtValidator(googleIdTokenValidator(clientIds))
        }
        return NimbusGoogleIdTokenVerifier(decoder)
    }
}

/** HS256은 키가 256비트(32바이트) 이상이어야 안전하다. 짧거나 없으면 서버를 켜지 않는다. */
fun jwtSecretKey(base64Secret: String): SecretKey {
    val bytes = try {
        java.util.Base64.getDecoder().decode(base64Secret.trim())
    } catch (e: IllegalArgumentException) {
        throw IllegalStateException("DALFAM_AUTH_JWT_SECRET이 Base64가 아니다")
    }
    check(bytes.size >= 32) {
        "DALFAM_AUTH_JWT_SECRET에 32바이트 이상의 무작위 값을 Base64로 넣어야 한다(지금 ${bytes.size}바이트). server/CLAUDE.md 참고"
    }
    return SecretKeySpec(bytes, "HmacSHA256")
}
