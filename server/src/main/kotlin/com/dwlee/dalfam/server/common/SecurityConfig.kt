package com.dwlee.dalfam.server.common

import com.dwlee.dalfam.server.auth.AuthConfig
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain

/**
 * 요청 보안 설정. 앱은 쿠키·세션 없이 토큰을 헤더로 보내므로 세션을 만들지 않고, 쿠키를 노리는 공격을 막는 CSRF 확인도 끈다.
 *
 * AI 주소(`/ai/` 아래)는 로그인해야 쓸 수 있다(ADR 0018). `Authorization: Bearer <액세스 토큰>`을 [AuthConfig]의
 * JwtDecoder로 확인한다(서명·만료·발급자). 토큰이 없거나 맞지 않으면 401과 `WWW-Authenticate: Bearer` 헤더로 답하고,
 * 앱은 그것을 보고 리프레시 토큰으로 새 토큰을 받는다. 나머지(로그인 `/auth/`, 상태 확인 `/actuator/health`)는 연다.
 */
@Configuration
class SecurityConfig {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .httpBasic { it.disable() }
            .formLogin { it.disable() }
            .logout { it.disable() }
            .sessionManagement { it.sessionCreationPolicy(SessionCreationPolicy.STATELESS) }
            .authorizeHttpRequests {
                it.requestMatchers("/ai/**").authenticated()
                it.anyRequest().permitAll()
            }
            .oauth2ResourceServer { it.jwt { } }
        return http.build()
    }
}
