package com.dwlee.dalfam.aistatus

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dwlee.dalfam.domain.aistatus.model.AiQuota
import com.dwlee.dalfam.domain.aistatus.model.AiStatusReport
import com.dwlee.dalfam.domain.aistatus.model.Likelihood
import com.dwlee.dalfam.domain.aistatus.model.Possibility
import com.dwlee.dalfam.theme.DalfamTheme
import dalfam.shared.generated.resources.Res
import dalfam.shared.generated.resources.action_back
import dalfam.shared.generated.resources.action_cancel
import dalfam.shared.generated.resources.action_retry
import dalfam.shared.generated.resources.ai_consent_agree
import dalfam.shared.generated.resources.ai_consent_decline
import dalfam.shared.generated.resources.ai_consent_heading
import dalfam.shared.generated.resources.ai_consent_intro
import dalfam.shared.generated.resources.ai_consent_optional_note
import dalfam.shared.generated.resources.ai_consent_what_body
import dalfam.shared.generated.resources.ai_consent_what_title
import dalfam.shared.generated.resources.ai_consent_where_body
import dalfam.shared.generated.resources.ai_consent_where_title
import dalfam.shared.generated.resources.ai_consent_why_body
import dalfam.shared.generated.resources.ai_consent_why_title
import dalfam.shared.generated.resources.ai_consent_withdraw
import dalfam.shared.generated.resources.ai_status_consult_title
import dalfam.shared.generated.resources.ai_status_disclaimer
import dalfam.shared.generated.resources.ai_status_failure_auto_limit
import dalfam.shared.generated.resources.ai_status_failure_no_connection
import dalfam.shared.generated.resources.ai_status_failure_unavailable
import dalfam.shared.generated.resources.ai_status_likelihood_likely
import dalfam.shared.generated.resources.ai_status_likelihood_possible
import dalfam.shared.generated.resources.ai_status_likelihood_unlikely
import dalfam.shared.generated.resources.ai_status_no_records
import dalfam.shared.generated.resources.ai_status_observations_title
import dalfam.shared.generated.resources.ai_status_outdated
import dalfam.shared.generated.resources.ai_status_possibilities_title
import dalfam.shared.generated.resources.ai_status_quota
import dalfam.shared.generated.resources.ai_status_quota_used_up
import dalfam.shared.generated.resources.ai_status_refresh
import dalfam.shared.generated.resources.ai_status_refresh_confirm_body
import dalfam.shared.generated.resources.ai_status_refresh_confirm_body_unknown
import dalfam.shared.generated.resources.ai_status_refresh_confirm_title
import dalfam.shared.generated.resources.ai_status_requesting
import dalfam.shared.generated.resources.ai_status_title
import dalfam.shared.generated.resources.ic_arrow_back
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * "AI 상태 요약" 화면. 동의하기 전에는 동의 화면을 보여 준다(ADR 0010).
 *
 * @param onBack 백스택에서 이 화면을 빼는 일.
 */
@Composable
fun AiStatusScreen(
    onBack: () -> Unit,
    viewModel: AiStatusViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AiStatusContent(
        state = state,
        onAction = { action -> if (action == AiStatusAction.Back) onBack() else viewModel.onAction(action) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiStatusContent(
    state: AiStatusUiState,
    onAction: (AiStatusAction) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.ai_status_title)) },
                navigationIcon = {
                    IconButton(onClick = { onAction(AiStatusAction.Back) }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_arrow_back),
                            contentDescription = stringResource(Res.string.action_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        val modifier = Modifier.fillMaxSize().padding(padding)
        when (val content = state.content) {
            AiStatusContent.Loading ->
                Box(modifier, contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            AiStatusContent.NoRecords ->
                Box(modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(stringResource(Res.string.ai_status_no_records))
                }
            AiStatusContent.ConsentRequired -> ConsentContent(onAction, modifier)
            is AiStatusContent.Status -> {
                StatusContent(content, state.isRequesting, state.failure, onAction, modifier)
                if (state.isRefreshConfirmVisible) RefreshConfirmDialog(content.quota, onAction)
            }
        }
    }
}

/** 무엇을, 어디로, 왜 보내는지 알리고 따로 동의를 받는다. 동의하지 않는 길도 같은 자리에 둔다. */
@Composable
private fun ConsentContent(onAction: (AiStatusAction) -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            stringResource(Res.string.ai_consent_heading),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { heading() },
        )
        Text(stringResource(Res.string.ai_consent_intro))

        SectionCard(stringResource(Res.string.ai_consent_what_title)) {
            Text(stringResource(Res.string.ai_consent_what_body))
        }
        SectionCard(stringResource(Res.string.ai_consent_where_title)) {
            Text(stringResource(Res.string.ai_consent_where_body))
        }
        SectionCard(stringResource(Res.string.ai_consent_why_title)) {
            Text(stringResource(Res.string.ai_consent_why_body))
        }

        SmallNote(stringResource(Res.string.ai_consent_optional_note))

        Button(onClick = { onAction(AiStatusAction.Agree) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(Res.string.ai_consent_agree))
        }
        OutlinedButton(onClick = { onAction(AiStatusAction.Back) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(Res.string.ai_consent_decline))
        }
    }
}

@Composable
private fun StatusContent(
    content: AiStatusContent.Status,
    isRequesting: Boolean,
    failure: AiStatusFailure?,
    onAction: (AiStatusAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (isRequesting) {
            // 기다리는 동안 지난 답은 가린다. 새 답으로 착각하지 않게 하기 위해서다.
            RequestingCard()
        } else {
            // 자동 분석을 다 썼어도 지난 답이 있으면 "바뀌었어요" 안내로 충분하다.
            if (failure != null && !(failure == AiStatusFailure.AUTO_LIMIT_REACHED && content.report != null)) {
                FailureCard(failure, onRetry = { onAction(AiStatusAction.Retry) })
            }
            if (content.isOutdated) NoticeCard(stringResource(Res.string.ai_status_outdated))
            if (content.report != null) ReportCards(content.report)
            // 실패했을 때는 "다시 시도"만 보여 준다. 옆에 횟수를 쓰는 새로고침이 있으면 잘못 누르기 쉽다.
            if (failure == null || failure == AiStatusFailure.AUTO_LIMIT_REACHED) {
                RefreshRow(content, onRefresh = { onAction(AiStatusAction.RefreshClick) })
            }
        }

        TextButton(
            onClick = { onAction(AiStatusAction.WithdrawConsent) },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(stringResource(Res.string.ai_consent_withdraw))
        }
    }
}

@Composable
private fun RequestingCard() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            // liveRegion: 포커스가 다른 곳에 있어도 화면 낭독기가 이 글을 읽어 준다.
            modifier = Modifier.padding(16.dp).semantics { liveRegion = LiveRegionMode.Polite },
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularProgressIndicator(Modifier.size(24.dp))
            Text(stringResource(Res.string.ai_status_requesting))
        }
    }
}

@Composable
private fun FailureCard(failure: AiStatusFailure, onRetry: () -> Unit) {
    NoticeCard(
        when (failure) {
            AiStatusFailure.NO_CONNECTION -> stringResource(Res.string.ai_status_failure_no_connection)
            AiStatusFailure.UNAVAILABLE -> stringResource(Res.string.ai_status_failure_unavailable)
            AiStatusFailure.AUTO_LIMIT_REACHED -> stringResource(Res.string.ai_status_failure_auto_limit)
        },
    ) {
        // 자동 분석 한도는 다시 시도해도 풀리지 않는다. 아래 새로고침을 쓰게 한다.
        if (failure != AiStatusFailure.AUTO_LIMIT_REACHED) {
            TextButton(onClick = onRetry, modifier = Modifier.align(Alignment.End)) {
                Text(stringResource(Res.string.action_retry))
            }
        }
    }
}

@Composable
private fun ReportCards(report: AiStatusReport) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Text(report.summary, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
    }

    if (report.possibilities.isNotEmpty()) {
        SectionCard(stringResource(Res.string.ai_status_possibilities_title)) {
            report.possibilities.forEach { PossibilityItem(it) }
        }
    }
    if (report.observations.isNotEmpty()) {
        SectionCard(stringResource(Res.string.ai_status_observations_title)) {
            report.observations.forEach { Text("• $it") }
        }
    }
    // 서버가 규칙으로 찾은 신호가 있을 때만 온다. 겁주지 않게 오류 색은 쓰지 않는다(ADR 0013).
    if (report.consultReasons.isNotEmpty()) {
        SectionCard(stringResource(Res.string.ai_status_consult_title)) {
            report.consultReasons.forEach { Text("• $it") }
        }
    }

    SmallNote(stringResource(Res.string.ai_status_disclaimer))
}

@Composable
private fun PossibilityItem(possibility: Possibility) {
    // mergeDescendants: 화면 낭독기가 제목·정도·근거를 한 번에 이어 읽는다.
    Column(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(possibility.title, style = MaterialTheme.typography.titleSmall)
        Text(
            stringResource(possibility.likelihood.labelRes()),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(possibility.reason)
    }
}

@Composable
private fun RefreshRow(content: AiStatusContent.Status, onRefresh: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = when {
                content.quota == null -> ""
                content.hasRefreshLeft ->
                    stringResource(Res.string.ai_status_quota, content.quota.remaining, content.quota.limit)
                else -> stringResource(Res.string.ai_status_quota_used_up)
            },
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        // 지금 기록에 맞는 답이 없으면 눈에 띄는 버튼으로 바꾼다(ADR 0010).
        if (content.report == null || content.isOutdated) {
            Button(onClick = onRefresh, enabled = content.hasRefreshLeft) {
                Text(stringResource(Res.string.ai_status_refresh))
            }
        } else {
            OutlinedButton(onClick = onRefresh, enabled = content.hasRefreshLeft) {
                Text(stringResource(Res.string.ai_status_refresh))
            }
        }
    }
}

@Composable
private fun RefreshConfirmDialog(quota: AiQuota?, onAction: (AiStatusAction) -> Unit) {
    AlertDialog(
        onDismissRequest = { onAction(AiStatusAction.RefreshDismiss) },
        title = { Text(stringResource(Res.string.ai_status_refresh_confirm_title)) },
        text = {
            Text(
                if (quota == null) {
                    stringResource(Res.string.ai_status_refresh_confirm_body_unknown)
                } else {
                    stringResource(Res.string.ai_status_refresh_confirm_body, quota.remaining, quota.remaining - 1)
                },
            )
        },
        confirmButton = {
            TextButton(onClick = { onAction(AiStatusAction.RefreshConfirm) }) {
                Text(stringResource(Res.string.ai_status_refresh))
            }
        },
        dismissButton = {
            TextButton(onClick = { onAction(AiStatusAction.RefreshDismiss) }) {
                Text(stringResource(Res.string.action_cancel))
            }
        },
    )
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            content()
        }
    }
}

/** 답이 아니라 화면이 하는 안내. 답 카드와 색으로 구분한다. */
@Composable
private fun NoticeCard(
    text: String,
    action: @Composable ColumnScope.() -> Unit = {},
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            action()
        }
    }
}

@Composable
private fun SmallNote(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

private fun Likelihood.labelRes(): StringResource = when (this) {
    Likelihood.LIKELY -> Res.string.ai_status_likelihood_likely
    Likelihood.POSSIBLE -> Res.string.ai_status_likelihood_possible
    Likelihood.UNLIKELY -> Res.string.ai_status_likelihood_unlikely
}

@Preview
@Composable
private fun AiStatusConsentPreview() {
    DalfamTheme {
        AiStatusContent(state = AiStatusUiState(content = AiStatusContent.ConsentRequired), onAction = {})
    }
}

@Preview
@Composable
private fun AiStatusReportPreview() {
    DalfamTheme {
        AiStatusContent(
            state = AiStatusUiState(
                content = AiStatusContent.Status(
                    report = AiStatusReport(
                        summary = "예정일이 이틀 지났지만, 지금까지 기록한 주기 안에 있어요.",
                        observations = listOf("평균 주기는 28일이에요."),
                        possibilities = listOf(
                            Possibility("이번 주기가 조금 길어진 경우", Likelihood.LIKELY, "기록한 주기가 24~32일로 달라졌어요."),
                        ),
                        consultReasons = listOf("최근 주기 길이가 7일 넘게 달라졌어요."),
                    ),
                    isOutdated = true,
                    quota = AiQuota(date = LocalDate(2026, 12, 15), remaining = 2, limit = 3),
                ),
            ),
            onAction = {},
        )
    }
}
