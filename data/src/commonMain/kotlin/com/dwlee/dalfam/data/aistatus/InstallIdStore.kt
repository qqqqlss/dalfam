package com.dwlee.dalfam.data.aistatus

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import org.koin.core.annotation.Singleton
import kotlin.uuid.Uuid

/**
 * 서버가 하루 횟수를 세는 데 쓰는 무작위 설치 ID(ADR 0010). 사람이나 기기를 알 수 있는 값이 아니다.
 *
 * 앱을 켤 때가 아니라 서버를 처음 부를 때 만든다. AI 기능을 쓰지 않으면 ID도 생기지 않는다.
 * 동의를 철회해도 지우지 않는다. 지우면 철회했다 다시 동의하는 것으로 하루 한도가 풀린다.
 */
@Singleton
internal class InstallIdStore(
    private val dataStore: DataStore<Preferences>,
) {
    suspend fun getOrCreate(): String {
        // edit은 한 번에 하나씩 실행된다. 동시에 불러도 ID가 둘 생기지 않는다.
        val prefs = dataStore.edit { prefs ->
            if (prefs[INSTALL_ID] == null) prefs[INSTALL_ID] = Uuid.random().toString()
        }
        return checkNotNull(prefs[INSTALL_ID])
    }

    private companion object {
        val INSTALL_ID = stringPreferencesKey("install_id")
    }
}
