package com.dwlee.dalfam.server.auth

import com.dwlee.dalfam.server.common.TestDatabase
import com.dwlee.dalfam.server.common.TimeConfig
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.test.system.CapturedOutput
import org.springframework.boot.test.system.OutputCaptureExtension
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * 실제 PostgreSQL에서 사용자 저장소를 본다. 테이블은 Flyway가 만들고, 엔티티와 맞는지는 켜질 때 Hibernate가 검사한다.
 *
 * @DataJpaTest는 테스트마다 트랜잭션을 열고 되돌리지만, 여기서는 끈다. 실제처럼 호출마다 커밋해야 다른 스레드와 겹치는
 * 경우를 볼 수 있다. 되돌리지 않으므로 테스트마다 새 계정을 쓴다.
 */
@DataJpaTest
@Import(TestDatabase::class, JpaUserStore::class, TimeConfig::class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@ExtendWith(OutputCaptureExtension::class)
class JpaUserStoreTest(
    @Autowired private val store: UserStore,
    @Autowired private val jdbc: JdbcClient,
) {
    private val subject = "google-${UUID.randomUUID()}"

    @Test
    fun `처음 온 계정이면 사용자를 만들고, 다시 오면 같은 사용자를 찾는다`() {
        val first = store.findOrCreate(IdentityProvider.GOOGLE, subject)
        val again = store.findOrCreate(IdentityProvider.GOOGLE, subject)

        assertTrue(first.created)
        assertFalse(again.created)
        // 만든 시각까지 같다. DB가 저장하는 자릿수로 잘라 두지 않으면 여기서 달라진다.
        assertEquals(first.user, again.user)
    }

    @Test
    fun `계정이 다르면 사용자도 다르다`() {
        val one = store.findOrCreate(IdentityProvider.GOOGLE, subject)
        val other = store.findOrCreate(IdentityProvider.GOOGLE, "$subject-other")

        assertNotEquals(one.user.id, other.user.id)
    }

    @Test
    fun `같은 계정이 동시에 와도 사용자는 한 명만 남고, 계정 ID는 로그에 남지 않는다`(output: CapturedOutput) {
        val usersBefore = countUsers()
        val start = CountDownLatch(1)

        val lookups = Executors.newVirtualThreadPerTaskExecutor().use { executor ->
            val futures = List(50) {
                executor.submit(
                    Callable {
                        start.await()
                        store.findOrCreate(IdentityProvider.GOOGLE, subject)
                    },
                )
            }
            start.countDown()
            futures.map { it.get() }
        }

        assertEquals(1, lookups.count { it.created })
        assertEquals(1, lookups.map { it.user }.distinct().size)
        // 진 쪽이 만든 사용자가 주인 없이 남지 않는다.
        assertEquals(usersBefore + 1, countUsers())
        assertFalse(subject in output.all)
    }

    @Test
    fun `사용자를 지우면 이어진 외부 계정도 지워져, 다시 오면 새 사용자가 된다`() {
        val deleted = store.findOrCreate(IdentityProvider.GOOGLE, subject).user

        jdbc.sql("delete from users where id = :id").param("id", deleted.id).update()

        val again = store.findOrCreate(IdentityProvider.GOOGLE, subject)
        assertTrue(again.created)
        assertNotEquals(deleted.id, again.user.id)
    }

    private fun countUsers(): Long = jdbc.sql("select count(*) from users").query(Long::class.java).single()
}
