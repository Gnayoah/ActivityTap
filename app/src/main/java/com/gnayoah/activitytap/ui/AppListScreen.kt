package com.gnayoah.activitytap.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.basic.PullToRefresh
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gnayoah.activitytap.R
import com.gnayoah.activitytap.data.AppInfo
import com.gnayoah.activitytap.data.SortMode
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.PopupPositionProvider
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.More
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.window.WindowListPopup

@Composable
fun AppListScreen(
    apps: List<AppInfo>?,
    /** 没有获取应用列表的权限：列表中间显示提示和授权按钮 */
    noPermission: Boolean,
    onGrantPermission: () -> Unit,
    /** 下拉刷新：重新读取已安装应用 */
    refreshing: Boolean,
    onRefresh: () -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    showSystemApps: Boolean,
    onShowSystemAppsChange: (Boolean) -> Unit,
    sortMode: SortMode,
    onSortModeChange: (SortMode) -> Unit,
    listState: LazyListState,
    onAppClick: (AppInfo) -> Unit,
    /** 底部悬浮导航栏占用的高度，列表底部留出这段空间 */
    bottomPadding: Dp,
) {
    val scrollBehavior = MiuixScrollBehavior()
    val (userApps, systemApps) = remember(apps, query, showSystemApps, sortMode) {
        val q = query.trim()
        apps.orEmpty()
            .filter { showSystemApps || !it.isSystem }
            .filter { q.isEmpty() || it.label.contains(q, true) || it.packageName.contains(q, true) }
            .sortedWith(sortMode.comparator)
            .partition { !it.isSystem }
    }
    val shownCount = remember(apps, showSystemApps) { apps.orEmpty().count { showSystemApps || !it.isSystem } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = stringResource(R.string.app_name),
                subtitle = if (apps != null && !noPermission) stringResource(R.string.app_count, shownCount) else "",
                scrollBehavior = scrollBehavior,
                actions = { MoreMenu(sortMode, onSortModeChange, showSystemApps, onShowSystemAppsChange) },
            )
        },
    ) { padding ->
        if (apps == null) {
            CenterLoading(Modifier.padding(padding))
            return@Scaffold
        }
        if (noPermission) {
            NoPermissionHint(onGrantPermission, Modifier.padding(top = padding.calculateTopPadding(), bottom = bottomPadding))
            return@Scaffold
        }
        PullToRefresh(
            isRefreshing = refreshing,
            onRefresh = onRefresh,
            contentPadding = PaddingValues(top = padding.calculateTopPadding()),
            topAppBarScrollBehavior = scrollBehavior,
            refreshTexts = listOf(
                stringResource(R.string.refresh_pull),
                stringResource(R.string.refresh_release),
                stringResource(R.string.refresh_running),
                stringResource(R.string.refresh_done),
            ),
        ) {
        LazyColumn(
            state = listState,
            // 不设背景（否则会盖住下拉刷新指示器）；标题栏联动交给 PullToRefresh 处理
            modifier = Modifier
                .fillMaxHeight()
                .overScrollVertical(),
            contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = bottomPadding),
            overscrollEffect = null,
        ) {
            item(key = "search") {
                InputField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = {},
                    expanded = false,
                    onExpandedChange = {},
                    label = stringResource(R.string.search_hint),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
            // 不分组：用户应用在前，开启"显示系统应用"时系统应用直接接在后面
            val shown = userApps + systemApps
            itemsIndexed(shown, key = { _, app -> app.packageName }) { index, app ->
                ArrowPreference(
                    modifier = Modifier
                        .then(if (index == 0) Modifier.padding(top = 6.dp) else Modifier)
                        .cardGroupItem(index, shown.size),
                    title = app.label,
                    summary = app.packageName,
                    startAction = { AppIcon(app.packageName, Modifier.padding(end = 12.dp)) },
                    onClick = { onAppClick(app) },
                )
            }
            if (shown.isEmpty()) {
                item(key = "empty") { EmptyHint(stringResource(R.string.no_match)) }
            }
            item(key = "bottom") { Spacer(Modifier.height(12.dp)) }
        }
        }
    }
}

/** 右上角"更多"菜单：排序方式（单选）+ 显示系统应用（开关）。 */
@Composable
private fun MoreMenu(
    sortMode: SortMode,
    onSortModeChange: (SortMode) -> Unit,
    showSystemApps: Boolean,
    onShowSystemAppsChange: (Boolean) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val modes = SortMode.entries
    val total = modes.size + 1
    Box {
        IconButton(onClick = { expanded = true }, modifier = Modifier.padding(end = 16.dp), holdDownState = expanded) {
            Icon(imageVector = rememberSymbol(MiuixIcons.Symbol.More), contentDescription = stringResource(R.string.more))
        }
        WindowListPopup(
            show = expanded,
            alignment = PopupPositionProvider.Align.End,
            onDismissRequest = { expanded = false },
        ) {
            ListPopupColumn {
                modes.forEachIndexed { index, mode ->
                    DropdownImpl(
                        text = stringResource(mode.label),
                        optionSize = total,
                        isSelected = mode == sortMode,
                        index = index,
                        onSelectedIndexChange = {
                            onSortModeChange(mode)
                            expanded = false
                        },
                    )
                }
                DropdownImpl(
                    text = stringResource(R.string.show_system_apps),
                    optionSize = total,
                    isSelected = showSystemApps,
                    index = modes.size,
                    onSelectedIndexChange = {
                        onShowSystemAppsChange(!showSystemApps)
                        expanded = false
                    },
                )
            }
        }
    }
}

/** 没有获取应用列表权限时，居中显示说明和授权按钮。 */
@Composable
private fun NoPermissionHint(onGrant: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.no_permission_title),
            style = MiuixTheme.textStyles.title4,
            fontWeight = FontWeight.Bold,
            color = MiuixTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.no_permission_body),
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceSecondary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        TextButton(
            text = stringResource(R.string.grant_permission),
            onClick = onGrant,
            colors = ButtonDefaults.textButtonColorsPrimary(),
            modifier = Modifier.widthIn(min = 160.dp),
        )
    }
}
