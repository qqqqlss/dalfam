package com.dwlee.dalfam.server.ai

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** `application.yml`을 실제로 읽어 확인한다. */
class AiPropertiesTest {
    private val context = ApplicationContextRunner()
        .withInitializer(ConfigDataApplicationContextInitializer())
        .withUserConfiguration(Config::class.java)

    @Test
    fun `설정한 모델의 단가와 하루 예산을 읽는다`() {
        context.run {
            val properties = it.getBean(AiProperties::class.java)

            assertEquals(ModelPrice(BigDecimal("0.1"), BigDecimal("0.5")), properties.claudePrice)
            assertEquals(BigDecimal("1"), properties.budget.dailyLimitUsd)
        }
    }

    @Test
    fun `모델만 바꾸고 단가를 적지 않으면 서버가 켜지지 않는다`() {
        context.withPropertyValues("dalfam.ai.claude.model=claude-unknown").run {
            val failure = assertNotNull(it.startupFailure)

            assertTrue(generateSequence(failure) { e -> e.cause }.any { e -> "claude-unknown" in e.message.orEmpty() })
        }
    }

    @Test
    fun `단가를 함께 적으면 다른 모델도 쓸 수 있다`() {
        context.withPropertyValues(
            "dalfam.ai.claude.model=claude-other",
            "dalfam.ai.budget.prices.claude-other.input-per-million=2",
            "dalfam.ai.budget.prices.claude-other.output-per-million=10",
        ).run {
            assertNull(it.startupFailure)
            assertEquals(ModelPrice(BigDecimal("2"), BigDecimal("10")), it.getBean(AiProperties::class.java).claudePrice)
        }
    }

    @Test
    fun `토큰 수에 100만 토큰당 단가를 곱한다`() {
        val price = ModelPrice(inputPerMillion = BigDecimal("0.10"), outputPerMillion = BigDecimal("0.50"))

        // 3,000 × 0.10 + 1,000 × 0.50 = 800 → 0.0008달러(약 1원)
        assertEquals(0, BigDecimal("0.0008").compareTo(price.costOf(inputTokens = 3000, outputTokens = 1000)))
    }

    @EnableConfigurationProperties(AiProperties::class)
    class Config
}
