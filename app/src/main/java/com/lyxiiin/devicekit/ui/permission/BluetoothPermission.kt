package com.lyxiiin.devicekit.ui.permission

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.webkit.PermissionRequest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.lyxiiin.devicekit.platform.ble.BluetoothPermissions
import com.lyxiiin.devicekit.platform.ble.BluetoothPermissions.findActivity

enum class BluetoothPermissionStatus {
    Granted,
    NeedsRequest,
    NeedsRationale,
    Blocked,
}

@Stable
class BluetoothPermissionState internal constructor(
    val statusState: MutableState<BluetoothPermissionStatus>,
    val requestingState: MutableState<Boolean>,
    val requestAction: (Array<String>) -> Unit,
    val settingsAction: () -> Unit,
){
    val status: BluetoothPermissionStatus get() = statusState.value
    val isRequesting: Boolean get() = requestingState.value
    val isGranted: Boolean get() = status == BluetoothPermissionStatus.Granted

    fun request(group: Array<String> = BluetoothPermissions.scanAndConnect) = requestAction(group)

    fun openSettings() = settingsAction
}

/**
 * 创建并记住蓝牙权限状态。
 *   registerForActivityResult(...) { state = getState() }   // 结果回写状态
 *   mutableStateOf(getState())                              // 状态持有
 *   onResume { state = getState() }                         // 回前台重算
 * @param autoRequestOnFirstLaunch 首次进入 App 时自动弹一次系统框
 * @param group 要请求的权限组
 */
@Composable
fun rememberBluetoothPermissionState(
    autoRequestOnFirstLaunch: Boolean = true,
    group: Array<String> = BluetoothPermissions.scanAndConnect,
    onAsked: () -> Unit = {},
    askedBefore: Boolean = false,
): BluetoothPermissionState {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    fun computeStatus(): BluetoothPermissionStatus = when {
        BluetoothPermissions.allGranted(context, group) -> BluetoothPermissionStatus.Granted
        askedBefore -> BluetoothPermissionStatus.Blocked
        activity != null && BluetoothPermissions.shouldShowRationale(activity, group) ->
            BluetoothPermissionStatus.NeedsRationale
        else -> BluetoothPermissionStatus.NeedsRequest
    }

    val statusState = remember { mutableStateOf(computeStatus()) }
    val requestingState = remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        requestingState.value = false
        statusState.value = computeStatus()
    }
    val requestAction: (Array<String>) -> Unit = { permissions ->
        requestingState.value = true
        onAsked()
        launcher.launch(permissions)
    }

    val settingsAction: () -> Unit = {
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        )
        if (activity != null) activity.startActivity(intent)
        else context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
    val state = remember {
        BluetoothPermissionState(
            statusState = statusState,
            requestingState = requestingState,
            requestAction = requestAction,
            settingsAction = settingsAction
        )
    }

    LaunchedEffect(Unit) {
        if (autoRequestOnFirstLaunch && statusState.value == BluetoothPermissionStatus.NeedsRequest && !askedBefore){
            state.request(group)
        }
    }
    return state
}


