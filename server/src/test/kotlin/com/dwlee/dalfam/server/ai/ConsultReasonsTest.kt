package com.dwlee.dalfam.server.ai

import kotlin.test.Test
import kotlin.test.assertEquals

class ConsultReasonsTest {

    @Test
    fun `신호가 없으면 진료를 권하지 않는다`() {
        assertEquals(emptyList(), testSnapshot(cycleDay = 90).consultReasons())
    }

    @Test
    fun `신호마다 이유를 하나씩 적는다`() {
        assertEquals(CycleAlert.entries.size, testSnapshot(alerts = CycleAlert.entries.toSet()).consultReasons().size)
    }

    @Test
    fun `90일 넘게 생리가 없으면 신호가 없어도 이유를 적는다`() {
        assertEquals(listOf("90일 넘게 생리가 없었어요."), testSnapshot(cycleDay = 91).consultReasons())
    }
}
