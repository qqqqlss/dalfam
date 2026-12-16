package com.dwlee.dalfam.server.ai

import java.time.temporal.ChronoUnit

/**
 * 기록한 주기 길이(시작일에서 다음 시작일까지의 일수). 오래된 것부터이고, 시작일이 하나뿐이면 빈 목록이다.
 *
 * AI에 맡기지 않고 계산해서 넘긴다. Haiku가 28, 28, 29일을 28, 27, 29일로 센 적이 있다(ADR 0013).
 */
fun CycleSnapshot.recentCycleLengths(): List<Int> = recentStartDates.sorted()
    .zipWithNext { prev, next -> ChronoUnit.DAYS.between(prev, next).toInt() }

/**
 * 오늘 생리를 시작한다고 해도 이번 주기가 기록한 모든 주기보다 긴지. 견줄 주기가 없으면 null.
 *
 * 늦어진 것이 "지난 기록에서도 있던 일"인지 "기록에 없던 일"인지를 가른다.
 */
fun CycleSnapshot.isLongerThanAllRecorded(): Boolean? {
    val longest = recentCycleLengths().maxOrNull() ?: return null
    // cycleDay는 시작일이 1이므로, 오늘 시작하면 이번 주기 길이는 cycleDay - 1일이다.
    return cycleDay - 1 > longest
}
