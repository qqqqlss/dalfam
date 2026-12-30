package com.dwlee.dalfam.server.common

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.context.annotation.Bean
import org.testcontainers.postgresql.PostgreSQLContainer

/**
 * 테스트용 PostgreSQL. DB가 필요한 테스트에 `@Import(TestDatabase::class)`로 넣는다. Docker가 켜져 있어야 한다.
 *
 * 테스트가 시작될 때 빈 DB를 띄우고 끝나면 지운다. @ServiceConnection이 접속 주소와 비밀번호를 application.yml 대신
 * 넣어 주고, 서버를 켤 때처럼 Flyway가 테이블을 만든다. 이미지는 compose.yaml과 같은 것을 쓴다.
 */
@TestConfiguration(proxyBeanMethods = false)
class TestDatabase {

    @Bean
    @ServiceConnection
    fun postgres() = PostgreSQLContainer("postgres:18-alpine")
}
