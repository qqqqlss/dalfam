package com.dwlee.dalfam.aistatus

import com.dwlee.dalfam.domain.aistatus.model.AiQuota
import com.dwlee.dalfam.domain.aistatus.model.AiStatusReport

/**
 * "AI 상태 요약" 화면 상태.
 *
 * @property isRequesting 서버의 답을 기다리는 중. 보통 10초 안팎 걸린다.
 * @property failure 마지막 요청이 실패한 까닭. 다시 요청하면 지운다.
 * @property isRefreshConfirmVisible "횟수가 줄어요" 확인 창을 띄웠는지.
 */
data class AiStatusUiState(
    val content: AiStatusContent = AiStatusContent.Loading,
    val isRequesting: Boolean = false,
    val failure: AiStatusFailure? = null,
    val isRefreshConfirmVisible: Boolean = false,
)

sealed interface AiStatusContent {
    /** 저장된 값을 읽는 중. 서버를 기다리는 것과 다르다. */
    data object Loading : AiStatusContent

    data object ConsentRequired : AiStatusContent

    data object NoRecords : AiStatusContent

    /**
     * @property report 마지막으로 받은 답. 아직 없으면 null.
     * @property isOutdated [report]를 받은 뒤 날이나 기록이 바뀌었다.
     * @property quota 오늘 남은 새로고침 횟수. 오늘 서버에서 받은 적이 없으면 null.
     */
    data class Status(
        val report: AiStatusReport?,
        val isOutdated: Boolean,
        val quota: AiQuota?,
    ) : AiStatusContent {
        /** 남은 횟수를 모르면 누를 수 있게 둔다. 판정은 서버가 한다. */
        val hasRefreshLeft: Boolean get() = quota?.remaining != 0
    }
}

enum class AiStatusFailure {
    NO_CONNECTION,
    UNAVAILABLE,

    /** 자동 분석을 오늘 치 다 썼다. 새로고침 횟수가 남아 있으면 그것으로 볼 수 있다. */
    AUTO_LIMIT_REACHED,
}
