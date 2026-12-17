package com.dwlee.dalfam.remindersettings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dwlee.dalfam.notification.rememberNotificationPermissionState
import com.dwlee.dalfam.theme.DalfamTheme
import dalfam.shared.generated.resources.Res
import dalfam.shared.generated.resources.action_back
import dalfam.shared.generated.resources.ic_arrow_back
import dalfam.shared.generated.resources.reminder_settings_days_before
import dalfam.shared.generated.resources.reminder_settings_days_before_label
import dalfam.shared.generated.resources.reminder_settings_description
import dalfam.shared.generated.resources.reminder_settings_enable
import dalfam.shared.generated.resources.reminder_settings_permission_denied
import dalfam.shared.generated.resources.reminder_settings_privacy_note
import dalfam.shared.generated.resources.reminder_settings_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * "예정일 알림" 화면.
 *
 * 알림을 켤 때 권한을 묻는 일은 여기서 한다. 권한 창은 플랫폼 UI라 ViewModel이 띄울 수 없다.
 *
 * @param onBack 백스택에서 이 화면을 빼는 일.
 */
@Composable
fun ReminderSettingsScreen(
    onBack: () -> Unit,
    viewModel: ReminderSettingsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val permission = rememberNotificationPermissionState { granted ->
        viewModel.onAction(
            if (granted) ReminderSettingsAction.SetEnabled(true) else ReminderSettingsAction.PermissionDenied,
        )
    }

    ReminderSettingsContent(
        state = state,
        // 켜 두었는데 나중에 시스템 설정에서 알림을 끈 경우도 알려 준다. 알람은 울려도 알림이 뜨지 않는다.
        showPermissionWarning = state.permissionDenied || (state.isEnabled && !permission.isGranted),
        onAction = { action ->
            when {
                action == ReminderSettingsAction.Back -> onBack()
                action == ReminderSettingsAction.SetEnabled(true) -> permission.launchRequest()
                else -> viewModel.onAction(action)
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderSettingsContent(
    state: ReminderSettingsUiState,
    showPermissionWarning: Boolean,
    onAction: (ReminderSettingsAction) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.reminder_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = { onAction(ReminderSettingsAction.Back) }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_arrow_back),
                            contentDescription = stringResource(Res.string.action_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            EnableCard(
                enabled = state.isEnabled,
                showPermissionWarning = showPermissionWarning,
                onEnabledChange = { onAction(ReminderSettingsAction.SetEnabled(it)) },
            )

            if (state.isEnabled) {
                DaysBeforeCard(
                    options = state.daysBeforeOptions,
                    selected = state.daysBefore,
                    onSelect = { onAction(ReminderSettingsAction.SelectDaysBefore(it)) },
                )
            }

            Text(
                stringResource(Res.string.reminder_settings_privacy_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * 스위치 한 줄. "내 주기 설정"의 체크박스 줄과 같은 이유로 줄 전체에 `toggleable`을 걸고
 * 스위치 자체의 `onCheckedChange`는 null로 둔다.
 */
@Composable
private fun EnableCard(
    enabled: Boolean,
    showPermissionWarning: Boolean,
    onEnabledChange: (Boolean) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(value = enabled, role = Role.Switch, onValueChange = onEnabledChange),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(Res.string.reminder_settings_enable), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(Res.string.reminder_settings_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = enabled, onCheckedChange = null, modifier = Modifier.padding(start = 16.dp))
            }

            if (showPermissionWarning) {
                Text(
                    stringResource(Res.string.reminder_settings_permission_denied),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

/** 며칠 전에 알릴지. 라디오 버튼 묶음은 `selectableGroup`으로 감싸야 화면 낭독기가 "3개 중 1번째"처럼 읽는다. */
@Composable
private fun DaysBeforeCard(
    options: List<Int>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
                stringResource(Res.string.reminder_settings_days_before_label),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            Column(modifier = Modifier.selectableGroup()) {
                options.forEach { days ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(selected = days == selected, role = Role.RadioButton, onClick = { onSelect(days) })
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = days == selected, onClick = null)
                        Text(
                            pluralStringResource(Res.plurals.reminder_settings_days_before, days, days),
                            modifier = Modifier.padding(start = 16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun ReminderSettingsContentPreview() {
    DalfamTheme {
        ReminderSettingsContent(
            state = ReminderSettingsUiState(isLoading = false, isEnabled = true, daysBefore = 2),
            showPermissionWarning = false,
            onAction = {},
        )
    }
}
