package com.lyxiiin.devicekit.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.lyxiiin.devicekit.ui.home.HomeScreenRoute
import com.lyxiiin.devicekit.ui.home.bluetooth.BluetoothScreenRoute
import com.lyxiiin.devicekit.ui.home.bluetooth.BluetoothSearchScreenRoute
import com.lyxiiin.devicekit.ui.home.bluetooth.BluetoothSearchSettingRoute
import com.lyxiiin.devicekit.ui.permission.BluetoothPermissionState

@Composable
fun NavHost(
    navController: NavHostController = rememberNavController(),
    permission: BluetoothPermissionState,
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute
    ) {
        composable<HomeRoute>{
            HomeScreenRoute(
                permission = permission,
                onOpenBluetooth = {
                    navController.navigate(BtRoute)
                },
            )
        }

        composable<BtRoute> {
            BluetoothScreenRoute(
                onBack = {
                    navController.popBackStack()
                },
                pushToSearch = {
                    navController.navigate(BtSRoute)
                }
            )
        }

        composable<BtSRoute> {
            BluetoothSearchScreenRoute(
                onBack = {
                    navController.popBackStack()
                },
                pushToSearchSetting = {
                    navController.navigate(BtSSRoute)
                }
            )
        }

        composable<BtSSRoute> {
            BluetoothSearchSettingRoute(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}