package com.gnayoah.activitytap.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.gnayoah.activitytap.R
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassNavigationBar
import top.yukonga.miuix.kmp.glass.GlassNavigationItem

/**
 * HyperOS 风格的悬浮胶囊底栏（与系统电话 App 一致），直接使用 miuix 的 [GlassNavigationBar]。
 * 图标用手绘的实心图形（见 [FilledIcons]），对齐电话 App 的实心图标风格。
 * 传入 backdrop 时为液态玻璃（模糊下方滚动的内容）；为 null（Android 12 及以下）时退回纯色胶囊。
 */
@Composable
fun CapsuleBottomBar(
    backdrop: LayerBackdrop?,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
) {
    // 与系统电话 App 一致：两个标签的胶囊宽 169dp，水平居中
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
    GlassNavigationBar(
        modifier = Modifier.width(169.dp),
        items = listOf(
            GlassNavigationItem(icon = FilledIcons.Apps, label = stringResource(R.string.tab_apps)),
            GlassNavigationItem(icon = FilledIcons.Settings, label = stringResource(R.string.tab_settings)),
        ),
        selectedIndex = selectedTab,
        onSelect = onTabSelected,
        backdrop = backdrop,
    )
    }
}
