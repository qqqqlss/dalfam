package com.dwlee.dalfam.server.ai

import java.math.BigDecimal
import java.time.Duration

/** 테스트용 AI 설정. 단가는 계산하기 쉬운 가짜 값이다(입력 1토큰 0.000001달러, 출력 1토큰 0.00001달러). */
fun testAiProperties(
    dailyLimitUsd: String = "1",
    timeout: Duration = Duration.ofSeconds(5),
    maxRetries: Int = 0,
) = AiProperties(
    provider = AiProperties.Provider.CLAUDE,
    claude = AiProperties.Claude(
        model = "claude-haiku-5-5",
        effort = "low",
        maxTokens = 16000,
        timeout = timeout,
        maxRetries = maxRetries,
    ),
    budget = AiProperties.Budget(
        dailyLimitUsd = BigDecimal(dailyLimitUsd),
        prices = mapOf("claude-haiku-5-5" to ModelPrice(BigDecimal("1"), BigDecimal("10"))),
    ),
)
