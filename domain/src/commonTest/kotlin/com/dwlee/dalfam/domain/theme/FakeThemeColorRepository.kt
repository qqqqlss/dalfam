package com.dwlee.dalfam.domain.theme

import com.dwlee.dalfam.domain.theme.model.ThemeColor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeThemeColorRepository(initial: ThemeColor = ThemeColor.DEFAULT) : ThemeColorRepository {
    private val state = MutableStateFlow(initial)

    override fun observe(): Flow<ThemeColor> = state

    override suspend fun update(color: ThemeColor) {
        state.value = color
    }
}
