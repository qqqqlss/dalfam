package com.dwlee.dalfam.data.auth

/** 테스트용. 암호화하지 않고 앞에 표시만 붙인다. 표시가 없으면 풀 수 없는 값으로 본다. */
internal class PlainTextTokenCipher : TokenCipher {
    override fun encrypt(plainText: String): String = "$PREFIX$plainText"

    override fun decrypt(cipherText: String): String? =
        if (cipherText.startsWith(PREFIX)) cipherText.removePrefix(PREFIX) else null

    private companion object {
        const val PREFIX = "plain:"
    }
}
