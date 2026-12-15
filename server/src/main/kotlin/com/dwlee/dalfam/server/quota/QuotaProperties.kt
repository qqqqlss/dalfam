package com.dwlee.dalfam.server.quota

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * 요금제별 하루 한도(`application.yml`의 `dalfam.quota`). 앱을 업데이트하지 않고 숫자를 바꿀 수 있게 설정에 둔다.
 * 유료 요금제가 생기면 [free] 옆에 더한다.
 */
@ConfigurationProperties("dalfam.quota")
data class QuotaProperties(val free: PlanLimits)

data class PlanLimits(val auto: Int, val manual: Int) {

    fun of(kind: QuotaKind): Int = when (kind) {
        QuotaKind.AUTO -> auto
        QuotaKind.MANUAL -> manual
    }
}
