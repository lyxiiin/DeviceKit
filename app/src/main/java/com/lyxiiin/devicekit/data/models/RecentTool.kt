package com.lyxiiin.devicekit.data.models

import kotlin.time.ExperimentalTime
import kotlin.time.Instant


@OptIn(ExperimentalTime::class)
data class RecentTool(
    val id: String,
    val kind: ToolKind,
    val title: String,
    val subtitle: String? = null,
    val lastUsedAt: Instant,
)


enum class ToolKind {
    BLE,
    MQTT,
    DSL,
    KIT
}