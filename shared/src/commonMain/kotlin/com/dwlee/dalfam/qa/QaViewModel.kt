package com.dwlee.dalfam.qa

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.koin.core.annotation.KoinViewModel

/**
 * 여성 건강 상식 Q&A 화면의 상태. 어떤 질문이 펼쳐져 있는지만 들고 있다.
 *
 * **주입받는 것이 없다.** ADR 0006의 "ViewModel은 UseCase만 주입받는다"는 "데이터는 UseCase를 거쳐서만
 * 가져온다(Repository를 직접 쓰지 않는다)"는 뜻이다. 이 화면의 글은 앱에 들어 있는 고정 문구(문자열 리소스)라
 * 가져올 데이터가 없고, 펼침 여부는 순수한 화면 상태다. 질문 목록을 돌려주기만 하는 UseCase를 만들면
 * `domain`이 화면 문구의 목록을 알게 되어 오히려 계층이 섞인다. 글을 서버나 DB에서 받게 되면 그때
 * `ObserveHealthArticlesUseCase` 같은 UseCase를 만들어 주입한다.
 *
 * 비동기 작업이 없어서 `viewModelScope`도 쓰지 않는다. 행동이 오면 바로 상태를 바꾼다.
 */
@KoinViewModel
class QaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(QaUiState())
    val uiState: StateFlow<QaUiState> = _uiState.asStateFlow()

    fun onAction(action: QaAction) {
        when (action) {
            is QaAction.ToggleTopic -> _uiState.update { state ->
                val expanded = if (action.topic in state.expanded) {
                    state.expanded - action.topic
                } else {
                    state.expanded + action.topic
                }
                state.copy(expanded = expanded)
            }
            // 화면 이동은 QaScreen이 가로채므로 여기까지 오지 않는다.
            QaAction.Back -> Unit
        }
    }
}
