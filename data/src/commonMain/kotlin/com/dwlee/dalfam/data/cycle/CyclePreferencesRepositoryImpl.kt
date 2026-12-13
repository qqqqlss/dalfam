package com.dwlee.dalfam.data.cycle

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import com.dwlee.dalfam.domain.cycle.CyclePreferencesRepository
import com.dwlee.dalfam.domain.cycle.model.CyclePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import okio.IOException
import org.koin.core.annotation.Singleton

/**
 * Preferences DataStore 기반 [CyclePreferencesRepository].
 *
 * SharedPreferences와 비교하면:
 * - 읽기는 `getInt()` 대신 `data: Flow<Preferences>`. 값이 바뀌면 알아서 새 값이 온다.
 * - 쓰기는 `edit { }` 하나가 트랜잭션이다. `apply()`/`commit()`을 고를 필요가 없고 `suspend`라 main-safe.
 * - 키는 문자열이 아니라 타입이 붙은 키(`intPreferencesKey`)라서 Int 자리에 String을 넣는 실수를 컴파일러가 막는다.
 *
 * 스레드는 DataStore를 만들 때 넘긴 scope(IO Dispatcher)에서 돈다. 그래서 여기서 `withContext`를 따로 쓰지 않는다.
 */
@Singleton(binds = [CyclePreferencesRepository::class])
internal class CyclePreferencesRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : CyclePreferencesRepository {

    override fun observe(): Flow<CyclePreferences> =
        dataStore.data
            // 파일을 읽다 실패하면(디스크 오류 등) 설정이 없는 것으로 보고 기본값으로 계속 간다.
            // 그 밖의 예외(코루틴 취소 포함)는 삼키지 않고 다시 던진다.
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs ->
                CyclePreferences(
                    typicalCycleLength = prefs[TYPICAL_CYCLE_LENGTH],
                    typicalPeriodLength = prefs[TYPICAL_PERIOD_LENGTH],
                )
            }

    override suspend fun update(preferences: CyclePreferences) {
        dataStore.edit { prefs ->
            // null(모름)은 키를 지워서 표현한다. 그래야 읽을 때 null이 돌아온다.
            prefs.putOrRemove(TYPICAL_CYCLE_LENGTH, preferences.typicalCycleLength)
            prefs.putOrRemove(TYPICAL_PERIOD_LENGTH, preferences.typicalPeriodLength)
        }
    }

    private fun MutablePreferences.putOrRemove(
        key: Preferences.Key<Int>,
        value: Int?,
    ) {
        if (value == null) remove(key) else this[key] = value
    }

    private companion object {
        val TYPICAL_CYCLE_LENGTH = intPreferencesKey("typical_cycle_length")
        val TYPICAL_PERIOD_LENGTH = intPreferencesKey("typical_period_length")
    }
}
