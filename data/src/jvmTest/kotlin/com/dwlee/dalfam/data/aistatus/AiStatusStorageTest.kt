package com.dwlee.dalfam.data.aistatus

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dwlee.dalfam.data.datastore.PREFERENCES_FILE_NAME
import com.dwlee.dalfam.data.datastore.PreferencesFile
import com.dwlee.dalfam.data.datastore.createPreferencesDataStore
import com.dwlee.dalfam.data.network.ServerUrl
import com.dwlee.dalfam.data.network.createHttpClient
import com.dwlee.dalfam.domain.aistatus.model.AiQuota
import com.dwlee.dalfam.domain.aistatus.model.AiStatusReport
import com.dwlee.dalfam.domain.aistatus.model.Likelihood
import com.dwlee.dalfam.domain.aistatus.model.Possibility
import com.dwlee.dalfam.domain.aistatus.model.SavedAiStatus
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** jvmTest에 있는 이유는 CyclePreferencesRepositoryImplTest와 같다(임시 폴더에 `java.nio` 사용). */
class AiStatusStorageTest {
    private val directory: File = Files.createTempDirectory("dalfam-ai").toFile()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dataStore = createPreferencesDataStore(
        PreferencesFile(directory.resolve(PREFERENCES_FILE_NAME).absolutePath),
        scope,
    )
    private val consent = AiConsentRepositoryImpl(dataStore)
    private val installIds = InstallIdStore(dataStore)
    private val statuses = AiStatusRepositoryImpl(
        api = AiStatusApi(
            createHttpClient(MockEngine { respondError(HttpStatusCode.ServiceUnavailable) }),
            ServerUrl("http://server.test"),
        ),
        installIdStore = installIds,
        dataStore = dataStore,
    )

    private val today = LocalDate(2026, 12, 15)
    private val saved = SavedAiStatus(
        snapshot = testSnapshot(today),
        report = AiStatusReport(
            summary = "요약",
            observations = listOf("관찰"),
            possibilities = listOf(Possibility("제목", Likelihood.POSSIBLE, "근거")),
            consultReasons = listOf("이유"),
        ),
    )
    private val quota = AiQuota(date = today, remaining = 2, limit = 3)

    @AfterTest
    fun tearDown() {
        scope.cancel()
        directory.deleteRecursively()
    }

    @Test
    fun 처음에는_동의하지_않은_상태이고_저장한_답도_없다() = runTest {
        assertEquals(false, consent.observe().first())
        assertNull(statuses.observeSaved().first())
        assertNull(statuses.observeQuota().first())
    }

    @Test
    fun 동의하고_철회한다() = runTest {
        consent.update(true)
        assertEquals(true, consent.observe().first())

        consent.update(false)
        assertEquals(false, consent.observe().first())
    }

    @Test
    fun 예전_문구에_한_동의는_동의로_보지_않는다() = runTest {
        dataStore.edit { it[intPreferencesKey("ai_consent_version")] = 0 }

        assertEquals(false, consent.observe().first())
    }

    @Test
    fun 저장한_답을_그대로_돌려주고_clear로_지운다() = runTest {
        statuses.save(saved)
        statuses.saveQuota(quota)
        assertEquals(saved, statuses.observeSaved().first())
        assertEquals(quota, statuses.observeQuota().first())

        statuses.clear()
        assertNull(statuses.observeSaved().first())
        assertNull(statuses.observeQuota().first())
    }

    @Test
    fun 읽을_수_없는_답은_없는_것으로_본다() = runTest {
        val key = stringPreferencesKey("ai_last_status")
        statuses.save(saved)
        val json = checkNotNull(dataStore.data.first()[key])

        dataStore.edit { it[key] = "{}" }
        assertNull(statuses.observeSaved().first())

        dataStore.edit { it[key] = json.replace("LUTEAL", "사라진_이름") }
        assertNull(statuses.observeSaved().first())
    }

    @Test
    fun 설치_ID는_한_번_만들면_바뀌지_않는다() = runTest {
        val id = installIds.getOrCreate()
        statuses.clear()

        assertEquals(id, installIds.getOrCreate())
        assertEquals(36, id.length)
    }
}
