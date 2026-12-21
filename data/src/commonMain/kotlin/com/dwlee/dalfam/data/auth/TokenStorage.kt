package com.dwlee.dalfam.data.auth

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dwlee.dalfam.data.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.koin.core.annotation.Singleton

/** 서버가 발급한 토큰 한 쌍. 값은 로그에 남기지 않는다. */
@Serializable
internal data class AuthTokens(val accessToken: String, val refreshToken: String)

/**
 * 토큰을 기기에 저장할 때 쓰는 암호화. 키는 플랫폼의 보안 저장소(Android Keystore, iOS 키체인)에 두어
 * 앱 밖으로 꺼낼 수 없다. 플랫폼마다 달라서 `DataPlatformModule`이 넣는다.
 */
internal interface TokenCipher {
    fun encrypt(plainText: String): String

    /** 풀 수 없으면(키가 사라짐, 다른 기기에서 복원된 값) null. 그때는 다시 로그인하면 된다. */
    fun decrypt(cipherText: String): String?
}

/** HTTP 클라이언트와 로그인 저장소가 토큰을 꺼내 쓰고 바꿔 넣는 곳. 테스트에서는 메모리로 바꾼다. */
internal interface AuthTokenSource {
    /** 저장된 토큰. 없거나 풀 수 없으면 null. */
    val tokens: Flow<AuthTokens?>

    suspend fun load(): AuthTokens?

    suspend fun save(tokens: AuthTokens)

    suspend fun clear()
}

/**
 * 토큰 저장소. 설정 DataStore에 **암호화한 값**으로 둔다.
 *
 * DataStore 파일은 앱 전용 폴더라 다른 앱이 읽을 수 없지만, 루팅한 기기나 백업으로 새어 나갈 수 있어 한 번 더 감싼다.
 * (예전에 쓰던 EncryptedSharedPreferences는 지원이 끝나, Keystore 키로 직접 암호화하는 방식을 쓴다.)
 */
@Singleton
internal class TokenStorage(
    private val dataStore: DataStore<Preferences>,
    private val cipher: TokenCipher,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : AuthTokenSource {

    override val tokens: Flow<AuthTokens?> = dataStore.data
        .map { prefs -> prefs[TOKENS]?.let(::decode) }
        .distinctUntilChanged()
        .flowOn(ioDispatcher)

    override suspend fun load(): AuthTokens? = tokens.first()

    override suspend fun save(tokens: AuthTokens) {
        val encrypted = withContext(ioDispatcher) { cipher.encrypt(Json.encodeToString(tokens)) }
        dataStore.edit { it[TOKENS] = encrypted }
    }

    override suspend fun clear() {
        dataStore.edit { it.remove(TOKENS) }
    }

    private fun decode(stored: String): AuthTokens? {
        val json = cipher.decrypt(stored) ?: return null
        return try {
            Json.decodeFromString<AuthTokens>(json)
        } catch (e: SerializationException) {
            null
        }
    }

    private companion object {
        val TOKENS = stringPreferencesKey("auth_tokens")
    }
}
