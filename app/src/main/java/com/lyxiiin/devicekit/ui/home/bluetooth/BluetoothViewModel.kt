package com.lyxiiin.devicekit.ui.home.bluetooth

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lyxiiin.devicekit.domain.model.DiscoveredDevice
import com.lyxiiin.devicekit.platform.ble.BleScanner
import com.lyxiiin.devicekit.platform.ble.ScanEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

@HiltViewModel
class BluetoothViewModel @Inject constructor(
    private val scanner: BleScanner
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        FindDevicesUiState(
            pairedDevices = scanner.bondedDevices().map { it.toUiItem() }
        )
    )

    val uiState: StateFlow<FindDevicesUiState>  =_uiState.asStateFlow()

    private val lastSeenAt = mutableMapOf<String, Long>()

    private var scanJob: Job? = null
    private var scanGeneration = 0
    fun startScan() {
        scanJob?.cancel()
        val generation = ++scanGeneration
        _uiState.update { it.copy(isScanning = true, devices = emptyList(), errorMessage = null) }

        scanJob = viewModelScope.launch {
            try {
                withTimeoutOrNull(SCAN_DURATION_MS){
                    scanner.scan().collect { event ->
                        when(event){
                            is ScanEvent.DeviceFound -> addDevice(event.device)
                            is ScanEvent.Failed -> _uiState.update {
                                it.copy(errorMessage = "Scan failed (error ${event.errorCode})")
                            }
                        }
                    }
                }
                val pruneJob = launch {
                    while(isActive){
                        delay(PRUNE_INTERVAL_MS)

                    }
                }
            } finally {
                if (generation == scanGeneration) {
                    _uiState.update { it.copy(isScanning = false) }
                }
            }
        }
    }
    fun stopScan(){
        scanJob?.cancel()
        scanJob = null
        _uiState.update { it.copy(isScanning = false) }
    }

    fun addDevice(device: DiscoveredDevice){
        println("扫描到的设备： ${device.name} | ${device.address} | ${device.bondState}")
        lastSeenAt[device.address] = SystemClock.elapsedRealtime()
        _uiState.update { state ->
            if (state.devices.any { it.address == device.address }){
                state
            } else {
                state.copy(devices = state.devices + device.toUiItem())
            }
        }
    }

    private fun removeExpiredDevices() {
        val cutoff = SystemClock.elapsedRealtime() - DEVICE_TIMEOUT_MS
        val expired = lastSeenAt.filterValues { it < cutoff }.keys
        if (expired.isEmpty()) return
        expired.forEach(lastSeenAt::remove)
        _uiState.update { state ->
            state.copy(devices = state.devices.filterNot { it.address in expired })
        }
    }

    override fun onCleared() {
        scanJob?.cancel()
    }


    companion object{
        private const val SCAN_DURATION_MS = 15_000L
        private const val DEVICE_TIMEOUT_MS = 3_000L   // 超过 3 秒没广播就移除
        private const val PRUNE_INTERVAL_MS = 1_000L
    }
}
