package com.dwlee.dalfam.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dwlee.dalfam.theme.DalfamTheme
import dalfam.shared.generated.resources.Res
import dalfam.shared.generated.resources.login_title
import dalfam.shared.generated.resources.login_button_google
import dalfam.shared.generated.resources.login_error_google
import dalfam.shared.generated.resources.login_error_no_account
import dalfam.shared.generated.resources.login_error_no_connection
import dalfam.shared.generated.resources.login_error_rejected
import dalfam.shared.generated.resources.login_error_unavailable
import dalfam.shared.generated.resources.login_error_unsupported
import dalfam.shared.generated.resources.login_message
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * 로그인 화면(ADR 0018). 로그인하지 않았으면 앱을 열자마자 이 화면이 나온다.
 *
 * 구글 계정 선택 창은 화면(Activity)이 있어야 띄울 수 있어서 ViewModel이 아니라 여기서 띄우고, 결과만 넘긴다.
 */
@Composable
fun LoginScreen(viewModel: LoginViewModel = koinViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val googleIdTokenProvider = rememberGoogleIdTokenProvider()
    val scope = rememberCoroutineScope()

    LoginContent(
        state = state,
        onAction = { action ->
            when (action) {
                LoginAction.SignInWithGoogle -> scope.launch {
                    viewModel.onAction(LoginAction.GoogleSignInStarted)
                    val result = try {
                        googleIdTokenProvider.request()
                    } catch (e: CancellationException) {
                        // 화면이 사라지며(회전 등) 창이 닫혔다. 진행 표시가 남지 않게 알리고 취소는 그대로 전한다.
                        viewModel.onAction(LoginAction.GoogleSignInFinished(GoogleIdTokenResult.Cancelled))
                        throw e
                    }
                    viewModel.onAction(LoginAction.GoogleSignInFinished(result))
                }
                else -> viewModel.onAction(action)
            }
        },
    )
}

@Composable
fun LoginContent(
    state: LoginUiState,
    onAction: (LoginAction) -> Unit,
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                stringResource(Res.string.login_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(Res.string.login_message),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(32.dp))
            Button(
                onClick = { onAction(LoginAction.SignInWithGoogle) },
                enabled = !state.isSigningIn,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (state.isSigningIn) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(Res.string.login_button_google))
                }
            }
            state.error?.let { error ->
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(error.messageRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                    // 화면 낭독기가 오류가 나타나면 바로 읽어 준다.
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        }
    }
}

private fun LoginError.messageRes(): StringResource = when (this) {
    LoginError.NO_ACCOUNT -> Res.string.login_error_no_account
    LoginError.GOOGLE_FAILED -> Res.string.login_error_google
    LoginError.UNSUPPORTED -> Res.string.login_error_unsupported
    LoginError.REJECTED -> Res.string.login_error_rejected
    LoginError.NO_CONNECTION -> Res.string.login_error_no_connection
    LoginError.UNAVAILABLE -> Res.string.login_error_unavailable
}

@Preview
@Composable
private fun LoginContentPreview() {
    DalfamTheme {
        LoginContent(state = LoginUiState(error = LoginError.NO_CONNECTION), onAction = {})
    }
}
