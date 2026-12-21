package com.dwlee.dalfam.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dwlee.dalfam.common.calendar.MonthCalendar
import com.dwlee.dalfam.common.calendar.buildMonthGrid
import com.dwlee.dalfam.domain.cycle.model.Period
import com.dwlee.dalfam.domain.cycle.model.PeriodCalendar
import com.dwlee.dalfam.theme.DalfamTheme
import dalfam.shared.generated.resources.Res
import dalfam.shared.generated.resources.action_back
import dalfam.shared.generated.resources.history_button_record
import dalfam.shared.generated.resources.history_empty
import dalfam.shared.generated.resources.history_hint
import dalfam.shared.generated.resources.history_ongoing
import dalfam.shared.generated.resources.history_period_range
import dalfam.shared.generated.resources.history_title
import dalfam.shared.generated.resources.ic_arrow_back
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * 지난 기록 화면(조회 전용). ViewModel과 연결하고, 화면 이동 행동은 위([com.dwlee.dalfam.App])로 넘긴다.
 *
 * @param onBack 백스택에서 이 화면을 빼는 일. 백스택은 App이 갖고 있어서 여기서는 람다로만 받는다.
 * @param onOpenCalendar 기록을 바꾸는 "다른 날 기록" 화면으로 가는 일.
 */
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onOpenCalendar: () -> Unit,
    viewModel: HistoryViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    HistoryContent(
        state = state,
        onAction = { action ->
            when (action) {
                HistoryAction.Back -> onBack()
                HistoryAction.OpenCalendar -> onOpenCalendar()
                else -> viewModel.onAction(action)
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
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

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
        val month = state.month
        if (state.isLoading || month == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(Modifier.fillMaxSize().padding(padding)) {
            // 달력도 목록의 첫 항목으로 넣는다. 화면이 작아도 달력과 기록이 함께 스크롤된다.
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth().weight(1f),
                // 위 여백을 두지 않는다. 작은 화면에서도 첫 기록이 조금 보여야 아래에 목록이 있는 줄 안다.
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item(key = "calendar") {
                    // onDayClick을 넘기지 않아 날짜를 누를 수 없다(조회 전용).
                    MonthCalendar(
                        month = month,
                        weeks = state.weeks,
                        canGoToNextMonth = state.canGoToNextMonth,
                        onPreviousMonth = { onAction(HistoryAction.PreviousMonth) },
                        onNextMonth = { onAction(HistoryAction.NextMonth) },
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                item(key = "hint") {
                    Text(
                        stringResource(if (state.periods.isEmpty()) Res.string.history_empty else Res.string.history_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                // key: 목록이 바뀌어도 같은 기록은 같은 항목으로 알아보게 한다(스크롤 위치·애니메이션 유지).
                items(state.periods, key = { it.id }) { period ->
                    PeriodRow(
                        period = period,
                        onClick = {
                            onAction(HistoryAction.PeriodClicked(period))
                            // 아래쪽 기록을 누르면 달력이 화면 밖에 있으므로 맨 위로 올려 보여 준다.
                            scope.launch { listState.animateScrollToItem(0) }
                        },
                    )
                }
            }
            Button(
                onClick = { onAction(HistoryAction.OpenCalendar) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Text(stringResource(Res.string.history_button_record))
            }
        }
    }
}

@Composable
private fun PeriodRow(period: Period, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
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
    val month = YearMonth(2026, 3)
    val calendar = PeriodCalendar(
        today = LocalDate(2026, 3, 3),
        startDates = setOf(LocalDate(2026, 3, 1)),
        periodDays = (1..5).mapTo(mutableSetOf()) { LocalDate(2026, 3, it) },
    )
    DalfamTheme {
        HistoryContent(
            state = HistoryUiState(
                isLoading = false,
                month = month,
                weeks = buildMonthGrid(month, calendar),
                periods = listOf(
                    Period(id = 2, startDate = LocalDate(2026, 3, 1)),
                    Period(id = 1, startDate = LocalDate(2026, 2, 2), endDate = LocalDate(2026, 2, 6)),
                ),
            ),
            onAction = {},
        )
    }
}
