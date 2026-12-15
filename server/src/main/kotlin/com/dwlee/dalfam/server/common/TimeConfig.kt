package com.dwlee.dalfam.server.common

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock
import java.time.ZoneId

/** 서버가 어느 시간대에서 돌든 "오늘"은 한국 날짜로 본다. 테스트는 시각을 정한 Clock으로 바꾼다. */
@Configuration
class TimeConfig {

    @Bean
    fun clock(): Clock = Clock.system(ZoneId.of("Asia/Seoul"))
}
