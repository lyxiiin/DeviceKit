package com.lyxiiin.devicekit.ui.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.lyxiiin.devicekit.R
import com.lyxiiin.devicekit.data.models.ToolKind
import com.lyxiiin.devicekit.ui.theme.ModuleColors

internal data class ToolVisual(
    @DrawableRes val icon: Int,
    val container: Color,
    val content: Color,
    @StringRes val actionLabelRes: Int,
)

internal fun ToolKind.visual(): ToolVisual = when (this) {
    ToolKind.BLE  -> ToolVisual(R.drawable.ic_module_ble,  ModuleColors.bleBg,  ModuleColors.bleFg,  R.string.action_connect)
    ToolKind.MQTT -> ToolVisual(R.drawable.ic_module_mqtt, ModuleColors.mqttBg, ModuleColors.mqttFg, R.string.action_connect)
    ToolKind.DSL  -> ToolVisual(R.drawable.ic_module_dsl,  ModuleColors.dslBg,  ModuleColors.dslFg,  R.string.action_parse)
    ToolKind.KIT  -> ToolVisual(R.drawable.ic_module_kit,  ModuleColors.kitBg,  ModuleColors.kitFg,  R.string.action_open)
}