package com.dwlee.dalfam.server.common

import java.time.Clock
import java.time.Instant
import java.time.ZoneId

/** 테스트가 [now]를 바꿔 시각을 옮기는 시계. */
class MutableClock(var now: Instant, private val zone: ZoneId) : Clock() {
    override fun instant() = now
    override fun getZone() = zone
    override fun withZone(zone: ZoneId) = MutableClock(now, zone)
}
