package com.lyxiiin.devicekit.ui.home

import androidx.lifecycle.ViewModel
import com.lyxiiin.devicekit.data.models.RecentTool
import com.lyxiiin.devicekit.data.models.ToolKind
import com.lyxiiin.devicekit.platform.ble.BleScanner
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

@HiltViewModel
class HomeViewModel @Inject constructor(

) : ViewModel() {
    @OptIn(ExperimentalTime::class)
    val fakeData:List<RecentTool> = listOf(
        RecentTool(
            id = "1",
            kind = ToolKind.BLE,
            title = "设备1",
            lastUsedAt = Clock.System.now()
        ),
        RecentTool(
            id = "2",
            kind = ToolKind.DSL,
            title = "设备2",
            lastUsedAt = Clock.System.now()
        ),
        RecentTool(
            id = "3",
            kind = ToolKind.KIT,
            title = "设备3",
            lastUsedAt = Clock.System.now()
        ),
    )
    @OptIn(ExperimentalTime::class)
    val uiState: RecentToolsUiState = RecentToolsUiState(
        items = fakeData
    )
}