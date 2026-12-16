package com.lyxiiin.devicekit.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.preferencesDataStore


val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

object SettingsKeys {

    // 权限状态
    val BLUETOOTH_ASKED = booleanPreferencesKey("bluetooth_asked")
    val BLUETOOTH_SCAN = booleanPreferencesKey("bluetooth_scan")
    val BLUETOOTH_CONNECT = booleanPreferencesKey("bluetooth_connect")
    val BLUETOOTH_ADVERTISE = booleanPreferencesKey("bluetooth_advertise")

}