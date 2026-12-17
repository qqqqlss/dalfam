package com.dwlee.dalfam.theme

import com.dwlee.dalfam.domain.theme.model.ThemeColor
import dalfam.shared.generated.resources.Res
import dalfam.shared.generated.resources.theme_color_apricot
import dalfam.shared.generated.resources.theme_color_lavender
import dalfam.shared.generated.resources.theme_color_mint
import dalfam.shared.generated.resources.theme_color_pink
import dalfam.shared.generated.resources.theme_color_sky
import org.jetbrains.compose.resources.StringResource

/** 화면에 보이고 화면 낭독기가 읽는 색 이름. */
internal fun ThemeColor.labelRes(): StringResource = when (this) {
    ThemeColor.PINK -> Res.string.theme_color_pink
    ThemeColor.LAVENDER -> Res.string.theme_color_lavender
    ThemeColor.SKY -> Res.string.theme_color_sky
    ThemeColor.MINT -> Res.string.theme_color_mint
    ThemeColor.APRICOT -> Res.string.theme_color_apricot
}
