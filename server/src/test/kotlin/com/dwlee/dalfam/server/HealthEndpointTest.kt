package com.dwlee.dalfam.server

import com.dwlee.dalfam.server.auth.TEST_JWT_SECRET
import com.dwlee.dalfam.server.common.TestDatabase
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import kotlin.test.Test

/**
 * 서버 전체를 띄워(@SpringBootTest) 설정이 맞물리는지, 상태 확인 주소가 열려 있는지 본다.
 * MockMvc는 실제 포트를 열지 않고 요청을 흉내 내서 보낸다.
 */
@SpringBootTest(properties = ["dalfam.auth.jwt.secret=$TEST_JWT_SECRET"])
@AutoConfigureMockMvc
@Import(TestDatabase::class)
class HealthEndpointTest(
    @Autowired private val mockMvc: MockMvc,
) {

    @Test
    fun `상태 확인 주소는 UP을 돌려준다`() {
        mockMvc.get("/actuator/health").andExpect {
            status { isOk() }
            jsonPath("$.status") { value("UP") }
        }
    }

    @Test
    fun `health 말고 다른 actuator 주소는 열지 않는다`() {
        mockMvc.get("/actuator/env").andExpect {
            status { isNotFound() }
        }
    }
}
