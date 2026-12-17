package com.dwlee.dalfam.domain.theme.usecase

import com.dwlee.dalfam.domain.theme.ThemeColorRepository
import com.dwlee.dalfam.domain.theme.model.ThemeColor
import kotlinx.coroutines.flow.Flow

/** 고른 테마 색을 지켜본다. ViewModel이 Repository를 직접 쓰지 않도록 둔 단순 조회 UseCase(ADR 0006). */
class ObserveThemeColorUseCase(
    private val repository: ThemeColorRepository,
) {
    operator fun invoke(): Flow<ThemeColor> = repository.observe()
}
