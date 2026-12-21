package com.dwlee.dalfam.server.auth

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

/**
 * 로그인 설정(`application.yml`의 `dalfam.auth`, ADR 0018). 비밀값([Jwt.secret])은 설정 파일에 쓰지 않고 환경변수로 받는다.
 */
@ConfigurationProperties("dalfam.auth")
data class AuthProperties(
    val google: Google,
    val jwt: Jwt,
) {
    /** @property clientIds 구글 ID 토큰의 `aud`로 받아 줄 OAuth 클라이언트 ID. 비어 있으면 모든 구글 로그인을 거절한다. */
    data class Google(val clientIds: List<String> = emptyList())

    /**
     * 우리 서버가 발급하는 토큰.
     *
     * @property secret 액세스 토큰(HS256) 서명 비밀값. 32바이트 이상을 Base64로 적는다(`DALFAM_AUTH_JWT_SECRET`).
     * @property accessTokenTtl 액세스 토큰 수명. 짧게 두고 리프레시 토큰으로 다시 받는다.
     * @property refreshTokenTtl 리프레시 토큰 수명. 쓸 때마다 새 것으로 바뀐다.
     */
    data class Jwt(
        val issuer: String,
        val secret: String = "",
        val accessTokenTtl: Duration,
        val refreshTokenTtl: Duration,
    )
}
