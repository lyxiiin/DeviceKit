package com.lyxiiin.devicekit.ui.home.bluetooth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lyxiiin.devicekit.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BluetoothSearchSettingViewModel @Inject constructor(
    private val settings: SettingsRepository,
) : ViewModel() {
    val uiState: StateFlow<SearchSettingUiState> = combine(
        settings.bluetoothOnlyNamed,
        settings.bluetoothBLEOnly,
        settings.bluetoothSearchPeriodSeconds,
        settings.bluetoothLoopSearch,
    ) { onlyNamed, bleOnly, periodSeconds, loopSearch ->
        SearchSettingUiState(
            onlyNamed = onlyNamed,
            bleOnly = bleOnly,
            searchPeriodSeconds = periodSeconds.toInt() / 1000,
            loopSearch = loopSearch,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchSettingUiState(),
    )

    suspend fun setOnlyNamed(value: Boolean) {
        viewModelScope.launch { settings.setBluetoothOnlyNamed(value) }
    }
    suspend fun setBLEOnly(value: Boolean) {
        viewModelScope.launch { settings.setBluetoothBLEOnly(value) }
    }
    suspend fun setSearchPeriodSeconds(value: Int) {
        viewModelScope.launch { settings.setBluetoothSearchPeriodSeconds(value * 1000L) }
    }
    suspend fun setLoopSearch(value: Boolean) {
        viewModelScope.launch { settings.setBluetoothLoopSearch(value) }
    }

}