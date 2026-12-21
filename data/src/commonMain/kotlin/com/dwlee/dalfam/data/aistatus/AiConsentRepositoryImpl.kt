package com.dwlee.dalfam.data.aistatus

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import com.dwlee.dalfam.domain.aistatus.AiConsentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import okio.IOException
import org.koin.core.annotation.Singleton

/**
 * 동의 여부를 예/아니오가 아니라 **동의한 문구의 버전**으로 저장한다.
 * 보내는 정보가 늘면 [CONSENT_VERSION]을 올린다. 그러면 예전에 동의한 사람에게도 다시 묻는다.
 */
@Singleton(binds = [AiConsentRepository::class])
internal class AiConsentRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : AiConsentRepository {

    override fun observe(): Flow<Boolean> =
        dataStore.data
            // 읽지 못하면 동의하지 않은 것으로 본다. 확실하지 않을 때는 보내지 않는 쪽이 안전하다.
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs -> prefs[AGREED_VERSION] == CONSENT_VERSION }

    override suspend fun update(agreed: Boolean) {
        dataStore.edit { prefs ->
            if (agreed) prefs[AGREED_VERSION] = CONSENT_VERSION else prefs.remove(AGREED_VERSION)
        }
    }

    private companion object {
        /**
         * 1: 시작일, 주기 계산값, 임신 가능성 추정치, 예상 가임기, 설치 ID.
         * 2: 설치 ID 대신 계정의 사용자 번호로 하루 횟수를 센다(ADR 0018). 서버에 남는 값이 계정과 이어지므로 다시 묻는다.
         */
        const val CONSENT_VERSION = 2
        val AGREED_VERSION = intPreferencesKey("ai_consent_version")
    }
}
