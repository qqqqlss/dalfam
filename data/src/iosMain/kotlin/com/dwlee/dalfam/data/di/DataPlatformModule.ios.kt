package com.dwlee.dalfam.data.di

import androidx.room3.RoomDatabase
import com.dwlee.dalfam.data.auth.TokenCipher
import com.dwlee.dalfam.data.auth.UnsupportedTokenCipher
import com.dwlee.dalfam.data.database.DalfamDatabase
import com.dwlee.dalfam.data.database.applicationSupportPath
import com.dwlee.dalfam.data.database.dalfamDatabaseBuilder
import com.dwlee.dalfam.data.datastore.PREFERENCES_FILE_NAME
import com.dwlee.dalfam.data.datastore.PreferencesFile
import com.dwlee.dalfam.data.network.ServerUrl
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.koin.core.annotation.Configuration
import org.koin.core.annotation.Module
import org.koin.core.annotation.Singleton

/**
 * iOS용 DB 빌더와 설정 파일 경로. Context 없이 Application Support 경로에 만든다.
 *
 * `@Configuration`: Android 쪽과 같은 이유로, `@KoinApplication`이 자동으로 찾아서 넣는다.
 */
@Module
@Configuration
class DataPlatformModule {

    @Singleton
    internal fun databaseBuilder(): RoomDatabase.Builder<DalfamDatabase> = dalfamDatabaseBuilder()

    @Singleton
    internal fun preferencesFile(): PreferencesFile =
        PreferencesFile("${applicationSupportPath()}/$PREFERENCES_FILE_NAME")

    /** 로그인 토큰 암호화. iOS 로그인(키체인)은 ADR 0018의 6단계에서 만든다. */
    @Singleton
    internal fun tokenCipher(): TokenCipher = UnsupportedTokenCipher()

    /** 서버와 실제로 통신하는 엔진. iOS는 시스템의 URLSession을 쓴다. */
    @Singleton
    internal fun httpClientEngine(): HttpClientEngine = Darwin.create()

    /**
     * 달팸 서버 주소. 아직 배포한 서버가 없어서 개발 PC의 로컬 서버(`server/`의 bootRun)를 본다.
     * iOS 시뮬레이터에서 localhost는 Mac 자신이다.
     * TODO 서버를 배포하면 https 주소로 바꾼다.
     */
    @Singleton
    internal fun serverUrl(): ServerUrl = ServerUrl("http://localhost:8080")
}
