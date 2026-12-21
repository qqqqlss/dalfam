package com.dwlee.dalfam.data.auth

/**
 * iOS는 아직 로그인을 지원하지 않는다(구글·Apple 로그인은 ADR 0018의 6단계). 그래서 토큰을 저장할 일이 없다.
 * 6단계에서 키체인을 쓰는 구현으로 바꾼다.
 */
internal class UnsupportedTokenCipher : TokenCipher {

    override fun encrypt(plainText: String): String =
        throw UnsupportedOperationException("iOS 토큰 저장은 ADR 0018의 6단계에서 만든다")

    override fun decrypt(cipherText: String): String? = null
}
