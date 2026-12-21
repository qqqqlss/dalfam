package com.dwlee.dalfam.data.auth

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import app.cash.turbine.test
import com.dwlee.dalfam.data.datastore.PREFERENCES_FILE_NAME
import com.dwlee.dalfam.data.datastore.PreferencesFile
import com.dwlee.dalfam.data.datastore.createPreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** jvmTest에 있는 이유는 CyclePreferencesRepositoryImplTest와 같다(임시 폴더에 `java.nio` 사용). */
class TokenStorageTest {
    private val directory: File = Files.createTempDirectory("dalfam-auth").toFile()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dataStore = createPreferencesDataStore(
        PreferencesFile(directory.resolve(PREFERENCES_FILE_NAME).absolutePath),
        scope,
    )
    private val storage = TokenStorage(dataStore, PlainTextTokenCipher(), Dispatchers.IO)
    private val tokens = AuthTokens(accessToken = "access", refreshToken = "refresh")

    @AfterTest
    fun tearDown() {
        scope.cancel()
        directory.deleteRecursively()
    }

    @Test
    fun 저장한_토큰을_다시_읽고_지우면_없어진다() = runTest {
        storage.tokens.test {
            assertNull(awaitItem())

            storage.save(tokens)
            assertEquals(tokens, awaitItem())

            storage.clear()
            assertNull(awaitItem())
        }
    }

    @Test
    fun 암호화한_값으로_저장한다() = runTest {
        storage.save(tokens)

        val stored = checkNotNull(dataStore.data.first()[KEY])
        assertTrue(stored.startsWith("plain:"))
        assertFalse(stored == """{"accessToken":"access","refreshToken":"refresh"}""")
    }

    @Test
    fun 풀_수_없는_값이면_로그인하지_않은_것으로_본다() = runTest {
        dataStore.edit { it[KEY] = "다른 기기에서 복원된 값" }

        assertNull(storage.load())
    }

    private companion object {
        val KEY = stringPreferencesKey("auth_tokens")
    }
}
