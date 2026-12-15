package com.dwlee.dalfam.server.ai

import org.springframework.stereotype.Component

/**
 * 실제 AI를 부르지 않고 정해진 문장을 돌려준다. API 키와 비용 없이 앱과 서버를 이어 보기 위한 것이다.
 * 실제 Claude를 연결할 때 이 자리를 바꾼다.
 */
@Component
class FakeAiClient : AiClient {

    override fun analyzeStatus(snapshot: CycleSnapshot) = StatusAnalysis(
        summary = "[예시] 지금은 주기 ${snapshot.cycleDay}일째예요.",
        observations = listOf(
            if (snapshot.daysLate > 0) {
                "예정일이 ${snapshot.daysLate}일 지났어요."
            } else {
                "다음 예정일까지 ${snapshot.daysUntilNextPeriod}일 남았어요."
            },
            "평균 주기는 ${snapshot.averageCycleLength}일이에요.",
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
