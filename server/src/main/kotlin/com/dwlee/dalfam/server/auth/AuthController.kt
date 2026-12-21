package com.dwlee.dalfam.server.auth

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

/** 로그인·토큰 갱신·로그아웃(ADR 0018). 로그인 없이 부르는 주소다. */
@RestController
class AuthController(
    private val authService: AuthService,
) {
    @PostMapping("/auth/google")
    fun loginWithGoogle(@Valid @RequestBody request: GoogleLoginRequest): TokenResponse =
        authService.loginWithGoogle(request.idToken).toResponse()

    @PostMapping("/auth/refresh")
    fun refresh(@Valid @RequestBody request: RefreshTokenRequest): TokenResponse =
        authService.refresh(request.refreshToken).toResponse()

    @PostMapping("/auth/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun logout(@Valid @RequestBody request: RefreshTokenRequest) {
        authService.logout(request.refreshToken)
    }
}
