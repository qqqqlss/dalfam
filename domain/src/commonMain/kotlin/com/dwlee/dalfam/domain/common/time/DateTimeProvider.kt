package com.dwlee.dalfam.domain.common.time

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

/**
 * "지금"(기기 시간대의 날짜와 시각)을 제공한다.
 *
 * 생리 기록은 날짜만 다루므로 대부분 [DateProvider]로 충분하다. 알림은 "오늘 오전 9시가 이미 지났는지"를
 * 알아야 해서 시각까지 필요하다. 테스트에서 시각을 고정하려고 인터페이스로 둔다.
 */
fun interface DateTimeProvider {
    fun now(): LocalDateTime
}

class SystemDateTimeProvider(
    private val clock: Clock = Clock.System,
    private val timeZone: () -> TimeZone = { TimeZone.currentSystemDefault() },
) : DateTimeProvider {
    override fun now(): LocalDateTime = clock.now().toLocalDateTime(timeZone())
}
