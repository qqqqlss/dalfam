package com.dwlee.dalfam.server.status

import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

/** 현재 주기 상태 요약(ADR 0012). 요청을 검증해 서비스에 넘기고, 결과를 응답으로 바꾸기만 한다. */
@RestController
class StatusController(
    private val statusService: StatusService,
) {
    @PostMapping("/ai/status")
    fun analyze(@Valid @RequestBody request: StatusRequest): StatusResponse =
        statusService.analyze(request.installId, request.kind, request.snapshot).toResponse()
}
