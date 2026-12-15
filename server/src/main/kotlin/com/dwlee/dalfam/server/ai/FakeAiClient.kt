package com.dwlee.dalfam.server.ai

import org.springframework.stereotype.Component
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * 실제 AI를 부르지 않고 정해진 문장을 돌려준다. API 키와 비용 없이 앱과 서버를 이어 보기 위한 것이다.
 * 실제 Claude를 연결할 때 이 자리를 바꾼다.
 */
@Component
class FakeAiClient : AiClient {

    override fun analyzeStatus(snapshot: CycleSnapshot) = StatusAnalysis(
        summary = "[예시] 지금은 주기 ${snapshot.cycleDay}일째예요.",
        observations = listOf(
            "평균 주기는 ${snapshot.averageCycleLength}일이에요.",
            if (snapshot.daysLate > 0) {
                "예정일이 ${snapshot.daysLate}일 지났어요."
            } else {
                "다음 예정일까지 ${snapshot.daysUntilNextPeriod}일 남았어요."
            },
        ),
        possibilities = if (snapshot.daysLate > 0) latePossibilities(snapshot) else listOf(todayFertility(snapshot)),
        consultReasons = consultReasons(snapshot),
    )

    /** 예정일이 지났을 때 궁금한 것은 "왜 늦지, 혹시 임신일까"다. */
    private fun latePossibilities(snapshot: CycleSnapshot): List<Possibility> {
        val pastLengths = snapshot.recentStartDates.sorted()
            .zipWithNext { prev, next -> ChronoUnit.DAYS.between(prev, next).toInt() }
        val isWithinPastRange = pastLengths.isNotEmpty() && snapshot.cycleDay <= pastLengths.max()

        return listOf(
            Possibility(
                title = "이번 주기가 조금 길어졌을 가능성",
                likelihood = if (isWithinPastRange) Likelihood.LIKELY else Likelihood.POSSIBLE,
                reason = if (isWithinPastRange) {
                    "기록한 주기가 ${pastLengths.min()}~${pastLengths.max()}일로 달라졌고, 지금은 그 안에 있어요."
                } else {
                    "배란이 늦어지면 생리도 그만큼 늦어져요. 다만 지금까지 기록한 주기보다는 길어요."
                },
            ),
            Possibility(
                title = "임신 가능성",
                likelihood = Likelihood.POSSIBLE,
                reason = "예상 가임기(${snapshot.fertileWindowStart.toKorean()}~${snapshot.fertileWindowEnd.toKorean()})에 " +
                    "관계가 있었다면 가능성이 있어요. 예정일이 지났으니 지금 임신 테스트기로 확인할 수 있어요.",
            ),
        )
    }

    private fun todayFertility(snapshot: CycleSnapshot) = when (snapshot.fertility) {
        Fertility.PEAK -> Possibility("오늘 임신될 가능성", Likelihood.POSSIBLE, "배란이 예상되는 기간이라 다른 날보다 높은 때예요.")
        Fertility.HIGH -> Possibility("오늘 임신될 가능성", Likelihood.POSSIBLE, "예상 가임기 안이라 다른 날보다 높은 때예요.")
        // 가임기가 아니어도 임신할 수 있다. "안전한 날"로 읽힐 문구를 쓰지 않는다.
        Fertility.LOW -> Possibility(
            title = "오늘 임신될 가능성",
            likelihood = Likelihood.UNLIKELY,
            reason = "예상 가임기가 아니라 비교적 낮은 때예요. 다만 예상이라 빗나갈 수 있어요.",
        )
    }

    private fun consultReasons(snapshot: CycleSnapshot): List<String> = buildList {
        snapshot.alerts.forEach { alert ->
            add(
                when (alert) {
                    CycleAlert.SHORT_CYCLE -> "평균 주기가 21일보다 짧아요."
                    CycleAlert.LONG_CYCLE -> "평균 주기가 35일보다 길어요."
                    CycleAlert.IRREGULAR -> "최근 주기 길이가 7일 넘게 달라졌어요."
                },
            )
        }
        if (snapshot.cycleDay > LONG_ABSENCE_DAYS) add("${LONG_ABSENCE_DAYS}일 넘게 생리가 없었어요.")
    }

    private fun LocalDate.toKorean() = "${monthValue}월 ${dayOfMonth}일"

    private companion object {
        const val LONG_ABSENCE_DAYS = 90
    }
}
