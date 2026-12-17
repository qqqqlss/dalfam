package com.dwlee.dalfam.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dwlee.dalfam.domain.cycle.model.Period
import com.dwlee.dalfam.theme.DalfamTheme
import dalfam.shared.generated.resources.Res
import dalfam.shared.generated.resources.action_back
import dalfam.shared.generated.resources.history_empty
import dalfam.shared.generated.resources.history_ongoing
import dalfam.shared.generated.resources.history_period_range
import dalfam.shared.generated.resources.history_title
import dalfam.shared.generated.resources.ic_arrow_back
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * 기록 목록 화면. ViewModel과 연결하고, 화면 이동 행동은 위([com.dwlee.dalfam.App])로 넘긴다.
 *
 * @param onBack 백스택에서 이 화면을 빼는 일. 백스택은 App이 갖고 있어서 여기서는 람다로만 받는다.
 */
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    viewModel: HistoryViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HistoryContent(
        state = state,
        onAction = { action ->
            when (action) {
                HistoryAction.Back -> onBack()
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryContent(
    state: HistoryUiState,
    onAction: (HistoryAction) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.history_title)) },
                navigationIcon = {
                    IconButton(onClick = { onAction(HistoryAction.Back) }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_arrow_back),
                            contentDescription = stringResource(Res.string.action_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            state.periods.isEmpty() -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text(stringResource(Res.string.history_empty))
            }

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // key: 목록이 바뀌어도 같은 기록은 같은 항목으로 알아보게 한다(스크롤 위치·애니메이션 유지).
                items(state.periods, key = { it.id }) { period ->
                    PeriodRow(period)
                }
            }
        }
    }
}

@Composable
private fun PeriodRow(period: Period) {
    Card(modifier = Modifier.fillMaxWidth()) {
        val end = period.endDate?.toString() ?: stringResource(Res.string.history_ongoing)
        Text(
            text = stringResource(Res.string.history_period_range, period.startDate.toString(), end),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview
@Composable
private fun HistoryContentPreview() {
    DalfamTheme {
        HistoryContent(
            state = HistoryUiState(
                isLoading = false,
                periods = listOf(
                    Period(id = 2, startDate = LocalDate(2026, 3, 1)),
                    Period(id = 1, startDate = LocalDate(2026, 2, 2), endDate = LocalDate(2026, 2, 6)),
                ),
            ),
            onAction = {},
        )
    }
}
