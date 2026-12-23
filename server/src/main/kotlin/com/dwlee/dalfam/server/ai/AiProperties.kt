package com.dwlee.dalfam.server.ai

import org.springframework.boot.context.properties.ConfigurationProperties
import java.math.BigDecimal
import java.time.Duration

/**
 * AI 호출 설정(`application.yml`의 `dalfam.ai`). 모델을 비교하거나 바꿀 때 코드를 고치지 않게 설정에 둔다.
 */
@ConfigurationProperties("dalfam.ai")
data class AiProperties(
    val provider: Provider,
    val claude: Claude,
    val budget: Budget,
) {
    init {
        // 단가를 모르면 쓴 금액을 셀 수 없다. 0원으로 세지 않고, 모델만 바꾼 서버가 켜지지 않게 한다.
        require(claude.model in budget.prices) {
            "dalfam.ai.budget.prices에 설정한 모델(${claude.model})의 단가가 없다. 공식 가격표에서 찾아 적는다."
        }
    }

    /** 설정한 모델의 단가. */
    val claudePrice: ModelPrice get() = budget.prices.getValue(claude.model)

    enum class Provider {
        /** 정해진 문장으로 답한다. API 키가 필요 없고 비용이 들지 않는다. */
        FAKE,

        /** 실제 Claude를 부른다. 부를 때마다 비용이 든다. */
        CLAUDE,
    }

    /**
     * @property effort 얼마나 깊이 생각할지(low, medium, high, xhigh, max). 높을수록 느리고 비싸다.
     * @property maxTokens 답과 생각을 합친 출력 상한. 넘으면 답이 잘려 실패로 본다.
     * @property timeout 요청 한 번의 제한 시간. 재시도하면 그만큼 더 걸린다.
     */
    data class Claude(
        val model: String,
        val effort: String,
        val maxTokens: Long,
        val timeout: Duration,
        val maxRetries: Int,
    )

    /**
     * 서버 전체의 하루 예산(ADR 0017).
     *
     * @property dailyLimitUsd 한국 시간 하루에 쓸 수 있는 금액(USD). 0이면 AI를 부르지 않는다.
     * @property prices 모델 이름별 단가. 모델을 바꾸면 함께 바꾼다.
     */
    data class Budget(val dailyLimitUsd: BigDecimal, val prices: Map<String, ModelPrice>) {
        init {
            require(dailyLimitUsd.signum() >= 0) { "dalfam.ai.budget.daily-limit-usd는 0 이상이어야 한다" }
        }
    }
}

/** 모델 하나의 단가(USD, 100만 토큰당). 생각하는 토큰도 출력으로 센다. */
data class ModelPrice(val inputPerMillion: BigDecimal, val outputPerMillion: BigDecimal) {
    init {
        require(inputPerMillion.signum() > 0 && outputPerMillion.signum() > 0) { "AI 단가는 0보다 커야 한다" }
    }

    /** 나눗셈 없이 소수점만 옮겨 오차 없이 계산한다. */
    fun costOf(inputTokens: Long, outputTokens: Long): BigDecimal =
        (inputPerMillion * inputTokens.toBigDecimal() + outputPerMillion * outputTokens.toBigDecimal())
            .movePointLeft(6)
}
