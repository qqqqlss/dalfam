package com.dwlee.dalfam.server.ai

import org.springframework.stereotype.Component

/**
 * 실제 AI를 부르지 않고 정해진 문장을 돌려준다. API 키와 비용 없이 앱과 서버를 이어 보기 위한 것이다.
 * 실제 Claude를 연결할 때 이 자리를 바꾼다.
 */
@Component
class FakeAiClient : AiClient {

    override fun analyzeStatus(snapshot: CycleSnapshot) = StatusAnalysis(
        summary = "[예시] 기록한 시작일 ${snapshot.recentStartDates.size}개를 보면 지금은 주기 ${snapshot.cycleDay}일째예요.",
        observations = listOf(
            if (snapshot.daysLate > 0) {
                "예정일이 ${snapshot.daysLate}일 지났어요."
            } else {
                "다음 예정일까지 ${snapshot.daysUntilNextPeriod}일 남았어요."
            },
            "평균 주기는 ${snapshot.averageCycleLength}일이에요.",
            when (snapshot.fertility) {
                Fertility.PEAK -> "배란이 예상되는 때라 임신 가능성이 가장 높아요."
                Fertility.HIGH -> "가임기로 예상되는 때라 임신 가능성이 높아요."
                // 가임기가 아니어도 임신할 수 있다. "안전한 날"로 읽힐 문구를 쓰지 않는다.
                Fertility.LOW -> "예상 가임기는 아니지만, 예상은 빗나갈 수 있어 임신 가능성이 없는 것은 아니에요."
            },
        ),
        consultReasons = snapshot.alerts.map { alert ->
            when (alert) {
                CycleAlert.SHORT_CYCLE -> "평균 주기가 짧은 편이라 진료를 받아 보는 것이 좋아요."
                CycleAlert.LONG_CYCLE -> "평균 주기가 긴 편이라 진료를 받아 보는 것이 좋아요."
                CycleAlert.IRREGULAR -> "주기 길이가 들쭉날쭉해서 진료를 받아 보는 것이 좋아요."
            }
        },
    )
}
