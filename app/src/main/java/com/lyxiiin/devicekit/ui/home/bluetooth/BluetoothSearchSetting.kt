package com.lyxiiin.devicekit.ui.home.bluetooth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lyxiiin.devicekit.ui.components.AppTopBar
import com.lyxiiin.devicekit.ui.theme.DeviceKitTheme
import kotlinx.coroutines.launch

private val SearchPeriodSeconds = (5..120 step 5).toList()

@Composable
fun BluetoothSearchSettingRoute(
    viewModel: BluetoothSearchSettingViewModel = hiltViewModel(),
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    BluetoothSearchSetting(
        uiState = uiState,
        onBack = onBack,
        onOnlyNamedChanged = { value -> scope.launch { viewModel.setOnlyNamed(value) } },
        onBLEOnlyChanged = { value -> scope.launch { viewModel.setBLEOnly(value) } },
        onSearchPeriodSecondsChanged = { value ->
            scope.launch {
                viewModel.setSearchPeriodSeconds(
                    value
                )
            }
        },
        onLoopSearchChanged = { value -> scope.launch { viewModel.setLoopSearch(value) } },
    )
}

@Composable
fun BluetoothSearchSetting(
    modifier: Modifier = Modifier,
    uiState: SearchSettingUiState,
    onBack: () -> Unit,
    onOnlyNamedChanged: (Boolean) -> Unit,
    onBLEOnlyChanged: (Boolean) -> Unit,
    onSearchPeriodSecondsChanged: (Int) -> Unit,
    onLoopSearchChanged: (Boolean) -> Unit,
) {
    var showPeriodDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = "搜索设置",
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(vertical = 8.dp),
        ) {
            SettingSwitchRow(
                title = "只显示名称不为空的",
                checked = uiState.onlyNamed,
                onCheckedChange = onOnlyNamedChanged,
            )
            SettingDivider()
            SettingSwitchRow(
                title = "只显示BLE设备",
                checked = uiState.bleOnly,
                onCheckedChange = onBLEOnlyChanged,
            )
            SettingDivider()
            SettingValueRow(
                title = "搜索周期",
                value = "${uiState.searchPeriodSeconds}s",
                onClick = { showPeriodDialog = true },
            )
            SettingDivider()
            SettingSwitchRow(
                title = "循环搜索",
                checked = uiState.loopSearch,
                onCheckedChange = onLoopSearchChanged,
            )
        }
    }

    if (showPeriodDialog) {
        SearchPeriodDialog(
            selectedSeconds = uiState.searchPeriodSeconds,
            onDismiss = { showPeriodDialog = false },
            onConfirm = { seconds ->
                onSearchPeriodSecondsChanged(seconds)
                showPeriodDialog = false
            },
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
                uncheckedBorderColor = MaterialTheme.colorScheme.outline,
            ),
        )
    }
}

@Composable
private fun SettingValueRow(
    title: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
        )
    }
}

@Composable
private fun SettingDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 1.dp,
        color = MaterialTheme.colorScheme.outline,
    )
}

@Composable
private fun SearchPeriodDialog(
    selectedSeconds: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit,
) {
    var pendingSeconds by remember { mutableIntStateOf(selectedSeconds) }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (SearchPeriodSeconds.indexOf(selectedSeconds) - 2).coerceAtLeast(
            0
        ),
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "搜索周期",
                style = MaterialTheme.typography.titleMedium,
            )
        },
        text = {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
            ) {
                items(SearchPeriodSeconds) { seconds ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(
                                selected = seconds == pendingSeconds,
                                role = Role.RadioButton,
                                onClick = { pendingSeconds = seconds },
                            )
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RadioButton(
                            selected = seconds == pendingSeconds,
                            onClick = null,
                        )
                        Text(
                            text = "${seconds}s",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(pendingSeconds) }) {
                Text(text = "确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "取消")
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurface,
    )
}

@Preview(name = "搜索设置 · 浅色", widthDp = 412, heightDp = 892, showBackground = true)
@Composable
private fun BluetoothSearchSettingPreview() {
    DeviceKitTheme(darkTheme = false) {
        BluetoothSearchSetting(
            onBack = {},
            uiState = SearchSettingUiState(),
            onOnlyNamedChanged = { },
            onBLEOnlyChanged = { },
            onSearchPeriodSecondsChanged = { },
            onLoopSearchChanged = { }
        )
    }
}
