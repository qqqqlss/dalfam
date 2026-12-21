package com.dwlee.dalfam.login

import androidx.compose.runtime.Composable

/**
 * 구글 OAuth "웹 애플리케이션" 클라이언트 ID. 앱이 받는 구글 ID 토큰의 수신자(aud)가 이 값이 되고,
 * 서버는 aud가 이 값인 토큰만 받는다(`DALFAM_AUTH_GOOGLE_CLIENT_IDS`, ADR 0018).
 *
 * 비밀값이 아니다. 구글 로그인을 쓰는 앱은 모두 이 값을 앱 안에 넣어 배포한다.
 * Android 앱 자체는 패키지 이름과 서명 인증서(SHA-1)로 구글에 등록해 두면 따로 ID를 넣지 않아도 된다.
 */
internal const val GOOGLE_WEB_CLIENT_ID = "786099835635-gfurkrqu10k4hafjdbnn328aduae4bof.apps.googleusercontent.com"

/** 구글 계정을 골라 ID 토큰을 받은 결과. */
sealed interface GoogleIdTokenResult {
    data class Success(val idToken: String) : GoogleIdTokenResult

    /** 사용자가 계정 선택 창을 닫았다. 오류로 보여 주지 않는다. */
    data object Cancelled : GoogleIdTokenResult

    /** 기기에 고를 구글 계정이 없다. */
    data object NoAccount : GoogleIdTokenResult

    /** 그 밖의 실패(구글 Play 서비스 오류, 등록되지 않은 앱 서명 등). */
    data object Failed : GoogleIdTokenResult

    /** 이 플랫폼은 아직 구글 로그인을 지원하지 않는다(iOS, ADR 0018의 6단계). */
    data object Unsupported : GoogleIdTokenResult
}

/** 구글 계정 선택 창을 띄워 ID 토큰을 받는다. 화면(Activity)이 있어야 해서 Compose에서 만든다. */
fun interface GoogleIdTokenProvider {
    suspend fun request(): GoogleIdTokenResult
}

/** 플랫폼의 구글 로그인. Android는 Credential Manager, iOS는 아직 없다. */
@Composable
expect fun rememberGoogleIdTokenProvider(): GoogleIdTokenProvider
