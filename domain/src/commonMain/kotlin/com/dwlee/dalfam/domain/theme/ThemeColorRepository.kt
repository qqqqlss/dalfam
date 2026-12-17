package com.dwlee.dalfam.domain.theme

import com.dwlee.dalfam.domain.theme.model.ThemeColor
import kotlinx.coroutines.flow.Flow

/** 테마 색 저장소. 구현은 data 모듈(DataStore)에 있다. */
interface ThemeColorRepository {
    /** 저장된 값이 없거나 읽을 수 없으면 [ThemeColor.DEFAULT]를 흘려보낸다. */
    fun observe(): Flow<ThemeColor>

    suspend fun update(color: ThemeColor)
}
