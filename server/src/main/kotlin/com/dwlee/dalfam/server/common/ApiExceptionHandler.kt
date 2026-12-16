package com.dwlee.dalfam.server.common

import com.dwlee.dalfam.server.ai.AiUnavailableException
import com.dwlee.dalfam.server.quota.DailyLimitReachedException
import com.dwlee.dalfam.server.quota.QuotaResponse
import com.dwlee.dalfam.server.quota.toResponse
import org.springframework.http.HttpStatus
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

/** 오류 응답. 앱은 [code]를 보고 화면 문구를 고른다. */
data class ErrorResponse(val code: String)

/** 하루 한도를 넘었을 때의 오류 응답. 앱이 남은 횟수를 맞출 수 있게 한도 상태를 함께 보낸다. */
data class LimitReachedResponse(val code: String, val quota: QuotaResponse)

/** 예외를 오류 응답으로 바꾸는 유일한 곳(ADR 0011). */
@RestControllerAdvice
class ApiExceptionHandler {

    /**
     * 요청 JSON을 읽을 수 없거나(필드 누락, 모르는 값) 값이 허용 범위를 벗어났다.
     *
     * 예외 메시지에는 앱이 보낸 건강 정보가 들어 있다. 로그에도 응답에도 싣지 않는다. 여기서 받지 않으면
     * Spring이 그 메시지를 WARN 로그로 남긴다.
     */
    @ExceptionHandler(MethodArgumentNotValidException::class, HttpMessageNotReadableException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleInvalidRequest() = ErrorResponse(code = "INVALID_REQUEST")

    @ExceptionHandler(DailyLimitReachedException::class)
    @ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
    fun handleDailyLimitReached(e: DailyLimitReachedException) =
        LimitReachedResponse(code = "DAILY_LIMIT_REACHED", quota = e.quota.toResponse())

    /** AI가 답하지 못했다. 쓴 횟수는 이미 돌려줬으므로 앱은 다시 시도하게 안내한다. 자세한 까닭은 로그에만 남긴다. */
    @ExceptionHandler(AiUnavailableException::class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    fun handleAiUnavailable() = ErrorResponse(code = "AI_UNAVAILABLE")
}
