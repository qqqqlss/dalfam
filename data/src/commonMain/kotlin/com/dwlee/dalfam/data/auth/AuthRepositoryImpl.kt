package com.dwlee.dalfam.data.auth

import com.dwlee.dalfam.data.network.forgetCachedTokens
import com.dwlee.dalfam.domain.auth.AuthRepository
import com.dwlee.dalfam.domain.auth.SignInResult
import io.ktor.client.HttpClient
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.serialization.ContentConvertException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.io.IOException
import org.koin.core.annotation.Singleton

@Singleton
internal class AuthRepositoryImpl(
    private val api: AuthApi,
    private val storage: AuthTokenSource,
    private val client: HttpClient,
) : AuthRepository {

    override fun observeSignedIn(): Flow<Boolean> = storage.tokens.map { it != null }

    override suspend fun signInWithGoogle(idToken: String): SignInResult =
        try {
            when (val response = api.loginWithGoogle(idToken)) {
                is LoginResponse.Success -> {
                    storage.save(response.tokens)
                    client.forgetCachedTokens()
                    SignInResult.Success
                }
                LoginResponse.Rejected -> SignInResult.Rejected
                LoginResponse.Unavailable -> SignInResult.Unavailable
            }
        } catch (e: HttpRequestTimeoutException) {
            // 연결은 됐는데 답이 늦다. IOException의 하위 타입이라 먼저 잡는다.
            SignInResult.Unavailable
        } catch (e: IOException) {
            SignInResult.NoConnection
        } catch (e: ContentConvertException) {
            SignInResult.Unavailable
        } catch (e: NoTransformationFoundException) {
            // JSON이 아니다. 공용 와이파이의 로그인 페이지 같은 것이 대신 온 경우.
            SignInResult.Unavailable
        }

    /**
     * 서버에 먼저 알리고 기기의 토큰을 지운다. 순서를 바꾸면, 토큰을 지우는 순간 화면이 로그인 화면으로 바뀌며
     * 이 작업을 부른 화면이 사라져 서버에 알리는 요청이 취소될 수 있다.
     */
    override suspend fun signOut() {
        val tokens = storage.load()
        if (tokens != null) {
            try {
                api.logout(tokens.refreshToken)
            } catch (e: IOException) {
                // 서버에 알리지 못해도 기기에서는 로그아웃한다. 남은 리프레시 토큰은 만료되면 쓸 수 없다.
            }
        }
        storage.clear()
        client.forgetCachedTokens()
    }
}
