package com.dwlee.dalfam.server.quota

/** 응답에 싣는 오늘 한도 상태. 앱은 세지 않고 이 값만 보여 준다. */
data class QuotaResponse(val auto: QuotaBalanceResponse, val manual: QuotaBalanceResponse)

data class QuotaBalanceResponse(val remaining: Int, val limit: Int)

fun QuotaStatus.toResponse() = QuotaResponse(auto = auto.toResponse(), manual = manual.toResponse())

private fun QuotaBalance.toResponse() = QuotaBalanceResponse(remaining = remaining, limit = limit)
