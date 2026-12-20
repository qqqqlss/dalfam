package com.dwlee.dalfam.data.theme

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.dwlee.dalfam.domain.theme.ThemeColorRepository
import com.dwlee.dalfam.domain.theme.model.ThemeColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import okio.IOException
import org.koin.core.annotation.Singleton

/** Preferences DataStore 기반 [ThemeColorRepository]. 다른 설정과 같은 파일을 쓴다(`ReminderSettingsRepositoryImpl` 참고). */
@Singleton(binds = [ThemeColorRepository::class])
internal class ThemeColorRepositoryImpl(
    private val dataStore: DataStore<Preferences>,
) : ThemeColorRepository {

    override fun observe(): Flow<ThemeColor> =
        dataStore.data
            // 읽기 실패는 기본 색으로, 그 밖의 예외는 다시 던진다.
            .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
            .map { prefs -> prefs[THEME_COLOR].toThemeColor() }
            // 같은 파일의 다른 설정이 바뀌어도 흘러온다. 앱 전체 색이므로 색이 바뀔 때만 알린다.
            .distinctUntilChanged()

    override suspend fun update(color: ThemeColor) {
        dataStore.edit { prefs -> prefs[THEME_COLOR] = color.storedValue() }
    }

    internal companion object {
        val THEME_COLOR = stringPreferencesKey("theme_color")
    }
}

/**
 * 파일에 적는 값. enum 이름(`name`)을 그대로 쓰면 이름을 바꿀 때 저장된 값을 못 읽게 되므로 따로 정한다.
 * 이미 쓴 값은 바꾸지 않는다.
 */
private fun ThemeColor.storedValue(): String = when (this) {
    ThemeColor.PINK -> "pink"
    ThemeColor.LAVENDER -> "lavender"
    ThemeColor.SKY -> "sky"
    ThemeColor.MINT -> "mint"
    ThemeColor.APRICOT -> "apricot"
}

/** 값이 없거나, 나중에 없어진 색처럼 모르는 값이면 기본 색. */
private fun String?.toThemeColor(): ThemeColor =
    ThemeColor.entries.find { it.storedValue() == this } ?: ThemeColor.DEFAULT
