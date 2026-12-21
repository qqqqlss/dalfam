package com.dwlee.dalfam.server.auth

/** 구글 ID 토큰이 맞지 않는다. 앱은 구글 로그인을 다시 한다. */
class InvalidIdTokenException : RuntimeException("구글 ID 토큰이 맞지 않는다")

/** 리프레시 토큰이 없거나, 만료됐거나, 이미 쓰였다. 앱은 로그인 화면으로 돌아간다. */
class InvalidRefreshTokenException : RuntimeException("리프레시 토큰이 맞지 않는다")

/** 로그인을 확인할 수 없다(구글 공개키를 받아 오지 못함). 잠시 뒤 다시 시도하면 된다. */
class AuthUnavailableException : RuntimeException("로그인을 확인할 수 없다")
