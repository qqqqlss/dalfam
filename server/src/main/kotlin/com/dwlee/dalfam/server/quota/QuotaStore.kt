package com.dwlee.dalfam.server.quota

import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** 횟수를 세는 단위. 서버가 저장하는 것은 이 값과 횟수뿐이고, 건강 정보는 없다(ADR 0010). [userId]는 우리 사용자 ID다(ADR 0018). */
data class QuotaKey(val userId: UUID, val date: LocalDate, val kind: QuotaKind)

/** 하루 사용 횟수 저장소. AWS에서 쓸 구현은 배포 ADR에서 정한다(ADR 0011). */
interface QuotaStore {

    /**
     * 쓴 횟수가 [limit]보다 적으면 한 칸 쓰고 true, 아니면 그대로 두고 false.
     * 확인과 증가를 한 번에 해야 한다. 나누면 동시에 온 요청이 함께 통과해 한도를 넘는다.
     */
    fun tryAcquire(key: QuotaKey, limit: Int): Boolean

    /** 쓴 한 칸을 돌려준다. */
    fun release(key: QuotaKey)

    fun used(key: QuotaKey): Int
}

/**
 * 로컬용 메모리 구현. 서버를 다시 켜면 횟수가 사라지고, 서버가 여러 대면 따로 센다.
 * 지난 날짜도 지우지 않으므로 배포에는 쓰지 않는다.
 */
@Component
class InMemoryQuotaStore : QuotaStore {

    private val counts = ConcurrentHashMap<QuotaKey, Int>()

    override fun tryAcquire(key: QuotaKey, limit: Int): Boolean {
        var acquired = false
        // compute는 같은 키에 대해 한 번에 한 스레드만 실행한다.
        counts.compute(key) { _, count ->
            val used = count ?: 0
            acquired = used < limit
            if (acquired) used + 1 else count
        }
        return acquired
    }

    override fun release(key: QuotaKey) {
        // null을 돌려주면 항목이 지워진다.
        counts.computeIfPresent(key) { _, count -> (count - 1).takeIf { it > 0 } }
    }

    override fun used(key: QuotaKey): Int = counts[key] ?: 0
}
