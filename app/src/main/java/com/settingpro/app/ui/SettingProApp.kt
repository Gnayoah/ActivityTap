package com.settingpro.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.settingpro.app.data.AppInfo
import com.settingpro.app.data.AppRepository
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

@Composable
fun SettingProApp() {
    val controller = remember { ThemeController(ColorSchemeMode.System) }
    MiuixTheme(controller = controller) {
        val context = LocalContext.current
        val apps by produceState<List<AppInfo>?>(null) { value = AppRepository.loadApps(context) }

        // 列表状态提升到这里，从详情页返回时保持滚动位置与搜索内容
        val listState = rememberLazyListState()
        var query by rememberSaveable { mutableStateOf("") }
        var selectedPackage by rememberSaveable { mutableStateOf<String?>(null) }

        BackHandler(enabled = selectedPackage != null) { selectedPackage = null }

        AnimatedContent(
            targetState = selectedPackage,
            transitionSpec = {
                val forward = targetState != null
                val duration = 320
                (slideInHorizontally(tween(duration)) { if (forward) it else -it / 4 } + fadeIn(tween(duration)))
                    .togetherWith(slideOutHorizontally(tween(duration)) { if (forward) -it / 4 else it } + fadeOut(tween(duration)))
            },
            label = "navigation",
        ) { pkg ->
            if (pkg == null) {
                AppListScreen(
                    apps = apps,
                    query = query,
                    onQueryChange = { query = it },
                    listState = listState,
                    onAppClick = { selectedPackage = it.packageName },
                )
            } else {
                val app = apps?.firstOrNull { it.packageName == pkg }
                AppDetailScreen(
                    packageName = pkg,
                    label = app?.label ?: pkg,
                    onBack = { selectedPackage = null },
                )
            }
        }
    }
}
