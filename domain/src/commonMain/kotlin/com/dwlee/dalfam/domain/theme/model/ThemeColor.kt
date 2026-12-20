package com.dwlee.dalfam.domain.theme.model

/**
 * 사용자가 고를 수 있는 앱 테마 색.
 *
 * domain은 "무엇을 골랐는지"만 안다. 실제 색 값은 Compose의 `Color`가 필요하므로 shared의 테마 코드에 둔다(ADR 0006).
 * 설정 화면에는 적힌 순서대로 나온다.
 */
enum class ThemeColor {
    PINK,
    LAVENDER,
    SKY,
    MINT,
    APRICOT,
    ;

    companion object {
        /** 고른 적이 없거나 저장된 값을 읽을 수 없을 때 쓰는 색. */
        val DEFAULT = PINK
    }
}
