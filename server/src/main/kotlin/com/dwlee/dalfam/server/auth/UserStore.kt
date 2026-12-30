package com.dwlee.dalfam.server.auth

import java.time.Instant
import java.util.UUID

/** 로그인에 쓴 외부 계정의 제공사. iOS 출시 전에 APPLE을 더한다(ADR 0018). */
enum class IdentityProvider { GOOGLE }

/** 달팸 사용자. 이름·이메일은 두지 않는다. 한도와 기록은 [id]로 묶는다. */
data class User(val id: UUID, val createdAt: Instant)

/** @property created 이번에 새로 만든 사용자인지 */
data class UserLookup(val user: User, val created: Boolean)

/** 사용자 저장소. 구현은 [JpaUserStore]. */
interface UserStore {

    /** 외부 계정([provider], [subject])에 이어진 사용자를 찾고, 없으면 만든다. 동시에 와도 한 명만 만든다. */
    fun findOrCreate(provider: IdentityProvider, subject: String): UserLookup
}
