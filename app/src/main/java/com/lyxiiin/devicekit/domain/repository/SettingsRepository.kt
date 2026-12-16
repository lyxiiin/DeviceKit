package com.lyxiiin.devicekit.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val bluetoothAsked: Flow<Boolean>
    val bluetoothScan: Flow<Boolean>
    val bluetoothConnect: Flow<Boolean>
    val bluetoothAdvertise: Flow<Boolean>

    suspend fun setBluetoothAsked(value: Boolean)
    suspend fun setBluetoothScan(value: Boolean)
    suspend fun setBluetoothConnect(value: Boolean)
    suspend fun setBluetoothAdvertise(value: Boolean)
}