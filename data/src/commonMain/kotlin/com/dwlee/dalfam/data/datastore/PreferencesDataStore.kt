package com.dwlee.dalfam.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.CoroutineScope
import okio.Path.Companion.toPath

/** 설정 파일 이름. Preferences DataStore는 확장자 `.preferences_pb`를 쓴다(내부가 protobuf 형식). */
internal const val PREFERENCES_FILE_NAME = "dalfam.preferences_pb"

/**
 * 설정 파일의 전체 경로. 앱 저장 폴더가 플랫폼마다 달라서 `DataPlatformModule`이 만든다.
 * 그냥 `String`으로 주고받으면 Koin 그래프에서 다른 문자열과 헷갈리므로 타입으로 감싼다.
 */
internal class PreferencesFile(val path: String)

/**
 * 설정 저장용 DataStore를 만든다.
 *
 * - 같은 파일에 DataStore를 두 개 만들면 안 된다(서로 덮어쓰지 않도록 라이브러리가 막고 예외를 던진다).
 *   그래서 Koin에 `@Singleton`으로 하나만 등록한다.
 * - [scope]: DataStore가 파일을 읽고 쓰는 코루틴이 도는 곳. 주입받은 IO Dispatcher로 만들어
 *   스레드 전환을 data 계층이 책임진다(ADR 0007).
 */
internal fun createPreferencesDataStore(file: PreferencesFile, scope: CoroutineScope): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(scope = scope, produceFile = { file.path.toPath() })
