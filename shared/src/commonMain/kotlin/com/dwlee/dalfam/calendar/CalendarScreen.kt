package com.dwlee.dalfam.calendar

import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dwlee.dalfam.domain.cycle.model.PeriodCalendar
import dalfam.shared.generated.resources.Res
import dalfam.shared.generated.resources.action_back
import dalfam.shared.generated.resources.calendar_hint
import dalfam.shared.generated.resources.calendar_month_title
import dalfam.shared.generated.resources.calendar_months
import dalfam.shared.generated.resources.calendar_next_month
import dalfam.shared.generated.resources.calendar_previous_month
import dalfam.shared.generated.resources.calendar_title
import dalfam.shared.generated.resources.calendar_weekdays
import dalfam.shared.generated.resources.ic_arrow_back
import dalfam.shared.generated.resources.ic_chevron_left
import dalfam.shared.generated.resources.ic_chevron_right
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
import org.jetbrains.compose.resources.stringArrayResource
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

        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                stringResource(Res.string.calendar_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            MonthHeader(month = month, canGoToNextMonth = state.canGoToNextMonth, onAction = onAction)
            WeekdayRow()
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                state.weeks.forEach { week ->
                    Row {
                        week.forEach { day ->
                            Box(modifier = Modifier.weight(1f).aspectRatio(1f), contentAlignment = Alignment.Center) {
                                if (day != null) {
                                    DayCell(day = day, onClick = { onAction(CalendarAction.DayClicked(day.date)) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthHeader(
    month: YearMonth,
    canGoToNextMonth: Boolean,
    onAction: (CalendarAction) -> Unit,
) {
    val monthNames = stringArrayResource(Res.array.calendar_months)
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onAction(CalendarAction.PreviousMonth) }) {
            Icon(
                painter = painterResource(Res.drawable.ic_chevron_left),
                contentDescription = stringResource(Res.string.calendar_previous_month),
            )
        }
        Text(
            // Month는 JANUARY부터 0, 1, 2… 순서라 배열 순서와 같다.
            stringResource(Res.string.calendar_month_title, monthNames[month.month.ordinal], month.year),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = { onAction(CalendarAction.NextMonth) }, enabled = canGoToNextMonth) {
            Icon(
                painter = painterResource(Res.drawable.ic_chevron_right),
                contentDescription = stringResource(Res.string.calendar_next_month),
            )
        }
    }
}

@Composable
private fun WeekdayRow() {
    Row {
        stringArrayResource(Res.array.calendar_weekdays).forEach { name ->
            Text(
                name,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * 날짜 한 칸.
 * - 시작일: 진한 원. 생리 기간(추정): 옅은 원. 오늘: 테두리. 미래: 흐리게, 누를 수 없음.
 * - `toggleable`: 켜짐/꺼짐 상태를 가진 칸이라고 접근성 서비스(TalkBack)에 알린다. 누르면 상태가 뒤집힌다.
 */
@Composable
private fun DayCell(day: CalendarDay, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val background = when {
        day.isStart -> colors.primary
        day.isPeriod -> colors.primaryContainer
        else -> null
    }
    val textColor = when {
        day.isStart -> colors.onPrimary
        day.isPeriod -> colors.onPrimaryContainer
        else -> colors.onSurface
    }

    // Modifier는 순서대로 적용된다. 원으로 자르고(clip) → 색칠 → 테두리 → 누르기 순서여야
    // 누를 때 물결(ripple)이 색 위에 원 모양으로 보인다.
    var modifier = Modifier
        .fillMaxSize()
        .padding(2.dp)
        .alpha(if (day.isSelectable) 1f else 0.38f)
        .clip(CircleShape)
    if (background != null) modifier = modifier.background(background)
    if (day.isToday) modifier = modifier.border(2.dp, colors.primary, CircleShape)
    modifier = modifier.toggleable(value = day.isStart, enabled = day.isSelectable, role = Role.Checkbox) { onClick() }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(day.date.day.toString(), color = textColor, style = MaterialTheme.typography.bodyLarge)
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
    )
    val month = YearMonth(2026, 12)
    MaterialTheme {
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
