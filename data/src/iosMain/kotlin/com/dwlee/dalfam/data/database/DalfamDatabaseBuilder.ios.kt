package com.dwlee.dalfam.data.database

import androidx.room3.Room
import androidx.room3.RoomDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/** 사용자에게 보이지 않는 Application Support 디렉터리에 둔다(Documents는 파일 앱에 노출될 수 있다). */
internal fun dalfamDatabaseBuilder(): RoomDatabase.Builder<DalfamDatabase> =
    Room.databaseBuilder<DalfamDatabase>(name = "${applicationSupportPath()}/$DATABASE_FILE_NAME")

/** 앱의 Application Support 디렉터리 경로. 없으면 만든다. DB와 설정 파일이 함께 쓴다. */
@OptIn(ExperimentalForeignApi::class)
internal fun applicationSupportPath(): String {
    val directory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSApplicationSupportDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = true,
        error = null,
    )
    return requireNotNull(directory?.path) { "Application Support 디렉터리를 찾을 수 없습니다." }
}
