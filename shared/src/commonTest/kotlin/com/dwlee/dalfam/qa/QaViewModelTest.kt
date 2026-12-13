package com.dwlee.dalfam.qa

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 펼침·접힘은 코루틴 없이 바로 상태를 바꾸므로 `runTest`·Turbine 없이 `uiState.value`만 본다.
 * `viewModelScope`를 쓰지 않아서 `Dispatchers.setMain`도 필요 없다.
 */
class QaViewModelTest {

    @Test
    fun 처음에는_모든_질문이_접혀_있다() {
        val viewModel = QaViewModel()

        val state = viewModel.uiState.value
        assertEquals(QaTopic.entries, state.topics)
        assertTrue(state.expanded.isEmpty())
    }

    @Test
    fun 질문을_누르면_펼쳐진다() {
        val viewModel = QaViewModel()

        viewModel.onAction(QaAction.ToggleTopic(QaTopic.OVULATION_SIGNS))

        assertEquals(setOf(QaTopic.OVULATION_SIGNS), viewModel.uiState.value.expanded)
    }

    @Test
    fun 펼친_질문을_다시_누르면_접힌다() {
        val viewModel = QaViewModel()

        viewModel.onAction(QaAction.ToggleTopic(QaTopic.OVULATION_SIGNS))
        viewModel.onAction(QaAction.ToggleTopic(QaTopic.OVULATION_SIGNS))

        assertTrue(viewModel.uiState.value.expanded.isEmpty())
    }

    @Test
    fun 여러_질문을_함께_펼칠_수_있고_하나를_접어도_나머지는_그대로다() {
        val viewModel = QaViewModel()

        viewModel.onAction(QaAction.ToggleTopic(QaTopic.FERTILE_WINDOW_CALCULATION))
        viewModel.onAction(QaAction.ToggleTopic(QaTopic.IRREGULAR_CYCLE))
        viewModel.onAction(QaAction.ToggleTopic(QaTopic.FERTILE_WINDOW_CALCULATION))

        assertEquals(setOf(QaTopic.IRREGULAR_CYCLE), viewModel.uiState.value.expanded)
    }

    @Test
    fun 뒤로가기는_상태를_바꾸지_않는다() {
        val viewModel = QaViewModel()
        viewModel.onAction(QaAction.ToggleTopic(QaTopic.WHY_FERTILE_WINDOW))
        val before = viewModel.uiState.value

        viewModel.onAction(QaAction.Back)

        assertEquals(before, viewModel.uiState.value)
    }
}
