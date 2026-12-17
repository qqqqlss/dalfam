package com.dwlee.dalfam.server.ai

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** 이 밖의 간격은 주기가 아니라 기록을 빠뜨린 것으로 본다. 앱이 평균을 낼 때 쓰는 범위와 같다. */
private val VALID_CYCLE_LENGTH = 15..60

/**
 * 기록한 주기 길이(시작일에서 다음 시작일까지의 일수). 오래된 것부터이고, 시작일이 하나뿐이면 빈 목록이다.
 *
 * AI에 맡기지 않고 계산해서 넘긴다. Haiku가 28, 28, 29일을 28, 27, 29일로 센 적이 있다(ADR 0013).
 * 기록을 빠뜨린 간격은 뺀다. 넣으면 84일 간격 하나 때문에 "지난 기록에도 이만큼 긴 주기가 있었다"고 잘못 안심시킨다.
 */
fun CycleSnapshot.recentCycleLengths(): List<Int> = recentStartDates.sorted()
    .zipWithNext { prev, next -> ChronoUnit.DAYS.between(prev, next).toInt() }
    .filter { it in VALID_CYCLE_LENGTH }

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

/** 이번 주기의 생리 예정일. 이미 지났을 수 있다. 앱이 보낸 남은 날과 지난 날로 되짚는다. */
fun CycleSnapshot.nextPeriodDate(): LocalDate = today.plusDays(daysUntilNextPeriod.toLong()).minusDays(daysLate.toLong())
