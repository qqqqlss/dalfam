package com.dwlee.dalfam.themesettings

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import com.dwlee.dalfam.theme.colorScheme
import com.dwlee.dalfam.theme.labelRes
import dalfam.shared.generated.resources.Res
import dalfam.shared.generated.resources.action_back
import dalfam.shared.generated.resources.ic_arrow_back
import dalfam.shared.generated.resources.theme_settings_fixed_colors_note
import dalfam.shared.generated.resources.theme_settings_title
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * "테마 색" 화면.
 *
 * @param onBack 백스택에서 이 화면을 빼는 일.
 */
@Composable
fun ThemeSettingsScreen(
    onBack: () -> Unit,
    viewModel: ThemeSettingsViewModel = koinViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ThemeSettingsContent(
        state = state,
        onAction = { action ->
            when (action) {
                ThemeSettingsAction.Back -> onBack()
                is ThemeSettingsAction.SelectColor -> viewModel.onAction(action)
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeSettingsContent(
    state: ThemeSettingsUiState,
    onAction: (ThemeSettingsAction) -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.theme_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = { onAction(ThemeSettingsAction.Back) }) {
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                // 라디오 버튼 묶음은 selectableGroup으로 감싸야 화면 낭독기가 "5개 중 1번째"처럼 읽는다.
                Column(modifier = Modifier.selectableGroup().padding(vertical = 8.dp)) {
                    state.options.forEach { color ->
                        ThemeColorRow(
                            color = color,
                            selected = color == state.selected,
                            onClick = { onAction(ThemeSettingsAction.SelectColor(color)) },
                        )
                    }
                }
            }
            Text(
                stringResource(Res.string.theme_settings_fixed_colors_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * 색 한 줄. 색 견본만으로는 구분하기 어려운 사람이 있으므로 이름과 라디오 버튼을 함께 둔다.
 * 줄 전체에 `selectable`을 걸어 화면 낭독기는 "선택됨, 분홍, 라디오 버튼"으로 읽는다. 견본은 장식이라 읽지 않는다.
 */
@Composable
private fun ThemeColorRow(
    color: ThemeColor,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        // 견본은 그 테마의 버튼 색(primary)이다. 고르면 실제로 보게 될 색과 같다.
        Box(
            modifier = Modifier
                .padding(start = 16.dp)
                .size(28.dp)
                .background(color.colorScheme(isSystemInDarkTheme()).primary, CircleShape),
        )
        Text(
            stringResource(color.labelRes()),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 16.dp),
        )
    }
}

@Preview
@Composable
private fun ThemeSettingsContentPreview() {
    DalfamTheme {
        ThemeSettingsContent(state = ThemeSettingsUiState(selected = ThemeColor.PINK), onAction = {})
    }
}
