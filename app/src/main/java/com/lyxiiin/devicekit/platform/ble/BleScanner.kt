package com.lyxiiin.devicekit.platform.ble
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import com.lyxiiin.devicekit.domain.model.DiscoveredDevice
import com.lyxiiin.devicekit.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BleScanner @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: SettingsRepository,
){
    private val adapter: BluetoothAdapter? =
        context.getSystemService(BluetoothManager::class.java)?.adapter

    @SuppressLint("MissingPermission")
    fun bondedDevices(): List<DiscoveredDevice> =
        adapter?.bondedDevices.orEmpty().map { it.toDiscoveredDevice() }

    @SuppressLint("MissingPermission")
    fun scan(): Flow<ScanEvent> = callbackFlow {
        val scanner = adapter?.takeIf { it.isEnabled }?.bluetoothLeScanner
        if (scanner == null){
            trySend(ScanEvent.Failed(ScanCallback.SCAN_FAILED_INTERNAL_ERROR))
            close()
            return@callbackFlow
        }
        val settings = ScanSettings.Builder()
            .setCallbackType(ScanSettings.CALLBACK_TYPE_ALL_MATCHES)
            .setScanMode(ScanSettings.SCAN_MODE_BALANCED)
            .build()
        val callback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                trySend(ScanEvent.DeviceFound(result.toDiscoveredDevice()))
            }

            override fun onBatchScanResults(results: MutableList<ScanResult>) {
                results.forEach { trySend(ScanEvent.DeviceFound(it.toDiscoveredDevice())) }
            }

            override fun onScanFailed(errorCode: Int) {
                trySend(ScanEvent.Failed(errorCode))
                close()
            }
        }
        // 第一个参数是 ScanFilter 列表，传 null 表示不过滤；样例里我们展示所有设备
        scanner.startScan(null, settings, callback)

        // 收集被取消时（超时 / 界面离开 / 调用方主动退出）自动停止扫描
        awaitClose { scanner.stopScan(callback) }
    }
}
