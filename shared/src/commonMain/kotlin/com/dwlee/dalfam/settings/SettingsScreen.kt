package com.dwlee.dalfam.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dwlee.dalfam.domain.theme.model.ThemeColor
import com.dwlee.dalfam.theme.DalfamTheme
import com.dwlee.dalfam.theme.labelRes
import dalfam.shared.generated.resources.Res
import dalfam.shared.generated.resources.action_back
import dalfam.shared.generated.resources.cycle_settings_title
import dalfam.shared.generated.resources.ic_arrow_back
import dalfam.shared.generated.resources.ic_calendar
import dalfam.shared.generated.resources.ic_chevron_right
import dalfam.shared.generated.resources.ic_logout
import dalfam.shared.generated.resources.ic_notifications
import dalfam.shared.generated.resources.ic_palette
import dalfam.shared.generated.resources.reminder_settings_title
import dalfam.shared.generated.resources.settings_sign_out
import dalfam.shared.generated.resources.settings_title
import dalfam.shared.generated.resources.theme_settings_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * "설정" 화면. 설정 화면들로 가는 목록이다.
 *
 * 이동은 모두 위([com.dwlee.dalfam.App])로 넘긴다. 백스택은 App이 갖고 있다.
 */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenCycleSettings: () -> Unit,
    onOpenReminderSettings: () -> Unit,
    onOpenThemeSettings: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsContent(
        state = state,
        onAction = { action ->
            when (action) {
                SettingsAction.Back -> onBack()
                SettingsAction.OpenCycleSettings -> onOpenCycleSettings()
                SettingsAction.OpenReminderSettings -> onOpenReminderSettings()
                SettingsAction.OpenThemeSettings -> onOpenThemeSettings()
                SettingsAction.SignOut -> viewModel.onAction(action)
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    state: SettingsUiState,
    onAction: (SettingsAction) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.settings_title)) },
                navigationIcon = {
                    IconButton(onClick = { onAction(SettingsAction.Back) }) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_arrow_back),
                            contentDescription = stringResource(Res.string.action_back),
                        )
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                SettingsRow(
                    icon = Res.drawable.ic_calendar,
                    title = stringResource(Res.string.cycle_settings_title),
                    onClick = { onAction(SettingsAction.OpenCycleSettings) },
                )
                SettingsRow(
                    icon = Res.drawable.ic_notifications,
                    title = stringResource(Res.string.reminder_settings_title),
                    onClick = { onAction(SettingsAction.OpenReminderSettings) },
                )
                SettingsRow(
                    icon = Res.drawable.ic_palette,
                    title = stringResource(Res.string.theme_settings_title),
                    value = state.themeColor?.let { stringResource(it.labelRes()) },
                    onClick = { onAction(SettingsAction.OpenThemeSettings) },
                )
            }
            Spacer(Modifier.height(16.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                SettingsRow(
                    icon = Res.drawable.ic_logout,
                    title = stringResource(Res.string.settings_sign_out),
                    onClick = { onAction(SettingsAction.SignOut) },
                    showChevron = false,
                )
            }
        }
    }
}

/** 설정 한 줄. `clickable`이 안쪽 글자를 묶어 주므로 화면 낭독기는 "테마 색, 분홍, 버튼"처럼 한 번에 읽는다. */
@Composable
private fun SettingsRow(
    icon: DrawableResource,
    title: String,
    onClick: () -> Unit,
    value: String? = null,
    showChevron: Boolean = true,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 아이콘은 옆 글자와 같은 뜻이라 화면 낭독기가 읽지 않게 한다.
        Icon(painterResource(icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
        )
        if (value != null) {
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 8.dp),
            )
        }
        if (showChevron) {
            Icon(
                painterResource(Res.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview
@Composable
private fun SettingsContentPreview() {
    DalfamTheme {
        SettingsContent(state = SettingsUiState(themeColor = ThemeColor.PINK), onAction = {})
    }
}
