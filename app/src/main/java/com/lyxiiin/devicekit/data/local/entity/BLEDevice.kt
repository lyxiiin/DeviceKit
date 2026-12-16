package com.lyxiiin.devicekit.data.local.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

const val tableName = "ble_device"

/**
 * 连接 / 调试过的 BLE 设备，一行一台设备。
 */
@Entity(tableName = tableName)
data class BLEDevice(
    /**
     * 设备地址（MAC），主键。
     *
     * 入库前统一用 `uppercase(Locale.ROOT)` 归一化，避免同一个地址因大小写不同被存成两条。
     * 注意：未配对的设备可能使用可解析随机地址（RPA）并周期轮换，
     * 同一个物理设备会以不同 MAC 出现。这是平台限制，不是本表的缺陷。
     */
    @PrimaryKey
    val address: String,

    /**
     * 最近一次从广播 / GATT 读到的设备名。
     *
     * 可空：设备本来就可能没有广播名；已有名字的设备某次广播也可能不带名字。
     * 更新策略必须是「非空才覆盖」，否则会被刷成 null。
     */
    val name: String? = null,

    /** 用户自定义备注名。与 [name] 分开存，设备改名不会冲掉用户备注。 */
    val alias: String? = null,

    /** 是否已收藏（FR-A11：收藏状态持久化，重启后仍存在）。 */
    val isFavorite: Boolean = false,

    /** 最近一次连接成功的时间戳（毫秒），从未连接成功过为 null。用于「最近使用」排序。 */
    val lastConnectedAt: Long? = null,

    /** 累计连接成功次数。用它做「常用设备」排序比单次时间更有信息量。 */
    val connectCount: Int = 0,

    /**
     * 最近一次协商成功的 MTU。
     *
     * 下次连接可直接拿它作为 `requestMtu` 的期望值，分片写入时也有依据，
     * 不用每次都从默认 23 字节重新试探。
     */
    val lastMtu: Int? = null,

    /**
     * 最近一次调试的 Service UUID，回到设备时可以直接定位。
     *
     * 只存 UUID，**不存 handle**：handle 只在单次连接内有效，重连后可能变化。
     */
    val lastServiceUuid: String? = null,

    /** 最近一次读 / 写 / 订阅的 Characteristic UUID，同样不存 handle。 */
    val lastCharacteristicUuid: String? = null,

    /** 最近一次解析该设备通知时使用的协议模板 id，把 BLE 与协议解析模块串起来。 */
    val protocolTemplateId: String? = null,

    /**
     * 广播里的 Service UUID，存 JSON 数组字符串（如 `["0000180f-..."]`）。
     *
     * 作用是设备不在广播范围内时，列表上仍能显示它的设备类型；
     * 设备在线时应以实时扫描结果为准，这里的值只当快照。
     */
    val serviceUuids: String? = null,

    /** 首次入库时间戳（毫秒）。 */
    val createdAt: Long,

    /** 最近一次修改时间戳（毫秒）。 */
    val updatedAt: Long,
)
