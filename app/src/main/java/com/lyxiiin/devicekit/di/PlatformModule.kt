package com.lyxiiin.devicekit.di

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PlatformModule {

    @Provides
    @Singleton
    fun provideBluetoothManager(@ApplicationContext ctx: Context): BluetoothManager =
        ctx.getSystemService(BluetoothManager::class.java)

    /**
     * 返回可空：设备无蓝牙 / 蓝牙被禁用时 adapter 为 null，
     * 写成 BluetoothAdapter? 让调用方在类型上就必须处理，而不是运行期 NPE。
     */
    @Provides
    fun provideBluetoothAdapter(manager: BluetoothManager): BluetoothAdapter? =
        manager.adapter
}