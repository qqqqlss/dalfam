package com.dwlee.dalfam.login

import androidx.compose.runtime.Composable

/** iOS의 구글·Apple 로그인은 ADR 0018의 6단계에서 만든다. 그때까지 로그인 버튼은 안내만 보여 준다. */
@Composable
actual fun rememberGoogleIdTokenProvider(): GoogleIdTokenProvider =
    GoogleIdTokenProvider { GoogleIdTokenResult.Unsupported }
