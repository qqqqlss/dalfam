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
        observations = listOfNotNull(
            when (snapshot.daysLate) {
                0 -> "다음 예정일까지 ${snapshot.daysUntilNextPeriod}일 남았어요."
                in 1..7 -> "예정일이 ${snapshot.daysLate}일 지났어요. 주기가 며칠씩 달라지는 건 흔한 일이에요."
                else -> "예정일이 ${snapshot.daysLate}일 지났어요. 임신 여부가 궁금하면 임신 테스트기로 확인할 수 있어요."
            },
            "평균 주기는 ${snapshot.averageCycleLength}일이에요.",
            // 예정일이 지난 사람이 궁금한 것은 "이미 임신했는지"다. 오늘의 가능성을 말하면 엉뚱한 안심이 된다.
            if (snapshot.daysLate > 0) null else when (snapshot.fertility) {
                Fertility.PEAK -> "배란이 예상되는 때라 임신 가능성이 가장 높아요."
                Fertility.HIGH -> "가임기로 예상되는 때라 임신 가능성이 높아요."
                // 가임기가 아니어도 임신할 수 있다. "안전한 날"로 읽힐 문구를 쓰지 않는다.
                Fertility.LOW -> "예상 가임기가 아니라 임신 가능성이 비교적 낮은 때예요. 다만 예상이라 빗나갈 수 있어요."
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
