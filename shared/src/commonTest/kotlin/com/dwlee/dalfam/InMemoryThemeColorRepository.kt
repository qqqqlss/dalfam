package com.dwlee.dalfam

import com.dwlee.dalfam.domain.theme.ThemeColorRepository
import com.dwlee.dalfam.domain.theme.model.ThemeColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** 테스트용 메모리 테마 색 저장소. */
class InMemoryThemeColorRepository(initial: ThemeColor = ThemeColor.DEFAULT) : ThemeColorRepository {
    private val state = MutableStateFlow(initial)

    val color: ThemeColor get() = state.value

    override fun observe(): Flow<ThemeColor> = state

    override suspend fun update(color: ThemeColor) {
        state.value = color
    }
}
