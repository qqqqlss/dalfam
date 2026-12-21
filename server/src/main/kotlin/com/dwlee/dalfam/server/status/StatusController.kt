package com.dwlee.dalfam.server.status

import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.oauth2.jwt.Jwt
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

/**
 * 현재 주기 상태 요약(ADR 0012). 요청을 검증해 서비스에 넘기고, 결과를 응답으로 바꾸기만 한다.
 *
 * 로그인해야 부를 수 있다([com.dwlee.dalfam.server.common.SecurityConfig]). 토큰의 subject가 우리 사용자 ID다.
 */
@RestController
class StatusController(
    private val statusService: StatusService,
) {
    @PostMapping("/ai/status")
    fun analyze(
        @AuthenticationPrincipal jwt: Jwt,
        @Valid @RequestBody request: StatusRequest,
    ): StatusResponse =
        statusService.analyze(UUID.fromString(jwt.subject), request.kind, request.snapshot).toResponse()
}
