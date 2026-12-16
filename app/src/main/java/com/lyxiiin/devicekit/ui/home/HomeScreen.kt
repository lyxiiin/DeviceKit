package com.lyxiiin.devicekit.ui.home
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.lyxiiin.devicekit.R
import com.lyxiiin.devicekit.data.models.RecentTool
import com.lyxiiin.devicekit.ui.components.SectionEmptyState
import com.lyxiiin.devicekit.ui.permission.BluetoothPermissionState
import com.lyxiiin.devicekit.ui.theme.DeviceKitTheme
import com.lyxiiin.devicekit.ui.theme.ModuleColors


// ------------------------------------------------------------
//  设计 Token（对应 docs/UI设计规范.md）
// ------------------------------------------------------------
private val CardShape = RoundedCornerShape(16.dp)          // §5 卡片圆角 16
private val IconContainerShape = RoundedCornerShape(12.dp) // §5 图标容器圆角 12
private val CardPadding = 16.dp                            // §6.5 卡片内边距 16
private val IconContainerSize = 48.dp                      // §7 图标容器 48 / 图标 24
private val IconSize = 24.dp
private val IconTextGap = 12.dp                            // §8 图标与文字间距 12
private val TitleSubtitleGap = 4.dp                        // §4 space-1
private val PageHorizontalPadding = 16.dp                  // §8 页面左右边距 16
private val CardGap = 12.dp                                // §8 卡片间距 12

/** 路由入口：接入导航后在此注入状态与回调。 */
@Composable
fun HomeScreenRoute(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
    permission: BluetoothPermissionState,
    onOpenBluetooth: () -> Unit,
    ) {
    HomeScreen(
        uiState = viewModel.uiState,
        modifier = modifier,
        onOpenBluetooth = {
            if (permission.isGranted){
                onOpenBluetooth()
            }else{

            }
        }
        )
}

@Composable
fun HomeScreen(
    uiState: RecentToolsUiState,
    modifier: Modifier = Modifier,
    onOpenBluetooth: () -> Unit,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {},   // TODO 一级页 AppBar：Logo + 标题（§6.1）
        bottomBar = {}, // TODO 底部导航：首页 / 历史 / 设置（§6.2）
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                // §8：内容区宽度 = 屏宽 - 32，卡片间距 12
                .padding(horizontal = PageHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(CardGap),
        ) {
            item {
                ModuleRow(
                    first = ToolCardData(
                        icon = R.drawable.ic_module_ble,
                        title = "蓝牙调试",
                        subtitle = "扫描、连接、GATT 特征读写与通知",
                        containerColor = ModuleColors.bleBg,
                        contentColor = ModuleColors.bleFg,
                        onClick = onOpenBluetooth
                    ),
                    second = ToolCardData(
                        icon = R.drawable.ic_module_mqtt,
                        title = "MQTT 调试",
                        subtitle = "订阅 / 发布、Topic 管理",
                        containerColor = ModuleColors.mqttBg,
                        contentColor = ModuleColors.mqttFg,
                        onClick = {

                        }
                    ),
                )
            }
            item{
                ModuleRow(
                    first = ToolCardData(
                        icon = R.drawable.ic_module_dsl,
                        title = "协议解析器",
                        subtitle = "自定义 DSL、字段映射与校验",
                        containerColor = ModuleColors.dslBg,
                        contentColor = ModuleColors.dslFg,
                        onClick = {

                        }
                    ),
                    second = ToolCardData(
                        icon = R.drawable.ic_module_kit,
                        title = "工具集",
                        subtitle = "CRC / 进制转换 / 时间戳",
                        containerColor = ModuleColors.kitBg,
                        contentColor = ModuleColors.kitFg,
                        onClick = {}

                    ),
                )
            }
            item(key = "recent_title") {
                Text(
                    text = "最近使用",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if(uiState.items.isEmpty()){
                item(key = "recent_empty") {
                    SectionEmptyState(
                        text = "空空如也~"
                    ) 
                }
            } else {
                itemsIndexed(uiState.items, key =  { _, it -> it.id}) { index, item ->
                    Column {
                        if (index > 0) {
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.outline,
                            )
                        }
                        RecentlyUsedToolItem(
                            item = item,
                            onItemClick = {},
                            onActionClick = {},
                        )
                    }
                }
            }
            item(key = "bottom_spacer") { Spacer(Modifier.height(16.dp)) }
        }
    }
}

/** 首页双列卡片（§8）：间距 12，等宽等高。 */
@Composable
private fun ModuleRow(
    first: ToolCardData,
    second: ToolCardData,
    modifier: Modifier = Modifier
) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                // IntrinsicSize.Min：按内容最高的卡片对齐，避免双列高度参差
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(CardGap),
        ) {
            ToolCard(
                image = first.icon,
                title = first.title,
                subtitle = first.subtitle,
                iconContainerColor = first.containerColor,
                iconTint = first.contentColor,
                onClick = first.onClick,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
            ToolCard(
                image = second.icon,
                title = second.title,
                subtitle = second.subtitle,
                iconContainerColor = second.containerColor,
                iconTint = second.contentColor,
                onClick = second.onClick,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            )
        }
    }


private data class ToolCardData(
    @param:DrawableRes val icon: Int,
    val title: String,
    val subtitle: String,
    val containerColor: Color,
    val contentColor: Color,
    val onClick: () -> Unit,
)

/**
 * 首页模块卡片。
 *
 * 图标用「容器 + 图标」两层结构：外层 48dp 圆角容器负责裁剪与底色，
 * 内层 24dp 图标居中，这样无论素材多大都不会溢出容器（规范 §5 / §7）。
 *
 * @param image 必须是单色矢量图标（会被 [iconTint] 着色）；
 *              若要用彩色位图，请改用 `Image` + `ContentScale` 并传 `iconTint = Color.Unspecified`。
 */
@Composable
fun ToolCard(
    @DrawableRes image: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    iconTint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        // §6.5 可点击卡片按压态：背景变 surface-variant
        colors = CardDefaults.cardColors(
            containerColor = if (isPressed) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface
            },
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        interactionSource = interactionSource,
    ) {
        Column(modifier = Modifier.padding(CardPadding)) {
            Box(
                modifier = Modifier
                    // 顺序很重要：size → clip → background
                    .size(IconContainerSize)
                    .clip(IconContainerShape)
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(image),
                    // 装饰性图标：语义已由 title 提供，避免读屏重复/念出占位文案
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(IconSize),
                )
            }

            Spacer(Modifier.height(IconTextGap))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium, // 16sp / 600 / 22（§3 Title M）
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis, // §11 长设备名必须截断
            )

            Spacer(Modifier.height(TitleSubtitleGap))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall, // 13sp / 400 / 18（§3 Body S）
                color = MaterialTheme.colorScheme.onSurfaceVariant, // text-secondary（§2.1）
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun RecentlyUsedToolItem(
    item: RecentTool,
    onItemClick: () -> Unit,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val v = item.kind.visual()
    ListItem(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onItemClick),
        leadingContent = {
            Image(
                painterResource(id = v.icon),
                contentDescription = null
            )
        },
        headlineContent = {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        trailingContent = {
            TextButton(onClick = onActionClick) {
                Text(
                    text = stringResource(id = v.actionLabelRes),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    )

}

// ------------------------------------------------------------
//  Preview
// ------------------------------------------------------------
//@Preview(name = "首页 · 浅色", widthDp = 412, heightDp = 892, showBackground = true, backgroundColor = 0xFFF8FAFC)
//@Composable
//private fun HomeScreenPreview() {
//    DeviceKitTheme(darkTheme = false) {
//        HomeScreen(
//            uiState = TODO()
//        )
//    }
//}
//
//@Preview(name = "首页 · 深色", widthDp = 412, heightDp = 892, showBackground = true, backgroundColor = 0xFF121417)
//@Composable
//private fun HomeScreenDarkPreview() {
//    DeviceKitTheme(darkTheme = true) { HomeScreen(
//        uiState = TODO()
//    ) }
//}

@Preview(
    name = "ToolCard · 长文本 / 大字体",
    widthDp = 200,
    showBackground = true,
    fontScale = 1.3f,
)
@Composable
private fun ToolCardOverflowPreview() {
    DeviceKitTheme(darkTheme = false) {
        Box(
            Modifier
                .background(MaterialTheme.colorScheme.background)
                .padding(PageHorizontalPadding),
        ) {
            ToolCard(
                image = R.drawable.ic_module_mqtt,
                title = "超长标题超长标题超长标题",
                subtitle = "超长副标题：连接 mqtts://broker.example.com:8883 并订阅 3 个 Topic，保留会话",
                iconContainerColor = ModuleColors.mqttBg,
                iconTint = ModuleColors.mqttFg,
                onClick = {},
            )
        }
    }
}

//@Preview(name = "配置 · 深色", uiMode = Configuration.UI_MODE_NIGHT_YES)
//@Composable
//private fun SystemDarkModePreview() {
//    DeviceKitTheme { HomeScreen() }
//}
