package com.lyxiiin.devicekit.domain.model

import java.util.UUID

data class DiscoveredDevice(
    /** 设备名；没有广播名称的设备为 null。 */
    val name: String?,
    /** MAC 地址，作为设备的稳定标识。 */
    val address: String,
    /** 配对（bond）状态。 */
    val bondState: BondState = BondState.NONE,
    /** 设备是否支持 BLE；仅支持经典蓝牙的设备为 false。 */
    val isBle: Boolean,
    /**
     * 扫描响应里广播的 Service UUID 列表。
     * 已配对但不在广播状态的设备没有这部分信息，为空列表。
     */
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

enum class BondState { NONE, BONDING, BONDED }