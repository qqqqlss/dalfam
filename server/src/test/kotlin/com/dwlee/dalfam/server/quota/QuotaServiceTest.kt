package com.dwlee.dalfam.server.quota

import com.dwlee.dalfam.server.common.TimeConfig
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class QuotaServiceTest {
    private val clock = MutableClock(Instant.parse("2026-12-15T03:00:00Z"), TimeConfig().clock().zone)
    private val service = QuotaService(
        store = InMemoryQuotaStore(),
        clock = clock,
        properties = QuotaProperties(free = PlanLimits(auto = 2, manual = 3)),
    )
    private val installId = UUID.randomUUID()

    @Test
    fun `한도를 넘으면 실행하지 않고 남은 횟수를 알린다`() {
        repeat(3) { use(QuotaKind.MANUAL) }

        var executed = false
        val e = assertFailsWith<DailyLimitReachedException> {
            service.withQuota(installId, QuotaKind.MANUAL) { executed = true }
        }

        assertFalse(executed)
        assertEquals(status(auto = 2, manual = 0), e.quota)
    }

    @Test
    fun `AUTO와 MANUAL은 따로 센다`() {
        repeat(2) { use(QuotaKind.AUTO) }
        use(QuotaKind.MANUAL)

        assertFailsWith<DailyLimitReachedException> { use(QuotaKind.AUTO) }
        assertEquals(status(auto = 0, manual = 2), service.status(installId))
    }

    @Test
    fun `설치마다 따로 센다`() {
        repeat(3) { use(QuotaKind.MANUAL) }

        assertEquals(status(auto = 2, manual = 3), service.status(UUID.randomUUID()))
    }

    @Test
    fun `실패하면 쓴 횟수를 돌려준다`() {
        assertFailsWith<IllegalStateException> {
            service.withQuota(installId, QuotaKind.MANUAL) { error("AI 오류") }
        }

        assertEquals(status(auto = 2, manual = 3), service.status(installId))
    }

    @Test
    fun `한국 시간 자정에 다시 채워진다`() {
        clock.now = Instant.parse("2026-12-15T14:59:59Z") // 한국 23:59:59
        repeat(3) { use(QuotaKind.MANUAL) }
        assertEquals(status(auto = 2, manual = 0), service.status(installId))

        clock.now = Instant.parse("2026-12-15T15:00:00Z") // 한국 다음 날 00:00
        assertEquals(status(auto = 2, manual = 3), service.status(installId))
    }

    @Test
    fun `자정을 넘겨 실패하면 쓴 날짜에 돌려준다`() {
        val beforeMidnight = Instant.parse("2026-12-15T14:59:59Z")
        clock.now = beforeMidnight
        assertFailsWith<IllegalStateException> {
            service.withQuota(installId, QuotaKind.MANUAL) {
                clock.now = Instant.parse("2026-12-15T15:00:05Z")
                use(QuotaKind.MANUAL)
                error("AI 오류")
            }
        }

        assertEquals(status(auto = 2, manual = 2), service.status(installId))
        clock.now = beforeMidnight
        assertEquals(status(auto = 2, manual = 3), service.status(installId))
    }

    private fun use(kind: QuotaKind) = service.withQuota(installId, kind) {}

    private fun status(auto: Int, manual: Int) =
        QuotaStatus(auto = QuotaBalance(auto, limit = 2), manual = QuotaBalance(manual, limit = 3))

    private class MutableClock(var now: Instant, private val zone: ZoneId) : Clock() {
        override fun instant() = now
        override fun getZone() = zone
        override fun withZone(zone: ZoneId) = MutableClock(now, zone)
    }
}
