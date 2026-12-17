package com.dwlee.dalfam.domain.theme.usecase

import com.dwlee.dalfam.domain.theme.FakeThemeColorRepository
import com.dwlee.dalfam.domain.theme.model.ThemeColor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeColorUseCasesTest {
    private val repository = FakeThemeColorRepository()
    private val observe = ObserveThemeColorUseCase(repository)
    private val update = UpdateThemeColorUseCase(repository)

    @Test
    fun 기본_색은_분홍이다() {
        assertEquals(ThemeColor.PINK, ThemeColor.DEFAULT)
    }

    @Test
    fun 저장한_색을_지켜보는_쪽에서_받는다() = runTest {
        update(ThemeColor.APRICOT)

        assertEquals(ThemeColor.APRICOT, observe().first())
    }
}
