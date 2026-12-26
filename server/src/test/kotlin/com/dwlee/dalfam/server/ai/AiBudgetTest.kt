package com.dwlee.dalfam.server.ai

import com.dwlee.dalfam.server.common.MutableClock
import com.dwlee.dalfam.server.common.TimeConfig
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

@ExtendWith(OutputCaptureExtension::class)
class AiBudgetTest {
    private val clock = MutableClock(Instant.parse("2026-12-15T03:00:00Z"), TimeConfig().clock().zone)
    private val store = InMemoryAiSpendStore()
    private val today = LocalDate.of(2026, 12, 15)

    @Test
    fun `쓴 금액이 예산보다 적으면 부를 수 있고, 금액을 더할 날짜를 준다`() {
        val budget = budget(limitUsd = "1")
        budget.record(today, BigDecimal("0.999999"))

        assertEquals(today, budget.requireAvailable())
    }

    @Test
    fun `쓴 금액이 예산에 닿으면 부를 수 없다`() {
        val budget = budget(limitUsd = "1")
        budget.record(today, BigDecimal("0.4"))
        budget.record(today, BigDecimal("0.6"))

        assertEquals("BUDGET_EXCEEDED", assertFailsWith<AiUnavailableException> { budget.requireAvailable() }.result)
    }

    @Test
    fun `한국 시간 자정에 풀린다`() {
        val budget = budget(limitUsd = "1")
        clock.now = Instant.parse("2026-12-15T14:59:59Z") // 한국 23:59:59
        budget.record(budget.requireAvailable(), BigDecimal("1.5"))
        assertFailsWith<AiUnavailableException> { budget.requireAvailable() }

        clock.now = Instant.parse("2026-12-15T15:00:00Z") // 한국 다음 날 00:00
        assertEquals(today.plusDays(1), budget.requireAvailable())
    }

    @Test
    fun `예산을 0으로 두면 한 번도 부르지 않는다`() {
        assertFailsWith<AiUnavailableException> { budget(limitUsd = "0").requireAvailable() }
    }

    @Test
    fun `예산을 넘는 순간에만 금액과 시각을 경고로 남긴다`(output: CapturedOutput) {
        val budget = budget(limitUsd = "1")
        budget.record(today, BigDecimal("0.9"))
        assertEquals(0, output.warnings().size)

        budget.record(today, BigDecimal("0.2"))
        budget.record(today, BigDecimal("0.2"))

        assertTrue("spentUsd=1.1 limitUsd=1 at=2026-12-15T12:00+09:00" in output.warnings().single())
    }

    @Test
    fun `동시에 끝난 호출의 금액도 빠지지 않고, 경고는 한 번만 남긴다`(output: CapturedOutput) {
        val budget = budget(limitUsd = "0.01")
        val start = CountDownLatch(1)
        Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            val futures = List(200) {
                executor.submit {
                    start.await()
                    budget.record(today, BigDecimal("0.0001"))
                }
            }
            start.countDown()
            futures.forEach { it.get() }
        }

        assertEquals(0, BigDecimal("0.02").compareTo(store.spent(today)))
        assertEquals(1, output.warnings().size)
    }

    private fun budget(limitUsd: String) = AiBudget(store, clock, testAiProperties(dailyLimitUsd = limitUsd))

    private fun CapturedOutput.warnings() = all.lines().filter { "WARN" in it && "limitUsd=" in it }
}
