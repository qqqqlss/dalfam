package com.dwlee.dalfam.data.theme

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import app.cash.turbine.test
import com.dwlee.dalfam.data.datastore.PREFERENCES_FILE_NAME
import com.dwlee.dalfam.data.datastore.PreferencesFile
import com.dwlee.dalfam.data.datastore.createPreferencesDataStore
import com.dwlee.dalfam.data.notification.ReminderSettingsRepositoryImpl
import com.dwlee.dalfam.domain.notification.model.ReminderSettings
import com.dwlee.dalfam.domain.theme.model.ThemeColor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** jvmTest에 있는 이유는 CyclePreferencesRepositoryImplTest와 같다(임시 폴더에 `java.nio` 사용). */
class ThemeColorRepositoryImplTest {
    private val directory: File = Files.createTempDirectory("dalfam-theme").toFile()
    private val file: File = directory.resolve(PREFERENCES_FILE_NAME)
    private var scope = newScope()

    // 파일을 먼저 만들어 두는 테스트가 있어서, DataStore는 처음 쓸 때 만든다.
    private val dataStore by lazy { openDataStore() }
    private val repository by lazy { ThemeColorRepositoryImpl(dataStore) }

    private fun newScope() = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun openDataStore(): DataStore<Preferences> =
        createPreferencesDataStore(PreferencesFile(file.absolutePath), scope)

    @AfterTest
    fun tearDown() {
        scope.cancel()
        directory.deleteRecursively()
    }

    @Test
    fun 저장한_적이_없으면_분홍이다() = runTest {
        assertEquals(ThemeColor.PINK, repository.observe().first())
    }

    @Test
    fun 저장하면_새_색이_흘러온다() = runTest {
        repository.observe().test {
            assertEquals(ThemeColor.PINK, awaitItem())

            repository.update(ThemeColor.MINT)

            assertEquals(ThemeColor.MINT, awaitItem())
        }
    }

    @Test
    fun 모든_색은_앱을_다시_켜도_그대로다() = runTest {
        ThemeColor.entries.forEach { color ->
            ThemeColorRepositoryImpl(openDataStore()).update(color)
            // 앱 종료 흉내. 같은 파일에 DataStore는 하나만 열 수 있어서, 앞의 scope가 끝나야 새로 열 수 있다.
            checkNotNull(scope.coroutineContext[Job]).cancelAndJoin()
            scope = newScope()

            assertEquals(color, ThemeColorRepositoryImpl(openDataStore()).observe().first())

            checkNotNull(scope.coroutineContext[Job]).cancelAndJoin()
            scope = newScope()
        }
    }

    @Test
    fun 모르는_값이_저장돼_있으면_분홍이다() = runTest {
        dataStore.edit { it[ThemeColorRepositoryImpl.THEME_COLOR] = "rainbow" }

        assertEquals(ThemeColor.PINK, repository.observe().first())
    }

    @Test
    fun 파일이_깨져_읽을_수_없으면_분홍이다() = runTest {
        file.writeText("preferences 형식이 아닌 내용")

        assertEquals(ThemeColor.PINK, repository.observe().first())
    }

    @Test
    fun 다른_설정이_바뀌어도_색은_다시_흘러오지_않고_지워지지_않는다() = runTest {
        repository.update(ThemeColor.SKY)

        repository.observe().test {
            assertEquals(ThemeColor.SKY, awaitItem())

            ReminderSettingsRepositoryImpl(dataStore).update(ReminderSettings(isEnabled = true, daysBefore = 1))

            expectNoEvents()
        }
        assertEquals(ThemeColor.SKY, repository.observe().first())
    }
}
