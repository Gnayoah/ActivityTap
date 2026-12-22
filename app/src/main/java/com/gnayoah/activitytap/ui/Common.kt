package com.gnayoah.activitytap.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.toImageVector
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 让 LazyColumn 中相邻的条目拼成一张 miuix 风格的圆角卡片：
 * 首项圆上角，末项圆下角，单项四角都圆。
 */
@Composable
fun Modifier.cardGroupItem(index: Int, count: Int): Modifier {
    val r = CardDefaults.CornerRadius
    val shape = RoundedCornerShape(
        topStart = if (index == 0) r else 0.dp,
        topEnd = if (index == 0) r else 0.dp,
        bottomStart = if (index == count - 1) r else 0.dp,
        bottomEnd = if (index == count - 1) r else 0.dp,
    )
    return this
        .padding(horizontal = 12.dp)
        .fillMaxWidth()
        .clip(shape)
        .background(MiuixTheme.colorScheme.surfaceContainer)
}

@Composable
fun CenterLoading(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        InfiniteProgressIndicator(color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
    }
}

@Composable
fun EmptyHint(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) {
        Text(text = text, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
    }
}

/** 把 miuix 符号图标转成 ImageVector，供只接受 ImageVector 的组件使用。 */
@Composable
fun rememberSymbol(symbol: VariableSymbol, weight: Float = symbol.defaultWeight): ImageVector =
    remember(symbol, weight) { symbol.toImageVector(weight = weight) }
