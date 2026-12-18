package com.lyxiiin.devicekit.ui.home.bluetooth

/** 「搜索设置」页面的完整状态。UI 只负责渲染，修改通过 ViewModel 写回 SettingsRepository。 */
data class SearchSettingUiState(
    /** 是否只显示名称不为空的设备。 */
    val onlyNamed: Boolean = false,
    /** 是否只显示 BLE 设备。 */
    val bleOnly: Boolean = false,
    /** 搜索周期，单位秒。 */
    val searchPeriodSeconds: Int = 15,
    /** 是否循环搜索。 */
    val loopSearch: Boolean = false,
)
