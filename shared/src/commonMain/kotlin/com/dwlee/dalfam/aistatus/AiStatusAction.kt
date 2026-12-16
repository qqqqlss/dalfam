package com.dwlee.dalfam.aistatus

/** "AI 상태 요약" 화면에서 할 수 있는 행동. */
sealed interface AiStatusAction {
    /** 동의 화면의 "동의하고 시작하기". 동의하면 바로 첫 분석을 요청한다. */
    data object Agree : AiStatusAction

    /** 동의 철회. 받아 둔 답도 지우고 동의 화면으로 돌아간다. */
    data object WithdrawConsent : AiStatusAction

    /** 새로고침 버튼. 횟수가 줄어드는 일이라 바로 보내지 않고 확인 창을 띄운다. */
    data object RefreshClick : AiStatusAction

    data object RefreshConfirm : AiStatusAction

    data object RefreshDismiss : AiStatusAction

    /** 실패한 요청을 다시 보낸다. 서버가 실패한 횟수는 돌려주므로 확인 창 없이 보낸다. */
    data object Retry : AiStatusAction

    /** 화면 이동이라 [AiStatusScreen]이 가로챈다. 동의하지 않을 때도 이것을 쓴다. */
    data object Back : AiStatusAction
}
