package com.dwlee.dalfam.data.notification

import app.cash.turbine.test
import com.dwlee.dalfam.data.cycle.CyclePreferencesRepositoryImpl
import com.dwlee.dalfam.data.datastore.PREFERENCES_FILE_NAME
import com.dwlee.dalfam.data.datastore.PreferencesFile
import com.dwlee.dalfam.data.datastore.createPreferencesDataStore
import com.dwlee.dalfam.domain.cycle.model.CyclePreferences
import com.dwlee.dalfam.domain.notification.model.ReminderSettings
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

/** jvmTest에 있는 이유는 CyclePreferencesRepositoryImplTest와 같다(임시 폴더에 `java.nio` 사용). */
class ReminderSettingsRepositoryImplTest {
    private val directory: File = Files.createTempDirectory("dalfam-reminder").toFile()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dataStore = createPreferencesDataStore(
        PreferencesFile(directory.resolve(PREFERENCES_FILE_NAME).absolutePath),
        scope,
    )
    private val repository = ReminderSettingsRepositoryImpl(dataStore)

    @AfterTest
    fun tearDown() {
        scope.cancel()
        directory.deleteRecursively()
    }

    @Test
    fun 저장한_적이_없으면_꺼져_있고_2일_전이다() = runTest {
        assertEquals(ReminderSettings(isEnabled = false, daysBefore = 2), repository.observe().first())
    }

    @Test
    fun 저장하면_새_값이_흘러온다() = runTest {
        repository.observe().test {
            assertEquals(ReminderSettings(), awaitItem())

            repository.update(ReminderSettings(isEnabled = true, daysBefore = 3))

            assertEquals(ReminderSettings(isEnabled = true, daysBefore = 3), awaitItem())
        }
    }

    @Test
    fun 평소_주기_설정과_한_파일에_있어도_서로_지우지_않는다() = runTest {
        val cyclePreferences = CyclePreferencesRepositoryImpl(dataStore)
        cyclePreferences.update(CyclePreferences(typicalCycleLength = 30))

        repository.update(ReminderSettings(isEnabled = true, daysBefore = 1))

        assertEquals(CyclePreferences(typicalCycleLength = 30), cyclePreferences.observe().first())
        assertEquals(ReminderSettings(isEnabled = true, daysBefore = 1), repository.observe().first())
    }
}
