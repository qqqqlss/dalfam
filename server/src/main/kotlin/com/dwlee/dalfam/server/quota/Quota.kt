package com.dwlee.dalfam.server.quota

/** AI를 부른 계기. 하루 한도를 따로 센다(ADR 0010). */
enum class QuotaKind {
    /** 화면에 들어올 때 앱이 스스로 하는 분석. */
    AUTO,

    /** 사용자가 새로고침을 눌러 하는 분석. 화면에 보이는 "남은 횟수"가 이것이다. */
    MANUAL,
}

/** 한 종류의 하루 한도와 오늘 남은 횟수. */
data class QuotaBalance(val remaining: Int, val limit: Int)

/** 사용자 한 명의 오늘 한도 상태. */
data class QuotaStatus(val auto: QuotaBalance, val manual: QuotaBalance)

/** 오늘 한도를 다 썼다. 앱이 화면을 맞출 수 있게 [quota]를 응답에 싣는다. */
class DailyLimitReachedException(val quota: QuotaStatus) : RuntimeException("하루 한도를 넘었다")
