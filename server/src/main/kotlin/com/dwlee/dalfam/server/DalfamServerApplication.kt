package com.dwlee.dalfam.server

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication

/**
 * 서버의 시작점. 이 패키지와 하위 패키지의 @Component·@Service·@RestController 등을 찾아 등록한다.
 * 설정값 클래스(@ConfigurationProperties)는 @ConfigurationPropertiesScan이 찾는다.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
class DalfamServerApplication

fun main(args: Array<String>) {
    runApplication<DalfamServerApplication>(*args)
}
