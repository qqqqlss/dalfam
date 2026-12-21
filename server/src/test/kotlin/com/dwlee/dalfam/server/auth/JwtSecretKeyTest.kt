package com.dwlee.dalfam.server.auth

import java.util.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class JwtSecretKeyTest {

    @Test
    fun `32바이트 이상이면 HS256 키로 쓴다`() {
        assertEquals("HmacSHA256", jwtSecretKey(TEST_JWT_SECRET).algorithm)
    }

    @Test
    fun `비어 있으면 서버를 켜지 않는다`() {
        val e = assertFailsWith<IllegalStateException> { jwtSecretKey("") }
        assertTrue("DALFAM_AUTH_JWT_SECRET" in e.message.orEmpty())
    }

    @Test
    fun `32바이트보다 짧으면 서버를 켜지 않는다`() {
        val short = Base64.getEncoder().encodeToString(ByteArray(31) { 1 })
        assertFailsWith<IllegalStateException> { jwtSecretKey(short) }
    }

    @Test
    fun `Base64가 아니면 서버를 켜지 않는다`() {
        assertFailsWith<IllegalStateException> { jwtSecretKey("this is not base64!!") }
    }
}
