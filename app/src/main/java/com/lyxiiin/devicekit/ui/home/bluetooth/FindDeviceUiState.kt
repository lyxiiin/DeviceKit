package com.lyxiiin.devicekit.ui.home.bluetooth

import com.lyxiiin.devicekit.domain.model.BondState
import com.lyxiiin.devicekit.domain.model.DiscoveredDevice
import java.util.UUID

/**
 * 列表里一行设备需要的全部信息（UI 模型）。
 *
 * UI 模型和领域模型的区别：这里已经处理好了显示用的默认值（如名字为空时用 "N/A"），
 * Composable 里因此没有任何 `?:` 或蓝牙相关的判断。
 */
data class DeviceUiItem(
    val name: String,
    val address: String,
    val bondState: BondState,
    /** 广播里的 Service UUID 列表；已配对设备为空列表。 */
    val advertisedServiceUuids: List<UUID> = emptyList(),
    /** 广播包的信号强度（dBm）；来自已配对设备列表时为 null。 */
    val rssi: Int? = null,
    /** 广播中的发射功率（dBm）；广播未携带或来自已配对设备时为 null。 */
    val txPower: Int? = null,
    /** 广播是否声明设备可连接；来自已配对设备时为 null。 */
    val isConnectable: Boolean? = null,
    /** 广播/扫描响应里的厂商自定义数据，key 为厂商 ID。 */
    val manufacturerSpecificData: Map<Int, ByteArray> = emptyMap(),
    /** 广播/扫描响应里的服务数据，key 为服务 UUID。 */
    val serviceData: Map<UUID, ByteArray> = emptyMap(),
)

/**
 * 领域模型 → UI 模型。
 *
 * 「是不是我们的样例服务端」这个业务判断放在这里（ViewModel/UI 层），
 * 数据层只负责如实上报广播里的 UUID。
 */
internal fun DiscoveredDevice.toUiItem(): DeviceUiItem = DeviceUiItem(
    name = name ?: "N/A",
    address = address,
    bondState = bondState,
    advertisedServiceUuids = advertisedServiceUuids,
    rssi = rssi,
    txPower = txPower,
    isConnectable = isConnectable,
    manufacturerSpecificData = manufacturerSpecificData,
    serviceData = serviceData,
)

/** 「扫描附近设备」页面的完整状态。UI 只负责把它渲染出来。 */
data class FindDevicesUiState(
    /** 是否正在扫描。为 true 时界面显示进度圈而不是刷新按钮。 */
    val isScanning: Boolean = false,
    /** 扫描到的新设备（按地址去重，已应用搜索设置里的过滤条件）。 */
    val devices: List<DeviceUiItem> = emptyList(),
    /** 系统里已经配对过的设备（同样已应用过滤条件）。 */
    val pairedDevices: List<DeviceUiItem> = emptyList(),
    /** 扫描失败时的提示，例如蓝牙被关闭。 */
    val errorMessage: String? = null,
)
