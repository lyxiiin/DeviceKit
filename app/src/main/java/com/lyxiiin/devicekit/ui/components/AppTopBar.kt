package com.lyxiiin.devicekit.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lyxiiin.devicekit.R
import com.lyxiiin.devicekit.ui.theme.DeviceKitTheme

private val AppBarHeight = 56.dp       // §6.1 顶部应用栏高度 56
private val ActionSlotSize = 48.dp     // §6.3 Icon 按钮 48×48（同时是图标的点击热区）
private val ActionIconSize = 24.dp     // §7 图标 24
private val TitleStartPadding = 16.dp  // §8 页面左右边距 16
private val TitleActionGap = 8.dp      // 标题与右侧按钮之间的最小间隙

/**
 * 标题栏右侧的一个图标按钮。
 *
 * 「根据传入内容显示按钮」就是靠这个列表完成的：调用方把要显示的按钮按顺序放进
 * [AppTopBar] 的 `actions` 参数，列表为空则一个都不显示，顺序即从左到右的绘制顺序。
 *
 * @param icon 单色矢量图标（会被 Icon 统一着色，深色模式自动适配）。
 * @param contentDescription 读屏文案；纯装饰性图标才传 null。
 * @param enabled false 时按钮变灰且不可点击。
 */
@Immutable
data class TopBarAction(
    @param:DrawableRes val icon: Int,
    val contentDescription: String?,
    val onClick: () -> Unit,
    val enabled: Boolean = true,
)

/**
 * 顶部标题栏（§6.1）。
 *
 * - 高度 56，背景 `surface`，底部无分割线（靠留白区分）。
 * - 二级页：左侧返回箭头 + 标题居中；一级页：不传 [onBack]，标题左对齐。
 * - 右侧：由 [actions] 列表决定显示哪些图标按钮（规范限制最多 2 个）。
 * - 状态栏：项目开了 `enableEdgeToEdge()`，所以这里自行消费状态栏 inset，
 *   直接放进 `Scaffold(topBar = { ... })` 不会顶到状态栏下面。
 *
 * @param onBack 返回回调；传 null 表示一级页（不显示返回箭头）。
 * @param actions 右侧图标按钮，按顺序显示。
 * @param actionsContent 需要非「图标按钮」的右侧内容（如文字按钮、开关）时使用；
 *                       会绘制在 [actions] 之后，同样计入右侧占位。
 */
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    actions: List<TopBarAction> = emptyList(),
    actionsContent: (@Composable RowScope.() -> Unit)? = null,
) {
    val isChildPage = onBack != null
    val actionsWidth = ActionSlotSize * actions.size

    // 二级页标题要严格居中，两侧就各留出「较宽的那一侧」的等宽内缩：
    // 这样 0/1/2 个按钮时标题都保持在屏幕正中，长标题也不会钻到按钮底下。
    val centerInset = maxOf(ActionSlotSize, actionsWidth) + TitleActionGap

    Box(
        modifier = modifier
            .fillMaxWidth()
            // 先铺背景：状态栏区域也属于标题栏的背景（§6.1 surface）
            .background(MaterialTheme.colorScheme.surface)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(AppBarHeight),
        ) {
            // 内容色统一走 onSurface，IconButton 未启用时自动降到 38% 透明度
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(ActionSlotSize),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.arrow_back),
                            contentDescription = "返回",
                            modifier = Modifier.size(ActionIconSize),
                        )
                    }
                }

                Text(
                    text = title,
                    modifier = Modifier
                        .align(if (isChildPage) Alignment.Center else Alignment.CenterStart)
                        .fillMaxWidth()
                        .padding(
                            start = if (isChildPage) centerInset else TitleStartPadding,
                            end = if (isChildPage) centerInset else actionsWidth + TitleActionGap,
                        ),
                    // §6.1 二级页标题居中、一级页左对齐；Title M（16sp / 600 / 22）
                    textAlign = if (isChildPage) TextAlign.Center else TextAlign.Start,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .height(AppBarHeight),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    actionsContent?.invoke(this)
                    Spacer(
                        modifier.size(12.dp),
                    )
                    actions.forEach { action ->
                        IconButton(
                            onClick = action.onClick,
                            enabled = action.enabled,
                            modifier = Modifier.size(ActionSlotSize),
                        ) {
                            Icon(
                                painter = painterResource(id = action.icon),
                                contentDescription = action.contentDescription,
                                modifier = Modifier.size(ActionIconSize),
                            )
                        }
                    }
                }
            }
        }
    }
}


// ------------------------------------------------------------
//  Preview
// ------------------------------------------------------------
@Preview(name = "AppBar-二级页-1个按钮", widthDp = 412, showBackground = true)
@Composable
private fun AppTopBarSingleActionPreview() {
    DeviceKitTheme(darkTheme = false) {
        AppTopBar(
            title = "BLE 通信调试",
            onBack = {},
            actions = listOf(
                TopBarAction(
                    icon = R.drawable.ic_refresh,
                    contentDescription = "刷新",
                    onClick = {},
                ),
            ),
        )
    }
}

@Preview(name = "AppBar-二级页-2个按钮", widthDp = 412, showBackground = true)
@Composable
private fun AppTopBarTwoActionsPreview() {
    DeviceKitTheme(darkTheme = false) {
        AppTopBar(
            title = "BLE 通信调试",
            onBack = {},
            actions = listOf(
                TopBarAction(
                    icon = R.drawable.ic_refresh,
                    contentDescription = "重新扫描",
                    onClick = {},
                ),
                TopBarAction(
                    icon = R.drawable.ic_more_vert,
                    contentDescription = "更多",
                    onClick = {},
                ),
            ),
        )
    }
}

@Preview(name = "AppBar-一级页-无返回", widthDp = 412, showBackground = true)
@Composable
private fun AppTopBarRootPagePreview() {
    DeviceKitTheme(darkTheme = false) {
        AppTopBar(
            title = "DeviceKit",
            actions = listOf(
                TopBarAction(
                    icon = R.drawable.ic_more_vert,
                    contentDescription = "更多",
                    onClick = {},
                ),
            ),
            actionsContent = {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                )
            }
        )
    }
}

@Preview(
    name = "AppBar-长标题/大字体",
    widthDp = 360,
    showBackground = true,
    fontScale = 1.3f,
)
@Composable
private fun AppTopBarLongTitlePreview() {
    DeviceKitTheme(darkTheme = true) {
        AppTopBar(
            title = "超长超长超长超长的设备名称测试标题截断效果",
            onBack = {},
            actions = listOf(
                TopBarAction(
                    icon = R.drawable.ic_refresh,
                    contentDescription = "重新扫描",
                    onClick = {},
                ),
                TopBarAction(
                    icon = R.drawable.ic_more_vert,
                    contentDescription = "更多",
                    onClick = {},
                ),
            ),
        )
    }
}
