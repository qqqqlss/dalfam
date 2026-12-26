package com.dwlee.dalfam.server.ai

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.time.Clock
import java.time.LocalDate

/**
 * 서버 전체의 하루 AI 예산(ADR 0017의 2겹). 돈이 드는 [AiClient]가 부르기 바로 전에 확인하고, 부른 뒤에 쓴 금액을 더한다.
 * 날짜는 [clock]의 시간대(한국) 자정에 바뀐다.
 *
 * 부르기 전에 금액을 예약하지 않으므로, 동시에 진행 중인 호출만큼은 예산을 넘을 수 있다.
 */
@Component
class AiBudget(
    private val store: AiSpendStore,
    private val clock: Clock,
    properties: AiProperties,
) {
    private val log = LoggerFactory.getLogger(javaClass)
    private val dailyLimitUsd = properties.budget.dailyLimitUsd

    /**
     * 오늘 예산이 남았는지 확인한다.
     *
     * @return 금액을 더할 날짜. 자정을 넘겨 끝난 호출도 시작한 날에 더하도록 [record]에 그대로 넘긴다.
     * @throws AiUnavailableException 오늘 쓴 금액이 예산에 닿았을 때.
     */
    fun requireAvailable(): LocalDate {
        val today = LocalDate.now(clock)
        if (store.spent(today) >= dailyLimitUsd) throw AiUnavailableException("BUDGET_EXCEEDED")
        return today
    }

    /** [date]에 쓴 금액을 더한다. 이 호출로 예산에 닿았으면 경고를 남긴다. */
    fun record(date: LocalDate, usd: BigDecimal) {
        val after = store.add(date, usd)
        val before = after - usd
        // 더한 뒤의 합은 호출마다 다르므로, 동시에 끝나도 경계를 넘긴 호출 하나만 여기 걸린다.
        if (before < dailyLimitUsd && after >= dailyLimitUsd) {
            log.warn(
                "AI 하루 예산을 다 썼다 spentUsd={} limitUsd={} at={}",
                after.toPlainString(), dailyLimitUsd.toPlainString(), clock.instant().atZone(clock.zone).toOffsetDateTime(),
            )
        }
    }
}
