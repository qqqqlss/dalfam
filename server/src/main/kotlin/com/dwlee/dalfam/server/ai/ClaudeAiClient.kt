package com.dwlee.dalfam.server.ai

import com.anthropic.client.AnthropicClient
import com.anthropic.errors.AnthropicException
import com.anthropic.errors.AnthropicIoException
import com.anthropic.errors.AnthropicServiceException
import com.anthropic.models.messages.MessageCreateParams
import com.anthropic.models.messages.OutputConfig
import com.anthropic.models.messages.StopReason
import com.anthropic.models.messages.StructuredMessage
import com.anthropic.models.messages.StructuredOutputConfig
import com.fasterxml.jackson.annotation.JsonPropertyDescription
import com.fasterxml.jackson.annotation.JsonUnwrapped
import org.slf4j.LoggerFactory
import org.springframework.core.io.ClassPathResource
import tools.jackson.databind.json.JsonMapper
import kotlin.time.TimeSource

/**
 * 실제 Claude를 부른다(ADR 0013·0014). 지시문은 `resources/prompts/status-system.md`에 있다.
 *
 * 스냅샷과 답은 로그에도 예외에도 싣지 않는다. SDK 예외의 메시지에는 주고받은 내용이 들어 있을 수 있어,
 * 원인 예외로 이어 붙이지 않고 결과 코드만 남긴다.
 */
class ClaudeAiClient(
    private val client: AnthropicClient,
    private val jsonMapper: JsonMapper,
    private val properties: AiProperties.Claude,
) : AiClient {

    private val log = LoggerFactory.getLogger(javaClass)
    private val systemPrompt = ClassPathResource("prompts/status-system.md").getContentAsString(Charsets.UTF_8)

    override fun analyzeStatus(snapshot: CycleSnapshot): StatusAnalysis {
        val started = TimeSource.Monotonic.markNow()
        var message: StructuredMessage<ClaudeStatusAnswer>? = null
        var result = "ERROR"
        try {
            message = send(snapshot)
            val answer = message.readAnswer()
            result = "OK"
            return answer.toAnalysis(snapshot)
        } catch (e: AnthropicException) {
            result = e.resultCode()
            throw AiUnavailableException(result)
        } catch (e: AiUnavailableException) {
            result = e.result
            throw e
        } finally {
            val usage = message?.usage()
            log.info(
                "AI 상태 요약 result={} inputTokens={} outputTokens={} elapsedMs={}",
                result, usage?.inputTokens(), usage?.outputTokens(), started.elapsedNow().inWholeMilliseconds,
            )
        }
    }

    private fun send(snapshot: CycleSnapshot): StructuredMessage<ClaudeStatusAnswer> {
        val params = MessageCreateParams.builder()
            .model(properties.model)
            .maxTokens(properties.maxTokens)
            // 답을 이 클래스의 JSON 모양으로만 받는다.
            .outputConfig(
                StructuredOutputConfig.builder<ClaudeStatusAnswer>()
                    .format(ClaudeStatusAnswer::class.java)
                    .effort(OutputConfig.Effort.of(properties.effort))
                    .build(),
            )
            .system(systemPrompt)
            .addUserMessage(jsonMapper.writeValueAsString(snapshot.toClaudeInput()))
            .build()
        return client.messages().create(params)
    }

    private fun StructuredMessage<ClaudeStatusAnswer>.readAnswer(): ClaudeStatusAnswer {
        // 거절하거나 잘린 답도 HTTP 200으로 온다. 내용을 읽기 전에 먼저 확인한다.
        when (stopReason().orElse(null)) {
            StopReason.END_TURN -> Unit
            StopReason.REFUSAL -> throw AiUnavailableException("REFUSAL")
            StopReason.MAX_TOKENS -> throw AiUnavailableException("MAX_TOKENS")
            else -> throw AiUnavailableException("UNEXPECTED_STOP")
        }
        // 생각 블록 등이 앞에 올 수 있어 글 블록을 찾아 읽는다.
        return content().firstNotNullOfOrNull { it.text().orElse(null) }?.text()
            ?: throw AiUnavailableException("EMPTY_ANSWER")
    }

    private fun AnthropicException.resultCode() = when (this) {
        is AnthropicServiceException -> "HTTP_${statusCode()}"
        is AnthropicIoException -> "IO_ERROR"
        else -> "INVALID_ANSWER"
    }
}

/**
 * Claude에게 보내는 값. 앱이 보낸 스냅샷에, AI가 세면 틀릴 수 있는 값을 서버가 계산해 더한다.
 *
 * 이름을 바꾸면 이 이름으로 뜻을 설명하는 `status-system.md`도 함께 고친다.
 */
internal data class ClaudeStatusInput(
    // 안쪽 객체로 묶지 않고 필드를 같은 높이에 펼친다.
    @get:JsonUnwrapped
    val snapshot: CycleSnapshot,
    val recentCycleLengths: List<Int>,
    val longerThanAllRecorded: Boolean?,
)

private fun CycleSnapshot.toClaudeInput() = ClaudeStatusInput(
    snapshot = this,
    recentCycleLengths = recentCycleLengths(),
    longerThanAllRecorded = isLongerThanAllRecorded(),
)

/** Claude에게 받는 답의 모양. 설명은 JSON 스키마에 실려 Claude가 읽는다. 진료 상담 이유는 규칙으로 만들어 여기 없다. */
internal data class ClaudeStatusAnswer(
    @field:JsonPropertyDescription("지금 상태를 한두 문장으로. 가장 궁금해할 점부터.")
    val summary: String,
    @field:JsonPropertyDescription("기록에서 보이는 사실이나 흐름. 1~3개, 하나에 한 문장.")
    val observations: List<String>,
    @field:JsonPropertyDescription("지금 상태를 설명하는 가능성. 그럴듯한 것부터 1~3개.")
    val possibilities: List<ClaudePossibility>,
)

internal data class ClaudePossibility(
    @field:JsonPropertyDescription("어떤 가능성인지 짧은 제목으로. 예: 임신 가능성")
    val title: String,
    @field:JsonPropertyDescription("얼마나 그럴듯한지")
    val likelihood: Likelihood,
    @field:JsonPropertyDescription("그렇게 본 근거. 이 사람의 기록에서 찾아 한두 문장으로.")
    val reason: String,
)

private fun ClaudeStatusAnswer.toAnalysis(snapshot: CycleSnapshot) = StatusAnalysis(
    summary = summary,
    observations = observations,
    possibilities = possibilities.map { Possibility(it.title, it.likelihood, it.reason) },
    consultReasons = snapshot.consultReasons(),
)
