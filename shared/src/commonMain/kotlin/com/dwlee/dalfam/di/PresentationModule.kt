package com.dwlee.dalfam.di

import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

/**
 * 화면(ViewModel) 등록.
 *
 * ViewModel 클래스에는 `@KoinViewModel`을 직접 붙이고(예: `HomeViewModel`),
 * 여기서는 그 패키지를 훑기만 한다. 같은 패키지 안에 ViewModel이 늘면 이 파일은 그대로다.
 * 새 기능 패키지(예: `history`)를 만들 때만 아래 목록에 한 줄 추가한다.
 * (DSL에서는 화면마다 `viewModel { ... }` 줄을 추가해야 했다.)
 */
@Module
@ComponentScan(
    "com.dwlee.dalfam.home",
    "com.dwlee.dalfam.history",
    "com.dwlee.dalfam.calendar",
    "com.dwlee.dalfam.qa",
    "com.dwlee.dalfam.cyclesettings",
    "com.dwlee.dalfam.remindersettings",
    "com.dwlee.dalfam.aistatus",
    "com.dwlee.dalfam.theme",
    "com.dwlee.dalfam.settings",
    "com.dwlee.dalfam.themesettings",
    "com.dwlee.dalfam.login",
)
class PresentationModule
