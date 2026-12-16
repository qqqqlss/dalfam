package com.dwlee.dalfam.data.aistatus

import com.dwlee.dalfam.data.network.ServerUrl
import com.dwlee.dalfam.domain.aistatus.AiStatusResponse
import com.dwlee.dalfam.domain.aistatus.model.AiRequestKind
import com.dwlee.dalfam.domain.aistatus.model.CycleSnapshot
import io.ktor.client.HttpClient
import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.ContentConvertException
import kotlinx.io.IOException
import org.koin.core.annotation.Singleton

/**
 * 달팸 서버의 `/ai/status`.
 *
 * 예외는 종류를 정해 잡는다. `Exception`을 통째로 잡으면 코루틴 취소(`CancellationException`)까지 삼킨다(ADR 0007).
 * 예외 메시지에는 주고받은 내용이 들어 있을 수 있어 로그에 남기지 않는다.
 */
@Singleton
internal class AiStatusApi(
    private val client: HttpClient,
    private val serverUrl: ServerUrl,
) {
    suspend fun analyze(installId: String, kind: AiRequestKind, snapshot: CycleSnapshot): AiStatusResponse =
        try {
            val response = client.post("${serverUrl.value}/ai/status") {
                contentType(ContentType.Application.Json)
                setBody(StatusRequestDto(installId = installId, kind = kind.toDto(), snapshot = snapshot.toDto()))
            }
            when (response.status) {
                HttpStatusCode.OK -> {
                    val body = response.body<StatusResponseDto>()
                    AiStatusResponse.Success(report = body.toReport(), quota = body.quota.toDomain(snapshot.today))
                }
                HttpStatusCode.TooManyRequests ->
                    AiStatusResponse.LimitReached(response.body<LimitReachedDto>().quota.toDomain(snapshot.today))
                else -> AiStatusResponse.Unavailable
            }
        } catch (e: HttpRequestTimeoutException) {
            // 연결은 됐는데 답이 늦다. IOException의 하위 타입이라 먼저 잡는다.
            AiStatusResponse.Unavailable
        } catch (e: IOException) {
            AiStatusResponse.NoConnection
        } catch (e: ContentConvertException) {
            // JSON이 약속한 모양이 아니다.
            AiStatusResponse.Unavailable
        } catch (e: NoTransformationFoundException) {
            // JSON이 아니다. 공용 와이파이의 로그인 페이지 같은 것이 대신 온 경우.
            AiStatusResponse.Unavailable
        }
}
