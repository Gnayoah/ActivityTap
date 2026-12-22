package com.settingpro.app.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.settingpro.app.data.AppInfo
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.utils.overScrollVertical

@Composable
fun AppListScreen(
    apps: List<AppInfo>?,
    query: String,
    onQueryChange: (String) -> Unit,
    listState: LazyListState,
    onAppClick: (AppInfo) -> Unit,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val (userApps, systemApps) = remember(apps, query) {
        val q = query.trim()
        apps.orEmpty()
            .filter { q.isEmpty() || it.label.contains(q, true) || it.packageName.contains(q, true) }
            .partition { !it.isSystem }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = "SettingPro",
                subtitle = apps?.let { "共 ${it.size} 个应用" } ?: "",
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        if (apps == null) {
            CenterLoading(Modifier.padding(padding))
            return@Scaffold
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxHeight()
                .overScrollVertical()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(top = padding.calculateTopPadding()),
            overscrollEffect = null,
        ) {
            item(key = "search") {
                InputField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = {},
                    expanded = false,
                    onExpandedChange = {},
                    label = "搜索应用名或包名",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
            appSection("用户应用", userApps, onAppClick)
            appSection("系统应用", systemApps, onAppClick)
            if (userApps.isEmpty() && systemApps.isEmpty()) {
                item(key = "empty") { EmptyHint("没有匹配的应用") }
            }
            item(key = "bottom") {
                Spacer(Modifier.height(12.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()))
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.appSection(
    title: String,
    apps: List<AppInfo>,
    onAppClick: (AppInfo) -> Unit,
) {
    if (apps.isEmpty()) return
    item(key = "title:$title") { SmallTitle(text = "$title（${apps.size}）") }
    itemsIndexed(apps, key = { _, app -> app.packageName }) { index, app ->
        BasicComponent(
            modifier = Modifier.cardGroupItem(index, apps.size),
            title = app.label,
            summary = app.packageName,
            startAction = { AppIcon(app.packageName, Modifier.padding(end = 12.dp)) },
            onClick = { onAppClick(app) },
        )
    }
}
