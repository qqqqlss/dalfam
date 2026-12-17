package com.dwlee.dalfam.domain.theme.usecase

import com.dwlee.dalfam.domain.theme.ThemeColorRepository
import com.dwlee.dalfam.domain.theme.model.ThemeColor

/** 고른 테마 색을 저장한다. 저장하면 [ObserveThemeColorUseCase]가 새 값을 흘려보내 앱 전체 색이 바뀐다. */
class UpdateThemeColorUseCase(
    private val repository: ThemeColorRepository,
) {
    suspend operator fun invoke(color: ThemeColor) = repository.update(color)
}
