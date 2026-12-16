package com.lyxiiin.devicekit.ui.home.bluetooth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room3.util.TableInfo
import com.lyxiiin.devicekit.ui.components.AppTopBar

@Composable
fun BluetoothScreenRoute(
    onBack: () -> Unit,
    pushToSearch: () -> Unit,
    viewModel: BluetoothViewModel = hiltViewModel(),
){

    BluetoothScreen(
        onBack = onBack,
        pushToSearch = pushToSearch
    )
}

@Composable
fun BluetoothScreen(

    modifier: Modifier = Modifier,
    onBack:() -> Unit,
    pushToSearch: () -> Unit,
){
    Scaffold(
        topBar = {
            AppTopBar(
                title = "BLE通信调试",
                onBack = onBack,
            )
        }

    ){ innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Button(
                onClick = pushToSearch
            ) {
                Text(
                    text = "跳转"
                )
            }
        }
//        LazyColumn(
//            modifier = modifier.fillMaxSize(),
//            contentPadding = innerPadding,   // 列表可滚到栏下方，最后一项停在栏上沿
//            verticalArrangement = Arrangement.spacedBy(12.dp),
//        ){
//            itemsIndexed(uiState.devices){index,dev ->
//                Text(
//                    text = dev.address
//                )
//            }
//        }
    }
}