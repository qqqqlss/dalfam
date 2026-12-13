package com.dwlee.dalfam.data.cycle

import app.cash.turbine.test
import com.dwlee.dalfam.data.datastore.PREFERENCES_FILE_NAME
import com.dwlee.dalfam.data.datastore.PreferencesFile
import com.dwlee.dalfam.data.datastore.createPreferencesDataStore
import com.dwlee.dalfam.domain.cycle.model.CyclePreferences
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

/**
 * 실제 파일에 쓰고 읽어 DataStore 매핑(키, null 처리)을 검증한다.
 *
 * 왜 jvmTest인가? 테스트마다 비어 있는 임시 폴더가 필요한데, 그걸 만드는 가장 쉬운 방법이
 * `java.nio.file.Files`다. commonTest에서는 `java.*`를 쓸 수 없다.
 */
class CyclePreferencesRepositoryImplTest {
    private val directory: File = Files.createTempDirectory("dalfam-prefs").toFile()
    private val scopes = mutableListOf<CoroutineScope>()

    /** 같은 파일을 여는 새 DataStore. 앱을 껐다 켠 상황을 흉내 낼 때 다시 부른다. */
    private fun newRepository(): CyclePreferencesRepositoryImpl {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO).also { scopes += it }
        val file = PreferencesFile(directory.resolve(PREFERENCES_FILE_NAME).absolutePath)
        return CyclePreferencesRepositoryImpl(createPreferencesDataStore(file, scope))
    }

    @AfterTest
    fun tearDown() {
        // scope를 끝내야 DataStore가 파일을 놓아준다. 그 뒤에 임시 폴더를 지운다.
        scopes.forEach { it.cancel() }
        directory.deleteRecursively()
    }

    @Test
    fun 저장한_적이_없으면_모두_null이다() = runTest {
        assertEquals(CyclePreferences(), newRepository().observe().first())
    }

    @Test
    fun 저장하면_새_값이_흘러온다() = runTest {
        val repository = newRepository()

        repository.observe().test {
            assertEquals(CyclePreferences(), awaitItem())

            repository.update(CyclePreferences(typicalCycleLength = 32, typicalPeriodLength = 6))

            assertEquals(CyclePreferences(typicalCycleLength = 32, typicalPeriodLength = 6), awaitItem())
        }
    }

    @Test
    fun null로_저장하면_키가_지워진다() = runTest {
        val repository = newRepository()
        repository.update(CyclePreferences(typicalCycleLength = 32, typicalPeriodLength = 6))

        repository.update(CyclePreferences(typicalCycleLength = 32))

        assertEquals(CyclePreferences(typicalCycleLength = 32), repository.observe().first())
    }

    @Test
    fun 파일에_남아서_다시_열어도_읽힌다() = runTest {
        newRepository().update(CyclePreferences(typicalCycleLength = 35))
        // 같은 파일에 DataStore 두 개가 동시에 살아 있으면 안 되므로 먼저 닫는다.
        scopes.forEach { it.cancel() }

        assertEquals(CyclePreferences(typicalCycleLength = 35), newRepository().observe().first())
    }
}
