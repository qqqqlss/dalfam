package com.dwlee.dalfam.server.ai

import com.anthropic.client.AnthropicClient
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.core.LogLevel
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import tools.jackson.databind.json.JsonMapper

/** `dalfam.ai.provider` 값에 따라 쓸 AiClient 하나를 고른다. 나머지 코드는 어느 쪽인지 모른다. */
@Configuration
class AiConfig {

    @Bean
    @ConditionalOnProperty("dalfam.ai.provider", havingValue = "fake")
    fun fakeAiClient(): AiClient = FakeAiClient()

    @Bean
    @ConditionalOnProperty("dalfam.ai.provider", havingValue = "claude")
    fun claudeAiClient(
        anthropicClient: AnthropicClient,
        jsonMapper: JsonMapper,
        properties: AiProperties,
        budget: AiBudget,
    ): AiClient = ClaudeAiClient(anthropicClient, jsonMapper, properties.claude, properties.claudePrice, budget)

    /** API 키는 SDK가 환경변수 ANTHROPIC_API_KEY에서 읽는다. 연결을 재사용하도록 하나만 만든다. */
    @Bean
    @ConditionalOnProperty("dalfam.ai.provider", havingValue = "claude")
    fun anthropicClient(properties: AiProperties): AnthropicClient = AnthropicOkHttpClient.builder()
        .fromEnv()
        .timeout(properties.claude.timeout)
        .maxRetries(properties.claude.maxRetries)
        // SDK의 자세한 로그에는 건강 정보가 실린다. 환경변수 ANTHROPIC_LOG로도 켜지지 않게 막는다.
        .logLevel(LogLevel.OFF)
        .build()
}
