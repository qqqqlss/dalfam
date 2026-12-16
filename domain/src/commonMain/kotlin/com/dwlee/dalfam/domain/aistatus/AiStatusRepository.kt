package com.dwlee.dalfam.domain.aistatus

import com.dwlee.dalfam.domain.aistatus.model.AiQuota
import com.dwlee.dalfam.domain.aistatus.model.AiRequestKind
import com.dwlee.dalfam.domain.aistatus.model.AiStatusReport
import com.dwlee.dalfam.domain.aistatus.model.CycleSnapshot
import com.dwlee.dalfam.domain.aistatus.model.SavedAiStatus
import kotlinx.coroutines.flow.Flow

/** AI 상태 요약을 서버에서 받아 오고, 받은 답을 기기에 보관한다. */
interface AiStatusRepository {
    /**
     * [snapshot]을 서버로 보내 답을 받는다. **건강 정보가 기기 밖으로 나가는 유일한 곳이다.**
     * 동의 확인은 여기서 하지 않는다. 반드시 `RequestAiStatusUseCase`를 거쳐 부른다.
     */
    suspend fun request(kind: AiRequestKind, snapshot: CycleSnapshot): AiStatusResponse

    /** 마지막으로 받은 답. 없으면 null. */
    fun observeSaved(): Flow<SavedAiStatus?>

    suspend fun save(status: SavedAiStatus)

    /** 마지막으로 서버가 알려 준 횟수. 받은 적이 없으면 null. */
    fun observeQuota(): Flow<AiQuota?>

    suspend fun saveQuota(quota: AiQuota)

    /** 저장해 둔 답과 횟수를 지운다. */
    suspend fun clear()
}

/** 서버의 답. 실패도 화면이 다뤄야 하는 정상 흐름이라 예외 대신 타입으로 돌려준다. */
sealed interface AiStatusResponse {
    data class Success(val report: AiStatusReport, val quota: AiQuota) : AiStatusResponse

    /** 오늘 쓸 수 있는 횟수를 다 썼다. */
    data class LimitReached(val quota: AiQuota) : AiStatusResponse

    /** 서버에 닿지 못했다. */
    data object NoConnection : AiStatusResponse

    /** 서버가 답을 주지 못했다. 잠시 뒤 다시 하면 될 수 있다. */
    data object Unavailable : AiStatusResponse
}
