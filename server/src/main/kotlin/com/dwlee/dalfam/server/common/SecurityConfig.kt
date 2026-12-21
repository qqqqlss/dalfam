package com.dwlee.dalfam.server.common

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.SecurityFilterChain

/**
 * 요청 보안 설정. 앱은 쿠키·세션 없이 토큰을 헤더로 보내므로 세션을 만들지 않고, 쿠키를 노리는 공격을 막는 CSRF 확인도 끈다.
 *
 * 지금은 모든 주소를 연다. AI 주소(`/ai/` 아래)가 로그인을 요구하게 하는 것은 ADR 0018의 3단계에서 한다.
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
            .authorizeHttpRequests { it.anyRequest().permitAll() }
        return http.build()
    }
}
