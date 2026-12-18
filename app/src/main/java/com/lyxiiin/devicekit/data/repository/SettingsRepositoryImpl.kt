package com.lyxiiin.devicekit.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.lyxiiin.devicekit.data.local.SettingsKeys
import com.lyxiiin.devicekit.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {
    override val bluetoothAsked: Flow<Boolean> =
        dataStore.data.map { it[SettingsKeys.BLUETOOTH_ASKED] ?: false }
    override val bluetoothScan: Flow<Boolean> =
    dataStore.data.map { it[SettingsKeys.BLUETOOTH_SCAN] ?: false }
    override val bluetoothConnect: Flow<Boolean> =
        dataStore.data.map { it[SettingsKeys.BLUETOOTH_CONNECT] ?: false }
    override val bluetoothAdvertise: Flow<Boolean> =
        dataStore.data.map { it[SettingsKeys.BLUETOOTH_ADVERTISE] ?: false }

    override suspend fun setBluetoothAsked(value: Boolean) {
        dataStore.edit {
            it[SettingsKeys.BLUETOOTH_ASKED] = value
        }
    }

    override suspend fun setBluetoothScan(value: Boolean) {
        dataStore.edit {
            it[SettingsKeys.BLUETOOTH_SCAN] = value
        }
    }

    override suspend fun setBluetoothConnect(value: Boolean) {
        dataStore.edit {
            it[SettingsKeys.BLUETOOTH_CONNECT] = value
        }
    }

    override suspend fun setBluetoothAdvertise(value: Boolean) {
        dataStore.edit {
            it[SettingsKeys.BLUETOOTH_ADVERTISE] = value
        }
    }

    override val bluetoothOnlyNamed: Flow<Boolean> =
        dataStore.data.map { it[SettingsKeys.BLUETOOTH_ONLY_NAMED] ?: false }

    override val bluetoothBLEOnly: Flow<Boolean> =
        dataStore.data.map { it[SettingsKeys.BLUETOOTH_BLE_ONLY] ?: false }

    override val bluetoothSearchPeriodSeconds: Flow<Long> =
        dataStore.data.map {
            it[SettingsKeys.BLUETOOTH_SEARCH_PERIOD_SECONDS] ?: DEFAULT_SEARCH_PERIOD_SECONDS
        }

    override val bluetoothLoopSearch: Flow<Boolean> =
        dataStore.data.map { it[SettingsKeys.BLUETOOTH_LOOP_SEARCH] ?: false }

    override suspend fun setBluetoothOnlyNamed(value: Boolean) {
        dataStore.edit {
            it[SettingsKeys.BLUETOOTH_ONLY_NAMED] = value
        }
    }

    override suspend fun setBluetoothBLEOnly(value: Boolean) {
        dataStore.edit {
            it[SettingsKeys.BLUETOOTH_BLE_ONLY] = value
        }
    }

    override suspend fun setBluetoothSearchPeriodSeconds(value: Long) {
        dataStore.edit {
            it[SettingsKeys.BLUETOOTH_SEARCH_PERIOD_SECONDS] = value
        }
    }

    override suspend fun setBluetoothLoopSearch(value: Boolean) {
        dataStore.edit {
            it[SettingsKeys.BLUETOOTH_LOOP_SEARCH] = value
        }
    }

    private companion object {
        const val DEFAULT_SEARCH_PERIOD_SECONDS = 15_000L
    }
}