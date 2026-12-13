package com.dwlee.dalfam.data.notification

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import com.dwlee.dalfam.domain.notification.ReminderSettingsRepository
import com.dwlee.dalfam.domain.notification.model.ReminderSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import okio.IOException
import org.koin.core.annotation.Singleton

/**
 * Preferences DataStore 기반 [ReminderSettingsRepository].
 *
 * 평소 주기 설정과 **같은 파일·같은 DataStore**를 쓴다. 키 이름만 다르면 한 파일에 여러 기능의 설정을 둘 수 있고,
 * 파일 하나에는 DataStore 하나만 있어야 하므로(`createPreferencesDataStore` 참고) 새로 만들지 않는다.
 */
@Singleton(binds = [ReminderSettingsRepository::class])
internal class ReminderSettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : ReminderSettingsRepository {

    override fun observe(): Flow<ReminderSettings> =
        dataStore.data
            // CyclePreferencesRepositoryImpl과 같다. 읽기 실패는 기본값(꺼짐)으로, 그 밖의 예외는 다시 던진다.
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs ->
                ReminderSettings(
                    isEnabled = prefs[ENABLED] ?: false,
                    daysBefore = prefs[DAYS_BEFORE] ?: ReminderSettings.DEFAULT_DAYS_BEFORE,
                )
            }

    override suspend fun update(settings: ReminderSettings) {
        dataStore.edit { prefs ->
            prefs[ENABLED] = settings.isEnabled
            prefs[DAYS_BEFORE] = settings.daysBefore
        }
    }

    private companion object {
        val ENABLED = booleanPreferencesKey("reminder_enabled")
        val DAYS_BEFORE = intPreferencesKey("reminder_days_before")
    }
}
