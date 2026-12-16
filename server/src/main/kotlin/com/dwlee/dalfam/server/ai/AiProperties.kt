package com.dwlee.dalfam.server.ai

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

/**
 * AI 호출 설정(`application.yml`의 `dalfam.ai`). 모델을 비교하거나 바꿀 때 코드를 고치지 않게 설정에 둔다.
 */
@ConfigurationProperties("dalfam.ai")
data class AiProperties(
    val provider: Provider,
    val claude: Claude,
) {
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
}
