/*
 * Copyright 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.lyxiiin.devicekit.platform.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.le.ScanResult
import android.util.SparseArray
import com.lyxiiin.devicekit.domain.model.BondState
import com.lyxiiin.devicekit.domain.model.DiscoveredDevice

/**
 * 把系统对象转换成领域模型。
 *
 * 这是数据层的职责之一：**只要在这一处**处理 Android 的类型和权限细节，
 * 上层就只会看到 [DiscoveredDevice]。
 */

/** 读取 [BluetoothDevice.name] 需要 BLUETOOTH_CONNECT 权限（Android 12+）。 */
@SuppressLint("MissingPermission")
internal fun ScanResult.toDiscoveredDevice(): DiscoveredDevice = DiscoveredDevice(
    name = device.name,
    address = device.address,
    bondState = device.bondState.toBondState(),
    // 回调来自 BLE 扫描，结果一定是 BLE 设备
    isBle = true,
    // 扫描响应（ScanRecord）里的 Service UUID：服务端广播时放入，客户端据此识别设备
    advertisedServiceUuids = scanRecord?.serviceUuids.orEmpty().map { it.uuid },
    rssi = rssi,
    // 广播里没有 Tx Power 字段时，ScanRecord.getTxPowerLevel() 返回 127
    txPower = scanRecord?.txPowerLevel?.takeUnless { it == TX_POWER_UNKNOWN },
    isConnectable = isConnectable,
    manufacturerSpecificData = scanRecord?.manufacturerSpecificData
        ?.toMap()
        .orEmpty(),
    serviceData = scanRecord?.serviceData.orEmpty().mapKeys { it.key.uuid },
)

/** 广播里没有 Tx Power 字段时 [android.bluetooth.le.ScanRecord.getTxPowerLevel] 的返回值。 */
private const val TX_POWER_UNKNOWN = 127

/** `SparseArray` 在 Android 里是 key 为 Int 的键值对容器，转成普通 Map 便于放进领域模型。 */
private fun SparseArray<ByteArray>.toMap(): Map<Int, ByteArray> = buildMap {
    for (i in 0 until size()) put(keyAt(i), valueAt(i))
}

/** 已配对设备没有扫描响应，只知道名字和地址。 */
@SuppressLint("MissingPermission")
internal fun BluetoothDevice.toDiscoveredDevice(): DiscoveredDevice = DiscoveredDevice(
    name = name,
    address = address,
    bondState = bondState.toBondState(),
    isBle = isBleSupported(),
)

@SuppressLint("MissingPermission")
private fun BluetoothDevice.isBleSupported(): Boolean =
    type == BluetoothDevice.DEVICE_TYPE_LE || type == BluetoothDevice.DEVICE_TYPE_DUAL

private fun Int.toBondState(): BondState = when (this) {
    BluetoothDevice.BOND_BONDED -> BondState.BONDED
    BluetoothDevice.BOND_BONDING -> BondState.BONDING
    else -> BondState.NONE
}
