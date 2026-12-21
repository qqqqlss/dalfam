package com.dwlee.dalfam.data.di

import android.content.Context
import androidx.room3.RoomDatabase
import com.dwlee.dalfam.data.auth.KeystoreTokenCipher
import com.dwlee.dalfam.data.auth.TokenCipher
import com.dwlee.dalfam.data.database.DalfamDatabase
import com.dwlee.dalfam.data.database.dalfamDatabaseBuilder
import com.dwlee.dalfam.data.datastore.PREFERENCES_FILE_NAME
import com.dwlee.dalfam.data.datastore.PreferencesFile
import com.dwlee.dalfam.data.network.ServerUrl
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton

/**
 * Android용 DB 빌더.
 *
 * `Context` 파라미터는 앱 시작 시 `androidContext(...)`로 넘긴 것을 Koin이 넣어 준다.
 * (DSL에서는 `androidContext()`를 직접 불렀다. Hilt라면 `@ApplicationContext`를 붙이는 자리다.)
 *
 * `@Configuration`: 누가 `includes`에 적지 않아도 `@KoinApplication`이 이 모듈을 찾아서 넣는다.
 * 플랫폼마다 다른 클래스를 공통 코드에서 이름으로 부를 수 없어서 이 방식을 쓴다.
 * Hilt의 `@InstallIn(SingletonComponent::class)`와 같은 역할이다.
 */
@Module
@Configuration
class DataPlatformModule {

    @Singleton
    internal fun databaseBuilder(context: Context): RoomDatabase.Builder<DalfamDatabase> =
        dalfamDatabaseBuilder(context)

    /** 앱 전용 내부 저장소(`/data/data/<패키지>/files`). 다른 앱은 읽을 수 없다. */
    @Singleton
    internal fun preferencesFile(context: Context): PreferencesFile =
        PreferencesFile(context.filesDir.resolve(PREFERENCES_FILE_NAME).absolutePath)

    /** 로그인 토큰 암호화. 키는 Android Keystore에 둔다. */
    @Singleton
    internal fun tokenCipher(): TokenCipher = KeystoreTokenCipher()

    /** 서버와 실제로 통신하는 엔진. Android는 OkHttp를 쓴다. */
    @Singleton
    internal fun httpClientEngine(): HttpClientEngine = OkHttp.create()

    /**
     * 달팸 서버 주소. 아직 배포한 서버가 없어서 개발 PC의 로컬 서버(`server/`의 bootRun)를 본다.
     * 휴대폰의 localhost를 PC로 이어 주려면 `adb reverse tcp:8080 tcp:8080`을 한 번 실행한다(다시 연결하면 다시).
     * 에뮬레이터용 주소 10.0.2.2는 쓸 수 없다. Android 17(targetSdk 37)은 앱이 로컬 네트워크에 붙는 것을 막는다.
     * http는 디버그 빌드에서만 허용한다(androidApp의 network_security_config).
     * TODO 서버를 배포하면 https 주소로 바꾼다.
     */
    @Singleton
    internal fun serverUrl(): ServerUrl = ServerUrl("http://localhost:8080")
}
