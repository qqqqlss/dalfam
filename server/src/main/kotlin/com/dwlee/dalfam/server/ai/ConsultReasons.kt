package com.dwlee.dalfam.server.ai

private const val LONG_ABSENCE_DAYS = 90

/**
 * 진료 상담이 도움이 될 만한 이유. 신호가 없으면 빈 목록이다.
 *
 * AI에 맡기지 않고 규칙으로 만든다. 신호가 있는데 빠뜨리거나, 없는데 진료를 권하는 일이 없어야 한다(ADR 0013).
 */
fun CycleSnapshot.consultReasons(): List<String> = buildList {
    alerts.forEach { alert ->
        add(
            when (alert) {
                CycleAlert.SHORT_CYCLE -> "평균 주기가 21일보다 짧아요."
                CycleAlert.LONG_CYCLE -> "평균 주기가 35일보다 길어요."
                CycleAlert.IRREGULAR -> "최근 주기 길이가 7일 넘게 달라졌어요."
            },
        )
    }
    if (cycleDay > LONG_ABSENCE_DAYS) add("${LONG_ABSENCE_DAYS}일 넘게 생리가 없었어요.")
}
