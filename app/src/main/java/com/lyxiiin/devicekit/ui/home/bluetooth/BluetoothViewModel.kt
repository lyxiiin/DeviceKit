package com.lyxiiin.devicekit.ui.home.bluetooth

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lyxiiin.devicekit.domain.model.DiscoveredDevice
import com.lyxiiin.devicekit.domain.repository.SettingsRepository
import com.lyxiiin.devicekit.platform.ble.BleScanner
import com.lyxiiin.devicekit.platform.ble.ScanEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class BluetoothViewModel @Inject constructor(
    private val scanner: BleScanner,
    private val settings: SettingsRepository,
) : ViewModel() {

    private val pairedDevices = scanner.bondedDevices()
    private val scannedDevices = MutableStateFlow<Map<String, DiscoveredDevice>>(emptyMap())
    private val _scanState = MutableStateFlow(ScanState())
    private val lastSeenAt = mutableMapOf<String, Long>()
    private var scanJob: Job? = null
    private var scanGeneration = 0

    val uiState: StateFlow<FindDevicesUiState> = combine(
        scannedDevices,
        _scanState,
        settings.bluetoothOnlyNamed,
        settings.bluetoothBLEOnly,
    ) { devices, scanState, onlyNamed, bleOnly ->
        FindDevicesUiState(
            isScanning = scanState.isScanning,
            devices = devices.values
                .filter { it.matches(onlyNamed, bleOnly) }
                .map { it.toUiItem() },
            pairedDevices = pairedDevices
                .filter { it.matches(onlyNamed, bleOnly) }
                .map { it.toUiItem() },
            errorMessage = scanState.errorMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FindDevicesUiState(),
    )

    fun startScan() {
        scanJob?.cancel()
        val generation = ++scanGeneration
        scannedDevices.value = emptyMap()
        lastSeenAt.clear()
        _scanState.update { it.copy(isScanning = true, errorMessage = null) }

        scanJob = viewModelScope.launch {
            val pruneJob = launch {
                while (isActive) {
                    delay(PRUNE_INTERVAL_MS.milliseconds)
                    removeExpiredDevices()
                }
            }
            try {
                while (isActive) {
                    // 搜索周期在 DataStore 里以毫秒存储（默认 15000），这里每轮重新读取
                    val searchPeriodMs = settings.bluetoothSearchPeriodSeconds.first()
                    withTimeoutOrNull(searchPeriodMs.milliseconds) {
                        scanner.scan().collect { event ->
                            when (event) {
                                is ScanEvent.DeviceFound -> addDevice(event.device)
                                is ScanEvent.Failed -> _scanState.update {
                                    it.copy(errorMessage = "Scan failed (error ${event.errorCode})")
                                }
                            }
                        }
                    }
                    if (!settings.bluetoothLoopSearch.first()) break
                    delay(LOOP_INTERVAL_MS.milliseconds)
                }
            } finally {
                pruneJob.cancel()
                if (generation == scanGeneration) {
                    _scanState.update { it.copy(isScanning = false) }
                }
            }
        }
    }

    fun stopScan() {
        scanJob?.cancel()
        scanJob = null
        _scanState.update { it.copy(isScanning = false) }
    }

    private fun addDevice(device: DiscoveredDevice) {
        lastSeenAt[device.address] = SystemClock.elapsedRealtime()
        scannedDevices.update { devices ->
            // 已经收到的名称不能被后续不带名称的广播覆盖
            val previousName = devices[device.address]?.name
            val merged = if (device.name == null && previousName != null) {
                device.copy(name = previousName)
            } else {
                device
            }
            devices + (device.address to merged)
        }
    }

    private fun removeExpiredDevices() {
        val cutoff = SystemClock.elapsedRealtime() - DEVICE_TIMEOUT_MS
        val expired = lastSeenAt.filterValues { it < cutoff }.keys
        if (expired.isEmpty()) return
        expired.forEach(lastSeenAt::remove)
        scannedDevices.update { it - expired }
    }

    override fun onCleared() {
        scanJob?.cancel()
    }

    private fun DiscoveredDevice.matches(onlyNamed: Boolean, bleOnly: Boolean): Boolean =
        (!onlyNamed || !name.isNullOrBlank()) && (!bleOnly || isBle)

    private data class ScanState(
        val isScanning: Boolean = false,
        val errorMessage: String? = null,
    )

    companion object {
        private const val DEVICE_TIMEOUT_MS = 3_000L   // 超过 3 秒没广播就移除
        private const val PRUNE_INTERVAL_MS = 1_000L
        private const val LOOP_INTERVAL_MS = 1_000L
    }
}
