package com.lyxiiin.devicekit.platform.ble

import com.lyxiiin.devicekit.domain.model.DiscoveredDevice

/**
 * [BleScannerRepository.scan] 在扫描过程中发出的事件。
 *
 * 注意：BLE 扫描是**异步且可能失败**的，所以这里除了「发现设备」还要表达「扫描失败」，
 * 上层（ViewModel）据此更新 UI 状态，而不需要再关心 [android.bluetooth.le.ScanCallback]。
 */
sealed interface ScanEvent {
    /** 扫描到一个设备。同一个设备可能被多次上报，由上层按地址去重。 */
    data class DeviceFound(val device: DiscoveredDevice) : ScanEvent

    /**
     * 扫描失败，[errorCode] 取值见 [android.bluetooth.le.ScanCallback] 的 `SCAN_FAILED_*` 常量。
     */
    data class Failed(val errorCode: Int) : ScanEvent
}