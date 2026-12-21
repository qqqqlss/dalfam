package com.dwlee.dalfam.login

import app.cash.turbine.test
import com.dwlee.dalfam.InMemoryAuthRepository
import com.dwlee.dalfam.domain.auth.SignInResult
import com.dwlee.dalfam.domain.auth.usecase.ObserveSignedInUseCase
import com.dwlee.dalfam.domain.auth.usecase.SignInWithGoogleUseCase
import com.dwlee.dalfam.domain.auth.usecase.SignOutUseCase
import com.dwlee.dalfam.domain.theme.usecase.ObserveThemeColorUseCase
import com.dwlee.dalfam.InMemoryThemeColorRepository
import com.dwlee.dalfam.settings.SettingsAction
import com.dwlee.dalfam.settings.SettingsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val repository = InMemoryAuthRepository()

    // viewModelScope는 만들 때의 Main을 잡는다. setMain(@BeforeTest) 뒤에 만들어지도록 lazy로 둔다.
    private val viewModel by lazy { LoginViewModel(SignInWithGoogleUseCase(repository)) }
    private val sessionViewModel by lazy { AppSessionViewModel(ObserveSignedInUseCase(repository)) }

    @Test
    fun 계정_선택_창을_띄우면_진행_중이고_이전_오류는_지운다() {
        viewModel.onAction(LoginAction.GoogleSignInFinished(GoogleIdTokenResult.NoAccount))
        viewModel.onAction(LoginAction.GoogleSignInStarted)

        assertEquals(LoginUiState(isSigningIn = true, error = null), viewModel.uiState.value)
    }

    @Test
    fun 구글_토큰을_받으면_서버에_로그인하고_앱이_로그인_상태가_된다() = runTest {
        sessionViewModel.uiState.test {
            assertEquals(AppSessionUiState(isSignedIn = false), expectMostRecentItem())

            viewModel.onAction(LoginAction.GoogleSignInStarted)
            viewModel.onAction(LoginAction.GoogleSignInFinished(GoogleIdTokenResult.Success("id-token")))

            assertEquals(AppSessionUiState(isSignedIn = true), expectMostRecentItem())
        }
        assertEquals(listOf("id-token"), repository.receivedIdTokens)
        assertEquals(LoginUiState(), viewModel.uiState.value)
    }

    @Test
    fun 계정_선택을_취소하면_오류_없이_처음으로_돌아간다() {
        viewModel.onAction(LoginAction.GoogleSignInStarted)
        viewModel.onAction(LoginAction.GoogleSignInFinished(GoogleIdTokenResult.Cancelled))

        assertEquals(LoginUiState(), viewModel.uiState.value)
        assertTrue(repository.receivedIdTokens.isEmpty())
    }

    @Test
    fun 구글_계정을_받지_못한_이유를_보여_준다() {
        val cases = mapOf(
            GoogleIdTokenResult.NoAccount to LoginError.NO_ACCOUNT,
            GoogleIdTokenResult.Failed to LoginError.GOOGLE_FAILED,
            GoogleIdTokenResult.Unsupported to LoginError.UNSUPPORTED,
        )
        cases.forEach { (result, error) ->
            viewModel.onAction(LoginAction.GoogleSignInStarted)
            viewModel.onAction(LoginAction.GoogleSignInFinished(result))

            assertEquals(LoginUiState(isSigningIn = false, error = error), viewModel.uiState.value)
        }
    }

    @Test
    fun 서버_로그인에_실패한_이유를_보여_준다() {
        val cases = mapOf(
            SignInResult.Rejected to LoginError.REJECTED,
            SignInResult.NoConnection to LoginError.NO_CONNECTION,
            SignInResult.Unavailable to LoginError.UNAVAILABLE,
        )
        cases.forEach { (result, error) ->
            repository.signInResult = result
            viewModel.onAction(LoginAction.GoogleSignInStarted)
            viewModel.onAction(LoginAction.GoogleSignInFinished(GoogleIdTokenResult.Success("id-token")))

            assertEquals(LoginUiState(isSigningIn = false, error = error), viewModel.uiState.value)
        }
        assertEquals(false, repository.signedIn.value)
    }

    @Test
    fun 설정에서_로그아웃하면_앱이_로그인_화면으로_돌아간다() = runTest {
        repository.signedIn.value = true
        val settingsViewModel = SettingsViewModel(
            ObserveThemeColorUseCase(InMemoryThemeColorRepository()),
            SignOutUseCase(repository),
        )

        sessionViewModel.uiState.test {
            assertEquals(AppSessionUiState(isSignedIn = true), expectMostRecentItem())

            settingsViewModel.onAction(SettingsAction.SignOut)

            assertEquals(AppSessionUiState(isSignedIn = false), expectMostRecentItem())
        }
    }
}
