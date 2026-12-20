package com.dwlee.dalfam.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dwlee.dalfam.common.calendar.MonthCalendar
import com.dwlee.dalfam.common.calendar.buildMonthGrid
import com.dwlee.dalfam.domain.cycle.model.PeriodCalendar
import com.dwlee.dalfam.theme.DalfamTheme
import dalfam.shared.generated.resources.Res
import dalfam.shared.generated.resources.action_back
import dalfam.shared.generated.resources.calendar_hint
import dalfam.shared.generated.resources.calendar_title
import dalfam.shared.generated.resources.ic_arrow_back
import dalfam.shared.generated.resources.message_already_ongoing
import dalfam.shared.generated.resources.message_future_date
import dalfam.shared.generated.resources.message_overlaps
import dalfam.shared.generated.resources.message_period_removed
import dalfam.shared.generated.resources.message_period_started
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * 다른 날 기록(달력) 화면. ViewModel과 연결하고, 화면 이동 행동은 위([com.dwlee.dalfam.App])로 넘긴다.
 *
 * @param onBack 백스택에서 이 화면을 빼는 일.
 */
@Composable
fun CalendarScreen(
    onBack: () -> Unit,
    viewModel: CalendarViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    CalendarContent(
        state = state,
        onAction = { action ->
            when (action) {
                CalendarAction.Back -> onBack()
                else -> viewModel.onAction(action)
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarContent(
    state: CalendarUiState,
    onAction: (CalendarAction) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        // 날짜를 연달아 누르면 앞 안내를 바로 치우고 새 안내를 보여 준다.
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarHostState.showSnackbar(getString(message.textRes()))
        onAction(CalendarAction.MessageShown)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.calendar_title)) },
                navigationIcon = {
                    IconButton(onClick = { onAction(CalendarAction.Back) }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_arrow_back),
                            contentDescription = stringResource(Res.string.action_back),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { padding ->
        val month = state.month
        if (state.isLoading || month == null) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        // 6주짜리 달에 범례까지 더하면 작은 화면에서 넘칠 수 있어 세로 스크롤을 둔다.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                stringResource(Res.string.calendar_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            MonthCalendar(
                month = month,
                weeks = state.weeks,
                canGoToNextMonth = state.canGoToNextMonth,
                onPreviousMonth = { onAction(CalendarAction.PreviousMonth) },
                onNextMonth = { onAction(CalendarAction.NextMonth) },
                onDayClick = { date -> onAction(CalendarAction.DayClicked(date)) },
            )
        }
    }
}

private fun CalendarMessage.textRes(): StringResource = when (this) {
    CalendarMessage.PERIOD_STARTED -> Res.string.message_period_started
    CalendarMessage.PERIOD_REMOVED -> Res.string.message_period_removed
    CalendarMessage.ALREADY_ONGOING -> Res.string.message_already_ongoing
    CalendarMessage.OVERLAPS -> Res.string.message_overlaps
    CalendarMessage.FUTURE_DATE -> Res.string.message_future_date
}

@Preview
@Composable
private fun CalendarContentPreview() {
    val today = LocalDate(2026, 12, 12)
    val calendar = PeriodCalendar(
        today = today,
        startDates = setOf(LocalDate(2026, 12, 3)),
        periodDays = (3..7).mapTo(mutableSetOf()) { LocalDate(2026, 12, it) },
        predictedPeriodDays = setOf(LocalDate(2026, 12, 31)),
        fertileDays = (10..20).mapTo(mutableSetOf()) { LocalDate(2026, 12, it) },
        ovulationDays = (15..19).mapTo(mutableSetOf()) { LocalDate(2026, 12, it) },
    )
    val month = YearMonth(2026, 12)
    DalfamTheme {
        CalendarContent(
            state = CalendarUiState(
                isLoading = false,
                month = month,
                weeks = buildMonthGrid(month, calendar),
            ),
            onAction = {},
        )
    }
}
