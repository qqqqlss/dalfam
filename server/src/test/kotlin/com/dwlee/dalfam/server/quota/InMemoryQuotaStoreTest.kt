package com.dwlee.dalfam.server.quota

import java.time.LocalDate
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import kotlin.test.Test
import kotlin.test.assertEquals

class InMemoryQuotaStoreTest {
    private val store = InMemoryQuotaStore()
    private val key = QuotaKey(UUID.randomUUID(), LocalDate.of(2026, 12, 15), QuotaKind.MANUAL)

    @Test
    fun `동시에 온 요청도 한도까지만 통과한다`() {
        val start = CountDownLatch(1)
        val results = Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            val futures = List(200) {
                executor.submit(
                    Callable {
                        start.await()
                        store.tryAcquire(key, limit = 3)
                    },
                )
            }
            start.countDown()
            futures.map { it.get() }
        }

        assertEquals(3, results.count { it })
        assertEquals(3, store.used(key))
    }

    @Test
    fun `쓰지 않은 칸을 돌려줘도 0 아래로 내려가지 않는다`() {
        store.release(key)

        assertEquals(0, store.used(key))
    }
}
