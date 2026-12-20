package com.dwlee.dalfam.navigation

/**
 * 백스택을 바꾸는 일은 "지금 맨 위에 있는 화면이 시킨 것"일 때만 한다.
 *
 * 버튼을 빠르게 두 번 누르면 첫 번째 탭으로 화면이 바뀐 뒤에도 두 번째 탭이 같은 콜백을 부른다
 * (화면 전환 애니메이션 동안 이전 화면이 아직 터치를 받는다). 그대로 `removeLastOrNull()`을
 * 두 번 부르면 이전 화면까지 빠지고, 시작 화면에서 그러면 백스택이 비어
 * `NavDisplay backstack cannot be empty`로 앱이 죽는다.
 *
 * 그래서 각 화면은 자기 키를 넘기고, 그 키가 맨 위일 때만 백스택을 바꾼다.
 * 두 번째 탭은 이미 맨 위가 아니므로 무시된다. 같은 화면이 두 번 쌓이는 것도 같은 방법으로 막는다.
 */

/**
 * [key]가 맨 위에 있을 때만 뺀다. 시작 화면(마지막 하나)은 빼지 않는다.
 *
 * @return 뺐으면 true.
 */
fun <T : Any> MutableList<T>.popIfTop(key: T): Boolean {
    if (size <= 1 || last() != key) return false
    // removeLast()는 JVM 21의 List.removeLast()와 겹쳐 낮은 Android 버전에서 죽을 수 있어 쓰지 않는다.
    removeAt(lastIndex)
    return true
}

/**
 * [from]이 맨 위에 있을 때만 [to]를 쌓는다.
 *
 * @return 쌓았으면 true.
 */
fun <T : Any> MutableList<T>.pushIfTop(from: T, to: T): Boolean {
    if (lastOrNull() != from) return false
    add(to)
    return true
}
