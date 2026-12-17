package com.dwlee.dalfam.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dwlee.dalfam.domain.cycle.model.PeriodCalendar
import com.dwlee.dalfam.theme.CycleColors
import com.dwlee.dalfam.theme.DalfamTheme
import dalfam.shared.generated.resources.Res
import dalfam.shared.generated.resources.action_back
import dalfam.shared.generated.resources.calendar_hint
import dalfam.shared.generated.resources.calendar_legend_fertile
import dalfam.shared.generated.resources.calendar_legend_ovulation
import dalfam.shared.generated.resources.calendar_legend_period
import dalfam.shared.generated.resources.calendar_legend_predicted_period
import dalfam.shared.generated.resources.calendar_legend_start
import dalfam.shared.generated.resources.calendar_month_title
import dalfam.shared.generated.resources.calendar_months
import dalfam.shared.generated.resources.calendar_next_month
import dalfam.shared.generated.resources.calendar_prediction_note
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
            Legend()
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
 * - 칠하는 방식은 [DayMark] 하나로 정한다. 오늘은 테두리, 표시 없는 미래 날짜는 숫자를 흐리게.
 * - `toggleable`: 켜짐/꺼짐 상태를 가진 칸이라고 접근성 서비스(TalkBack)에 알린다. 누르면 상태가 뒤집힌다.
 */
@Composable
private fun DayCell(day: CalendarDay, onClick: () -> Unit) {
    val cycleColors = DalfamTheme.cycleColors
    val onSurface = MaterialTheme.colorScheme.onSurface
    val mark = day.mark()
    // 표시가 있는 미래 날짜까지 흐리면 진한 원(배란 예상) 위 숫자가 읽히지 않는다. 빈 칸만 흐린다.
    val isDimmed = !day.isSelectable && mark == null
    val textColor = (mark?.contentColor(cycleColors) ?: onSurface).let { if (isDimmed) it.copy(alpha = DISABLED_ALPHA) else it }

    // Modifier는 순서대로 적용된다. 원으로 자르고(clip) → 색칠 → 테두리 → 누르기 순서여야
    // 누를 때 물결(ripple)이 색 위에 원 모양으로 보인다.
    var modifier = Modifier
        .fillMaxSize()
        .padding(2.dp)
        .clip(CircleShape)
        .dayMark(mark, cycleColors)
    if (day.isToday) modifier = modifier.border(2.dp, onSurface, CircleShape)
    modifier = modifier.toggleable(value = day.isStart, enabled = day.isSelectable, role = Role.Checkbox) { onClick() }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(day.date.day.toString(), color = textColor, style = MaterialTheme.typography.bodyLarge)
    }
}

/** 표시 종류마다 작은 원과 이름을 늘어놓는다. 칸이 모자라면 다음 줄로 넘어간다(FlowRow). */
@Composable
private fun Legend() {
    val cycleColors = DalfamTheme.cycleColors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DayMark.entries.forEach { mark ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(modifier = Modifier.size(14.dp).clip(CircleShape).dayMark(mark, cycleColors))
                    Text(stringResource(mark.labelRes()), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        Text(
            stringResource(Res.string.calendar_prediction_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * 한 칸에 보일 표시. 여러 개에 해당해도 하나만 보인다.
 * 위에 있을수록 먼저다. 기록(사실)이 예측(추정)보다 앞선다.
 */
private enum class DayMark { START, PERIOD, PREDICTED_PERIOD, OVULATION, FERTILE }

private fun CalendarDay.mark(): DayMark? = when {
    isStart -> DayMark.START
    isPeriod -> DayMark.PERIOD
    isPredictedPeriod -> DayMark.PREDICTED_PERIOD
    isOvulation -> DayMark.OVULATION
    isFertile -> DayMark.FERTILE
    else -> null
}

/**
 * 칸과 범례가 같은 모양을 쓰도록 한곳에 둔다. 예정 기간은 아직 오지 않았다는 뜻으로 점선 원.
 * 색은 테마 색(`MaterialTheme.colorScheme`)이 아니라 늘 같은 [CycleColors]에서 꺼낸다(ADR 0016).
 */
private fun Modifier.dayMark(mark: DayMark?, colors: CycleColors): Modifier = when (mark) {
    DayMark.START -> background(colors.periodStart)
    DayMark.PERIOD -> background(colors.period)
    DayMark.PREDICTED_PERIOD -> dashedCircle(colors.predictedPeriod)
    DayMark.OVULATION -> background(colors.ovulation)
    DayMark.FERTILE -> background(colors.fertile)
    null -> this
}

private fun DayMark.contentColor(colors: CycleColors): Color = when (this) {
    DayMark.START -> colors.onPeriodStart
    DayMark.PERIOD -> colors.onPeriod
    DayMark.PREDICTED_PERIOD -> colors.predictedPeriod
    DayMark.OVULATION -> colors.onOvulation
    DayMark.FERTILE -> colors.onFertile
}

private fun DayMark.labelRes(): StringResource = when (this) {
    DayMark.START -> Res.string.calendar_legend_start
    DayMark.PERIOD -> Res.string.calendar_legend_period
    DayMark.PREDICTED_PERIOD -> Res.string.calendar_legend_predicted_period
    DayMark.OVULATION -> Res.string.calendar_legend_ovulation
    DayMark.FERTILE -> Res.string.calendar_legend_fertile
}

/**
 * 점선 원. `border()`는 실선만 그리므로 `drawBehind`로 직접 그린다.
 * `drawBehind` 안은 그리기 영역(DrawScope)이라 크기(size)와 dp→px 변환을 쓸 수 있다.
 */
private fun Modifier.dashedCircle(color: Color): Modifier = drawBehind {
    val strokeWidth = 1.5.dp.toPx()
    drawCircle(
        color = color,
        radius = size.minDimension / 2 - strokeWidth / 2,
        style = Stroke(
            width = strokeWidth,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())),
        ),
    )
}

/** Material 가이드의 비활성 내용 투명도. */
private const val DISABLED_ALPHA = 0.38f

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
