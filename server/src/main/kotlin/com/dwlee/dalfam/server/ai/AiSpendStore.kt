package com.dwlee.dalfam.server.ai

import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.LocalDate
import java.util.concurrent.ConcurrentHashMap

/** 서버 전체가 하루에 AI에 쓴 금액(USD) 저장소. 서버가 여러 대가 되거나 DB가 생기면 구현만 바꾼다(ADR 0017). */
interface AiSpendStore {

    /**
     * [date]에 쓴 금액에 [usd]를 더하고, 더한 뒤의 합을 돌려준다.
     * 더하기와 읽기를 한 번에 해야 한다. 나누면 동시에 끝난 호출의 금액이 빠지거나, 누가 예산을 넘겼는지 알 수 없다.
     */
    fun add(date: LocalDate, usd: BigDecimal): BigDecimal

    fun spent(date: LocalDate): BigDecimal
}

/**
 * 메모리 구현. 서버를 다시 켜면 0으로 돌아가고, 그때는 제공사 월 한도가 받친다(ADR 0017).
 * 지난 날짜를 지우지 않지만 하루에 한 항목뿐이라 그대로 둔다.
 */
@Component
class InMemoryAiSpendStore : AiSpendStore {

    private val spentByDate = ConcurrentHashMap<LocalDate, BigDecimal>()

    // merge는 같은 키에 대해 한 번에 한 스레드만 실행한다.
    override fun add(date: LocalDate, usd: BigDecimal): BigDecimal =
        checkNotNull(spentByDate.merge(date, usd, BigDecimal::add))

    override fun spent(date: LocalDate): BigDecimal = spentByDate[date] ?: BigDecimal.ZERO
}
