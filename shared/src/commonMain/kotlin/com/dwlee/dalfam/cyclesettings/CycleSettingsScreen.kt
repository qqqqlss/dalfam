package com.dwlee.dalfam.cyclesettings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dwlee.dalfam.theme.DalfamTheme
import dalfam.shared.generated.resources.Res
import dalfam.shared.generated.resources.action_back
import dalfam.shared.generated.resources.action_save
import dalfam.shared.generated.resources.cycle_settings_cycle_help
import dalfam.shared.generated.resources.cycle_settings_cycle_label
import dalfam.shared.generated.resources.cycle_settings_days
import dalfam.shared.generated.resources.cycle_settings_decrease
import dalfam.shared.generated.resources.cycle_settings_description
import dalfam.shared.generated.resources.cycle_settings_increase
import dalfam.shared.generated.resources.cycle_settings_period_help
import dalfam.shared.generated.resources.cycle_settings_period_label
import dalfam.shared.generated.resources.cycle_settings_title
import dalfam.shared.generated.resources.cycle_settings_unknown
import dalfam.shared.generated.resources.ic_add
import dalfam.shared.generated.resources.ic_arrow_back
import dalfam.shared.generated.resources.ic_remove
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * "내 주기 설정" 화면. 저장하면 스스로 뒤로 간다.
 *
 * @param onBack 백스택에서 이 화면을 빼는 일.
 */
@Composable
fun CycleSettingsScreen(
    onBack: () -> Unit,
    viewModel: CycleSettingsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // 저장이 끝나면 한 번 뒤로 간다. isSaved가 true로 바뀔 때만 실행된다.
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onBack()
    }

    CycleSettingsContent(
        state = state,
        onAction = { action ->
            when (action) {
                CycleSettingsAction.Back -> onBack()
                else -> viewModel.onAction(action)
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CycleSettingsContent(
    state: CycleSettingsUiState,
    onAction: (CycleSettingsAction) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.cycle_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = { onAction(CycleSettingsAction.Back) }) {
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
            Text(
                stringResource(Res.string.cycle_settings_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            LengthSettingCard(
                label = Res.string.cycle_settings_cycle_label,
                help = Res.string.cycle_settings_cycle_help,
                setting = state.cycleLength,
                onChange = { onAction(CycleSettingsAction.ChangeCycleLength(it)) },
                onUnknownChange = { onAction(CycleSettingsAction.SetCycleUnknown(it)) },
            )

            LengthSettingCard(
                label = Res.string.cycle_settings_period_label,
                help = Res.string.cycle_settings_period_help,
                setting = state.periodLength,
                onChange = { onAction(CycleSettingsAction.ChangePeriodLength(it)) },
                onUnknownChange = { onAction(CycleSettingsAction.SetPeriodUnknown(it)) },
            )

            Button(onClick = { onAction(CycleSettingsAction.Save) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(Res.string.action_save))
            }
        }
    }
}

/**
 * - / 숫자 / + 와 "잘 모르겠어요" 체크 하나.
 *
 * 체크박스만 누를 수 있으면 손가락으로 맞추기 어렵다. 그래서 줄 전체에 `toggleable`을 걸고
 * 체크박스의 `onCheckedChange`는 null로 둔다(줄이 대신 받는다). 화면 낭독기도 줄 하나를 체크박스로 읽는다.
 */
@Composable
private fun LengthSettingCard(
    label: StringResource,
    help: StringResource,
    setting: LengthSetting,
    onChange: (Int) -> Unit,
    onUnknownChange: (Boolean) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(label), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(help),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { onChange(-1) }, enabled = setting.canDecrease) {
                    Icon(painterResource(Res.drawable.ic_remove), stringResource(Res.string.cycle_settings_decrease))
                }
                Text(
                    pluralStringResource(Res.plurals.cycle_settings_days, setting.value, setting.value),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    // 모름일 때는 기본값을 흐리게 보여 준다. "이 값으로 계산된다"는 뜻은 남기되 고른 값처럼 보이지 않게.
                    color = if (setting.isUnknown) {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.widthIn(min = 96.dp),
                )
                IconButton(onClick = { onChange(+1) }, enabled = setting.canIncrease) {
                    Icon(painterResource(Res.drawable.ic_add), stringResource(Res.string.cycle_settings_increase))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(value = setting.isUnknown, role = Role.Checkbox, onValueChange = onUnknownChange),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = setting.isUnknown, onCheckedChange = null)
                Text(stringResource(Res.string.cycle_settings_unknown), modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Preview
@Composable
private fun CycleSettingsContentPreview() {
    DalfamTheme {
        val initial = CycleSettingsUiState(isLoading = false)
        CycleSettingsContent(
            state = initial.copy(cycleLength = initial.cycleLength.copy(value = 32, isUnknown = false)),
            onAction = {},
        )
    }
}
