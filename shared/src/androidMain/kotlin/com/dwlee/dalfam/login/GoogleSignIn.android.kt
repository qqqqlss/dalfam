package com.dwlee.dalfam.login

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

/** Compose의 Context는 Activity다. 계정 선택 창(바텀시트)을 그 위에 띄운다. */
@Composable
actual fun rememberGoogleIdTokenProvider(): GoogleIdTokenProvider {
    val context = LocalContext.current
    return remember(context) { CredentialManagerGoogleIdTokenProvider(context) }
}

/**
 * Credential Manager로 구글 ID 토큰을 받는다. 예전의 GoogleSignInClient(play-services-auth)는 지원이 끝나 이것으로 바뀌었다.
 *
 * "Google로 로그인" 버튼을 눌렀을 때의 흐름이라 [GetSignInWithGoogleOption]을 쓴다. 기기의 구글 계정을 모두 보여 주고
 * 계정 추가도 할 수 있다. (앱을 열자마자 조용히 띄우는 방식은 `GetGoogleIdOption`이다.)
 *
 * 받은 토큰 값과 계정 정보는 로그에 남기지 않는다.
 */
private class CredentialManagerGoogleIdTokenProvider(
    private val context: Context,
) : GoogleIdTokenProvider {

    override suspend fun request(): GoogleIdTokenResult {
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(serverClientId = GOOGLE_WEB_CLIENT_ID).build())
            .build()
        return try {
            val credential = CredentialManager.create(context).getCredential(context, request).credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                GoogleIdTokenResult.Success(GoogleIdTokenCredential.createFrom(credential.data).idToken)
            } else {
                GoogleIdTokenResult.Failed
            }
        } catch (e: GetCredentialCancellationException) {
            GoogleIdTokenResult.Cancelled
        } catch (e: NoCredentialException) {
            GoogleIdTokenResult.NoAccount
        } catch (e: GetCredentialException) {
            GoogleIdTokenResult.Failed
        } catch (e: GoogleIdTokenParsingException) {
            GoogleIdTokenResult.Failed
        }
    }
}
