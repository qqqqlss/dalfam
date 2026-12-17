package com.dwlee.dalfam.server.eval

import com.dwlee.dalfam.server.DalfamServerApplication
import com.dwlee.dalfam.server.ai.AiClient
import com.dwlee.dalfam.server.ai.AiProperties
import com.dwlee.dalfam.server.ai.AiUnavailableException
import com.dwlee.dalfam.server.ai.CycleSnapshot
import com.dwlee.dalfam.server.ai.StatusAnalysis
import com.dwlee.dalfam.server.ai.recentCycleLengths
import org.springframework.boot.WebApplicationType
import org.springframework.boot.builder.SpringApplicationBuilder
import java.io.File
import java.time.LocalDate
import kotlin.system.exitProcess
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.measureTimedValue

/**
 * 가상의 기록을 실제 Claude에 물어보고 답을 파일로 남긴다. `./gradlew evalStatus`로 실행한다(호출마다 비용이 든다).
 *
 * 지시문이나 모델을 바꾼 뒤 다시 돌려 `git diff`로 전후 답을 견준다. AI의 답은 돌릴 때마다 조금씩 다르므로
 * CI에서 돌리거나 통과·실패로 쓰지 않는다.
 */
fun main(args: Array<String>) {
    val output = File(args.single())
    // 실제 서버와 같은 설정(application.yml)과 같은 AiClient를 쓴다. 웹 서버는 띄우지 않는다.
    val context = SpringApplicationBuilder(DalfamServerApplication::class.java)
        .web(WebApplicationType.NONE)
        .run("--dalfam.ai.provider=claude")

    context.use {
        val client = it.getBean(AiClient::class.java)
        val results = STATUS_EVAL_CASES.map { case -> evaluate(client, case) }
        if (results.all { result -> result.answer == null }) {
            println("답을 하나도 받지 못해 파일을 바꾸지 않았다: ${results.first().issues}")
            exitProcess(1)
        }
        output.parentFile.mkdirs()
        output.writeText(report(results, it.getBean(AiProperties::class.java).claude))
        println("${results.size}개 중 ${results.count { result -> result.issues.isNotEmpty() }}개에서 살펴볼 점을 찾았다: $output")
    }
}

private class EvalResult(
    val case: StatusEvalCase,
    val answer: StatusAnalysis?,
    val issues: List<String>,
    val elapsed: Duration,
)

private fun evaluate(client: AiClient, case: StatusEvalCase): EvalResult {
    val (outcome, elapsed) = measureTimedValue {
        try {
            Result.success(client.analyzeStatus(case.snapshot))
        } catch (e: AiUnavailableException) {
            Result.failure(e)
        }
    }
    val answer = outcome.getOrNull()
    val issues = answer?.let { checkStatusAnswer(case.snapshot, it) } ?: listOf("답을 받지 못함: ${outcome.exceptionOrNull()?.message}")
    return EvalResult(case, answer, issues, elapsed)
}

private fun report(results: List<EvalResult>, claude: AiProperties.Claude) = buildString {
    appendLine("# 상태 요약 평가 결과")
    appendLine()
    appendLine("`./gradlew evalStatus`가 만든 파일이다. 직접 고치지 않는다. 기록은 모두 가상이고 실제 사람의 것이 아니다.")
    appendLine()
    appendLine("- 돌린 날: ${LocalDate.now()}")
    appendLine("- 모델: ${claude.model}, effort ${claude.effort}")
    appendLine("- 살펴볼 점이 있는 답: ${results.count { it.issues.isNotEmpty() }}/${results.size}")
    val times = results.map { it.elapsed }
    appendLine("- 걸린 시간: 보통 ${times.sorted()[times.size / 2].toSeconds()}, 가장 긴 것 ${times.max().toSeconds()}")
    appendLine()
    appendLine("\"살펴볼 점\"은 글자로 찾은 것이라 꼭 잘못은 아니다. 걸리지 않은 답도 읽어 본다.")
    appendLine()
    appendLine("| # | 기록 | 살펴볼 점 |")
    appendLine("|---|---|---|")
    results.forEachIndexed { i, result ->
        appendLine("| ${i + 1} | ${result.case.name} | ${result.issues.joinToString("<br>").ifEmpty { "-" }} |")
    }
    results.forEachIndexed { i, result -> appendCase(i + 1, result) }
}

private fun StringBuilder.appendCase(number: Int, result: EvalResult) {
    appendLine()
    appendLine("## $number. ${result.case.name}")
    appendLine()
    appendLine("- 볼 것: ${result.case.focus}")
    appendLine("- 기록: ${result.case.snapshot.describe()}")
    appendLine("- 걸린 시간: ${result.elapsed.toSeconds()}")
    result.issues.forEach { appendLine("- **살펴볼 점**: $it") }
    val answer = result.answer ?: return

    appendLine()
    appendLine("> ${answer.summary}")
    appendLine()
    appendLine("가능성")
    appendLine()
    answer.possibilities.forEach { appendLine("- **${it.title}** (${it.likelihood}): ${it.reason}") }
    appendLine()
    appendLine("기록에서 본 점")
    appendLine()
    answer.observations.forEach { appendLine("- $it") }
    if (answer.consultReasons.isNotEmpty()) {
        appendLine()
        appendLine("진료 상담 이유(서버가 규칙으로 만듦)")
        appendLine()
        answer.consultReasons.forEach { appendLine("- $it") }
    }
}

private fun CycleSnapshot.describe(): String {
    val lengths = recentCycleLengths().joinToString(", ").ifEmpty { "없음" }
    val due = if (daysLate > 0) "${daysLate}일 늦음" else "예정일까지 ${daysUntilNextPeriod}일"
    return "주기 $lengths / 평균 ${averageCycleLength}일 / 오늘 ${cycleDay}일째 / $due / 임신 가능성 추정 $fertility / " +
        "예상 가임기 $fertileWindowStart~$fertileWindowEnd"
}

private fun Duration.toSeconds() = toString(DurationUnit.SECONDS, decimals = 1)
