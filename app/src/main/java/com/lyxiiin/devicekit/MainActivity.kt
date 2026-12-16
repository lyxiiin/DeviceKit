package com.lyxiiin.devicekit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.datastore.preferences.preferencesDataStore
import com.lyxiiin.devicekit.ui.navigation.NavHost
import com.lyxiiin.devicekit.ui.permission.PermissionViewModel
import com.lyxiiin.devicekit.ui.permission.rememberBluetoothPermissionState
import com.lyxiiin.devicekit.ui.theme.DeviceKitTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val permissionViewModel: PermissionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DeviceKitTheme {
                val asked = permissionViewModel.asked.collectAsState()
                if (asked == null){
                    StartupGate()
                }else{
                    val permission = rememberBluetoothPermissionState(
                        autoRequestOnFirstLaunch = true,
                        onAsked = permissionViewModel::onAsked,
                        askedBefore = asked.value ?: false
                    )
                    NavHost(permission = permission)
                }
            }
        }
    }
}

@Composable
private fun StartupGate() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}