package com.dwlee.dalfam.server.quota

import org.springframework.stereotype.Service
import java.time.Clock
import java.time.LocalDate
import java.util.UUID

/** 사용자별 하루 한도 판정(ADR 0010, 0018). 기기를 바꾸거나 앱을 다시 깔아도 같은 한도를 쓴다. 날짜는 [clock]의 시간대(한국) 자정에 바뀐다. */
@Service
class QuotaService(
    private val store: QuotaStore,
    private val clock: Clock,
    properties: QuotaProperties,
) {
    private val limits = properties.free

    /**
     * 한 칸을 먼저 쓰고 [block]을 실행한다. 실패하면 돌려준다.
     *
     * 답을 받은 뒤에 세면, 기다리는 10~30초 동안 온 요청이 모두 통과한다. 실행 도중 서버가 꺼지면 한 칸이
     * 쓰인 채로 남는데, 비용이 이미 들었을 수 있어 그대로 둔다.
     *
     * @throws DailyLimitReachedException 남은 횟수가 없을 때. [block]은 실행하지 않는다.
     */
    fun <T> withQuota(userId: UUID, kind: QuotaKind, block: () -> T): T {
        // 자정을 넘겨 실패해도 쓴 날짜에 돌려주도록 키를 한 번만 만든다.
        val key = QuotaKey(userId, today(), kind)
        if (!store.tryAcquire(key, limits.of(kind))) {
            throw DailyLimitReachedException(status(userId))
        }
        try {
            return block()
        } catch (e: Throwable) {
            store.release(key)
            throw e
        }
    }

    fun status(userId: UUID): QuotaStatus {
        val date = today()
        fun balance(kind: QuotaKind): QuotaBalance {
            val limit = limits.of(kind)
            // 설정에서 한도를 줄이면 이미 쓴 횟수가 더 클 수 있다.
            val remaining = (limit - store.used(QuotaKey(userId, date, kind))).coerceAtLeast(0)
            return QuotaBalance(remaining = remaining, limit = limit)
        }
        return QuotaStatus(auto = balance(QuotaKind.AUTO), manual = balance(QuotaKind.MANUAL))
    }

    private fun today(): LocalDate = LocalDate.now(clock)
}
