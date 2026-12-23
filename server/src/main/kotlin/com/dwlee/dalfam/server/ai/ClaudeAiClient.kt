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
import org.slf4j.LoggerFactory
import org.springframework.core.io.ClassPathResource
import tools.jackson.databind.json.JsonMapper
import java.net.ConnectException
import java.net.UnknownHostException
import java.time.LocalDate
import kotlin.time.TimeSource

/**
 * 실제 Claude를 부른다(ADR 0013·0014). 지시문은 `resources/prompts/`에 있다.
 * 공통 지시문(`status-system.md`)에, 지금 상황에 맞는 규칙 하나를 골라 붙인다([situationPrompt]).
 *
 * 스냅샷과 답은 로그에도 예외에도 싣지 않는다. SDK 예외의 메시지에는 주고받은 내용이 들어 있을 수 있어,
 * 원인 예외로 이어 붙이지 않고 결과 코드만 남긴다.
 *
 * 부르기 바로 전에 서버 전체의 하루 예산을 확인하고, 부른 뒤에 쓴 금액을 [budget]에 더한다(ADR 0017).
 */
class ClaudeAiClient(
    private val client: AnthropicClient,
    private val jsonMapper: JsonMapper,
    private val properties: AiProperties.Claude,
    private val price: ModelPrice,
    private val budget: AiBudget,
) : AiClient {

    private val log = LoggerFactory.getLogger(javaClass)
    private val commonPrompt = readPrompt("status-system")
    private val latePrompt = readPrompt("status-late")
    private val fertileStartedPrompt = readPrompt("status-fertile-started")
    private val beforeFertilePrompt = readPrompt("status-before-fertile")

    override fun analyzeStatus(snapshot: CycleSnapshot): StatusAnalysis {
        val started = TimeSource.Monotonic.markNow()
        var message: StructuredMessage<ClaudeStatusAnswer>? = null
        var result = "ERROR"
        try {
            message = sendWithinBudget(snapshot)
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

    /**
     * 답을 쓸 수 있는지 보기 전에 금액부터 더한다. 거절·잘림·읽을 수 없는 답도 토큰을 쓴 만큼 돈이 들고,
     * 그때마다 사용자의 하루 한도는 돌려주므로 여기서 세지 않으면 끝없이 부를 수 있다.
     *
     * 재시도는 SDK가 안에서 하므로, 앞선 시도가 시간을 넘긴 뒤 성공하면 그 시도의 비용은 알 수 없어 빠진다.
     */
    private fun sendWithinBudget(snapshot: CycleSnapshot): StructuredMessage<ClaudeStatusAnswer> {
        val date = budget.requireAvailable()
        try {
            val message = send(snapshot)
            // 프롬프트 캐싱을 켜면 캐시 토큰은 inputTokens에 들어 있지 않으므로 따로 더해야 한다.
            val usage = message.usage()
            budget.record(date, price.costOf(usage.inputTokens(), usage.outputTokens()))
            return message
        } catch (e: AnthropicException) {
            if (e.mayHaveCost()) budget.record(date, worstCostWithoutUsage())
            throw e
        }
    }

    /**
     * 답을 못 받았지만 돈이 들었을 수 있는지. 시간을 넘기거나 중간에 끊겨도 Claude는 답을 만들고 있었을 수 있다.
     * 오류 상태 코드를 받았거나 연결조차 못 했으면 답을 만들지 않았다고 본다.
     */
    private fun AnthropicException.mayHaveCost() = when (this) {
        is AnthropicServiceException -> false
        else -> cause !is ConnectException && cause !is UnknownHostException
    }

    /**
     * 토큰 수를 모를 때 더할 금액. 0원으로 세면 시간 초과가 되풀이돼도 예산에 닿지 않으므로, 모든 시도가 출력 상한까지
     * 썼다고 넉넉히 잡는다. 입력은 이에 비해 아주 작아 뺀다.
     */
    private fun worstCostWithoutUsage() =
        price.costOf(inputTokens = 0, outputTokens = properties.maxTokens * (1 + properties.maxRetries))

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
            .system(commonPrompt + "\n" + situationPrompt(snapshot))
            .addUserMessage(jsonMapper.writeValueAsString(snapshot.toClaudeInput()))
            .build()
        return client.messages().create(params)
    }

    /**
     * 지금 상황에 맞는 규칙만 보낸다. 모든 상황의 규칙을 함께 보내면 Haiku가 다른 상황의 문장을 가져다 쓴다.
     * 예: 이미 늦었는데 "예정일이 지나도 생리가 시작되지 않으면".
     */
    private fun situationPrompt(snapshot: CycleSnapshot) = when {
        snapshot.daysLate > 0 -> latePrompt
        snapshot.today >= snapshot.fertileWindowStart -> fertileStartedPrompt
        else -> beforeFertilePrompt
    }

    private fun readPrompt(name: String) = ClassPathResource("prompts/$name.md").getContentAsString(Charsets.UTF_8)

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
 * Claude에게 보내는 값. 앱이 보낸 스냅샷에서 고르고, AI가 세면 틀릴 수 있는 값을 서버가 계산해 더한다.
 *
 * 오늘 임신될 가능성의 추정치(fertility)는 보내지 않는다. 말하지 말라고 해도 LOW를 보고 "가능성이 낮은 시기"라고
 * 해서 "안전한 날"로 읽혔다(ADR 0013).
 *
 * 이름을 바꾸면 이 이름으로 뜻을 설명하는 `status-system.md`도 함께 고친다.
 */
internal data class ClaudeStatusInput(
    val today: LocalDate,
    val recentStartDates: List<LocalDate>,
    val recentCycleLengths: List<Int>,
    val longerThanAllRecorded: Boolean?,
    val cycleDay: Int,
    val phase: CyclePhase,
    val fertileWindowStart: LocalDate,
    val fertileWindowEnd: LocalDate,
    val nextPeriodDate: LocalDate,
    val daysUntilNextPeriod: Int,
    val daysLate: Int,
    val averageCycleLength: Int,
    val averagePeriodLength: Int,
    val recordedCycleCount: Int,
    val alerts: Set<CycleAlert>,
)

private fun CycleSnapshot.toClaudeInput() = ClaudeStatusInput(
    today = today,
    recentStartDates = recentStartDates,
    recentCycleLengths = recentCycleLengths(),
    longerThanAllRecorded = isLongerThanAllRecorded(),
    cycleDay = cycleDay,
    phase = phase,
    fertileWindowStart = fertileWindowStart,
    fertileWindowEnd = fertileWindowEnd,
    nextPeriodDate = nextPeriodDate(),
    daysUntilNextPeriod = daysUntilNextPeriod,
    daysLate = daysLate,
    averageCycleLength = averageCycleLength,
    averagePeriodLength = averagePeriodLength,
    recordedCycleCount = recordedCycleCount,
    alerts = alerts,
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
