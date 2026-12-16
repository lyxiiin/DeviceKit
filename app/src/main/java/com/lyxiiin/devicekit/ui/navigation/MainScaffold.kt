package com.lyxiiin.devicekit.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lyxiiin.devicekit.ui.permission.BluetoothPermissionState
//
//@Composable
//fun MainScaffold(permission: BluetoothPermissionState){
//    val navController = rememberNavController()
//    val entry by navController.currentBackStackEntryAsState()
//    val dest = entry?.destination
//    val isTopLevel = dest?.isTopLevel() == true
//}