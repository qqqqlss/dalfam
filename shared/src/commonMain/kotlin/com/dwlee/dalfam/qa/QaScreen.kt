package com.dwlee.dalfam.qa

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dwlee.dalfam.theme.DalfamTheme
import dalfam.shared.generated.resources.Res
import dalfam.shared.generated.resources.action_back
import dalfam.shared.generated.resources.ic_arrow_back
import dalfam.shared.generated.resources.ic_chevron_right
import dalfam.shared.generated.resources.qa_disclaimer
import dalfam.shared.generated.resources.qa_fertile_window_calculation_answer
import dalfam.shared.generated.resources.qa_fertile_window_calculation_question
import dalfam.shared.generated.resources.qa_irregular_cycle_answer
import dalfam.shared.generated.resources.qa_irregular_cycle_question
import dalfam.shared.generated.resources.qa_outside_fertile_window_answer
import dalfam.shared.generated.resources.qa_outside_fertile_window_question
import dalfam.shared.generated.resources.qa_ovulation_signs_answer
import dalfam.shared.generated.resources.qa_ovulation_signs_question
import dalfam.shared.generated.resources.qa_title
import dalfam.shared.generated.resources.qa_why_fertile_window_answer
import dalfam.shared.generated.resources.qa_why_fertile_window_question
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * 여성 건강 상식 Q&A 화면. ViewModel과 연결하고, 화면 이동 행동은 위([com.dwlee.dalfam.App])로 넘긴다.
 *
 * @param onBack 백스택에서 이 화면을 빼는 일.
 */
@Composable
fun QaScreen(
    onBack: () -> Unit,
    viewModel: QaViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    QaContent(
        state = state,
        onAction = { action ->
            when (action) {
                QaAction.Back -> onBack()
                else -> viewModel.onAction(action)
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QaContent(
    state: QaUiState,
    onAction: (QaAction) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.qa_title)) },
                navigationIcon = {
                    IconButton(onClick = { onAction(QaAction.Back) }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_arrow_back),
                            contentDescription = stringResource(Res.string.action_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(state.topics, key = { it.name }) { topic ->
                QaItem(
                    topic = topic,
                    expanded = topic in state.expanded,
                    onClick = { onAction(QaAction.ToggleTopic(topic)) },
                )
            }
            item(key = "disclaimer") {
                Text(
                    text = stringResource(Res.string.qa_disclaimer),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp, start = 4.dp, end = 4.dp),
                )
            }
        }
    }
}

/**
 * 질문 하나. 누르면 답이 펼쳐지고 다시 누르면 접힌다(아코디언).
 *
 * 펼침 여부는 이 함수가 기억하지 않고 [expanded]로 받는다. 상태는 ViewModel 한 곳에만 있다.
 */
@Composable
private fun QaItem(
    topic: QaTopic,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    // 접힘 → 펼침에 맞춰 화살표를 오른쪽(0도)에서 아래(90도)로 돌린다.
    val arrowRotation by animateFloatAsState(if (expanded) 90f else 0f)

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(topic.questionRes()),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    painter = painterResource(Res.drawable.ic_chevron_right),
                    // 장식용이다. 질문 문구가 이미 읽히므로 화면 읽기 프로그램에는 알리지 않는다.
                    contentDescription = null,
                    modifier = Modifier.rotate(arrowRotation),
                )
            }
            AnimatedVisibility(visible = expanded) {
                Text(
                    text = stringResource(topic.answerRes()),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }
    }
}

private fun QaTopic.questionRes(): StringResource = when (this) {
    QaTopic.FERTILE_WINDOW_CALCULATION -> Res.string.qa_fertile_window_calculation_question
    QaTopic.OVULATION_SIGNS -> Res.string.qa_ovulation_signs_question
    QaTopic.WHY_FERTILE_WINDOW -> Res.string.qa_why_fertile_window_question
    QaTopic.OUTSIDE_FERTILE_WINDOW -> Res.string.qa_outside_fertile_window_question
    QaTopic.IRREGULAR_CYCLE -> Res.string.qa_irregular_cycle_question
}

private fun QaTopic.answerRes(): StringResource = when (this) {
    QaTopic.FERTILE_WINDOW_CALCULATION -> Res.string.qa_fertile_window_calculation_answer
    QaTopic.OVULATION_SIGNS -> Res.string.qa_ovulation_signs_answer
    QaTopic.WHY_FERTILE_WINDOW -> Res.string.qa_why_fertile_window_answer
    QaTopic.OUTSIDE_FERTILE_WINDOW -> Res.string.qa_outside_fertile_window_answer
    QaTopic.IRREGULAR_CYCLE -> Res.string.qa_irregular_cycle_answer
}

@Preview
@Composable
private fun QaContentPreview() {
    DalfamTheme {
        QaContent(
            state = QaUiState(expanded = setOf(QaTopic.FERTILE_WINDOW_CALCULATION)),
            onAction = {},
        )
    }
}
