package com.lyxiiin.devicekit.platform.ble

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager

object BluetoothPermissions {
    val scanAndConnect: Array<String> = arrayOf(
        Manifest.permission.BLUETOOTH_SCAN,
        Manifest.permission.BLUETOOTH_CONNECT
    )

    val advertise: Array<String> = arrayOf(
        Manifest.permission.BLUETOOTH_ADVERTISE
    )
    fun isGranted(context: Context, permission: String): Boolean =
        context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    fun allGranted(context: Context, permissions: Array<String>): Boolean =
        permissions.all { isGranted(context, it) }

    fun shouldShowRationale(activity: Activity, group: Array<String> = scanAndConnect): Boolean =
        group.any { activity.shouldShowRequestPermissionRationale(it) }

    /** Compose 里从 LocalContext 拿 Activity。 */
    tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}