package com.lyxiiin.devicekit.ui.permission

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lyxiiin.devicekit.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PermissionViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    private val _asked = MutableStateFlow<Boolean?>(null)
    val asked: StateFlow<Boolean?> = _asked.asStateFlow()

    init {
        viewModelScope.launch {
            _asked.value = settingsRepository.bluetoothAsked.first()
        }
    }

    fun onAsked() {
        viewModelScope.launch { settingsRepository.setBluetoothAsked(true) }
    }
}