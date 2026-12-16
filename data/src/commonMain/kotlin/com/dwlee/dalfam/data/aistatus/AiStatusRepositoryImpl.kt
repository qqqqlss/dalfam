package com.dwlee.dalfam.data.aistatus

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dwlee.dalfam.domain.aistatus.AiStatusRepository
import com.dwlee.dalfam.domain.aistatus.AiStatusResponse
import com.dwlee.dalfam.domain.aistatus.model.AiQuota
import com.dwlee.dalfam.domain.aistatus.model.AiRequestKind
import com.dwlee.dalfam.domain.aistatus.model.CycleSnapshot
import com.dwlee.dalfam.domain.aistatus.model.SavedAiStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import okio.IOException
import org.koin.core.annotation.Singleton

/**
 * 서버에서 받은 답을 설정과 같은 DataStore 파일에 JSON 한 줄로 저장한다.
 * 마지막 답 하나만 있으면 되고 검색할 일도 없어서 Room 테이블을 만들지 않았다.
 */
@Singleton(binds = [AiStatusRepository::class])
internal class AiStatusRepositoryImpl(
    private val api: AiStatusApi,
    private val installIdStore: InstallIdStore,
    private val dataStore: DataStore<Preferences>,
) : AiStatusRepository {

    // Ktor의 suspend 함수는 스레드를 막지 않으므로 withContext가 필요 없다.
    override suspend fun request(kind: AiRequestKind, snapshot: CycleSnapshot): AiStatusResponse =
        api.analyze(installId = installIdStore.getOrCreate(), kind = kind, snapshot = snapshot)

    override fun observeSaved(): Flow<SavedAiStatus?> =
        observeJson(LAST_STATUS) { Json.decodeFromString<StoredAiStatus>(it).toDomain() }

    override suspend fun save(status: SavedAiStatus) {
        val json = Json.encodeToString(status.toStored())
        dataStore.edit { it[LAST_STATUS] = json }
    }

    override fun observeQuota(): Flow<AiQuota?> =
        observeJson(QUOTA) { Json.decodeFromString<StoredAiQuota>(it).toDomain() }

    override suspend fun saveQuota(quota: AiQuota) {
        val json = Json.encodeToString(quota.toStored())
        dataStore.edit { it[QUOTA] = json }
    }

    override suspend fun clear() {
        dataStore.edit { prefs ->
            prefs.remove(LAST_STATUS)
            prefs.remove(QUOTA)
        }
    }

    private fun <T> observeJson(key: Preferences.Key<String>, decode: (String) -> T): Flow<T?> =
        dataStore.data
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs -> prefs[key] }
            // 같은 파일의 다른 설정이 바뀔 때마다 다시 해석하지 않는다.
            .distinctUntilChanged()
            .map { json ->
                try {
                    json?.let(decode)
                } catch (e: IllegalArgumentException) {
                    // 예전 버전이 남긴 모양이라 읽을 수 없다(SerializationException도 이 타입이다). 없는 것으로 본다.
                    null
                }
            }

    private companion object {
        val LAST_STATUS = stringPreferencesKey("ai_last_status")
        val QUOTA = stringPreferencesKey("ai_quota")
    }
}
