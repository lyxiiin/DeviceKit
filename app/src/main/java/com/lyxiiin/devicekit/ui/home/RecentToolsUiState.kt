package com.lyxiiin.devicekit.ui.home

import com.lyxiiin.devicekit.data.models.RecentTool
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
data class RecentToolsUiState (
    val items: List<RecentTool> = emptyList(),
    val now: Instant = Clock.System.now()
)