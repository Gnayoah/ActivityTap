package com.gnayoah.activitytap.ui

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.gnayoah.activitytap.data.AppInfo
import com.gnayoah.activitytap.data.AppRepository
import com.gnayoah.activitytap.data.Prefs
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.navBackStackOf
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeController

/** 页面路由。 */
private sealed interface Route : NavKey {
    data object Main : Route
    data object Policy : Route
    data class Detail(val packageName: String) : Route
}

@Composable
fun ActivityTapApp() {
    val controller = remember { ThemeController(ColorSchemeMode.System) }
    MiuixTheme(controller = controller) {
        val context = LocalContext.current
        val activity = LocalActivity.current

        // 首次使用需同意隐私政策，同意前不读取应用列表
        var agreed by remember { mutableStateOf(Prefs.isAgreed(context)) }
        var showSystemApps by remember { mutableStateOf(Prefs.showSystemApps(context)) }
        var sortMode by remember { mutableStateOf(Prefs.sortMode(context)) }

        // 递增即重新加载应用列表
        var reloadKey by remember { mutableIntStateOf(0) }
        // 原始列表（含本应用）；界面上始终排除本应用自己
        // 下拉刷新进行中；重新读取完成后收起
        var refreshing by remember { mutableStateOf(false) }
        val rawApps by produceState<List<AppInfo>?>(null, agreed, reloadKey) {
            value = if (agreed) AppRepository.loadApps(context) else null
            refreshing = false
        }
        val apps = remember(rawApps) { rawApps?.filter { it.packageName != context.packageName } }
        // 读到的列表只有自己（或为空）= 没有获取应用列表的权限
        val noPermission = apps != null && apps.isEmpty()

        // 用户点了"授权"按钮后才可能跳系统设置；首次自动请求被拒时不跳
        var fromGrantButton by remember { mutableStateOf(false) }
        val openAppSettings = {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
        val permissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { granted ->
            // 系统已不再弹出授权框（被永久拒绝）时，转到本应用的系统设置页
            if (!granted && fromGrantButton && activity?.shouldShowRequestPermissionRationale(AppRepository.GET_INSTALLED_APPS) == false) {
                openAppSettings()
            }
            fromGrantButton = false
            reloadKey++
        }
        val onGrantPermission = {
            if (AppRepository.needsInstalledAppsPermission(context)) {
                fromGrantButton = true
                permissionLauncher.launch(AppRepository.GET_INSTALLED_APPS)
            } else {
                // 系统没有这项运行时权限，只能让用户去设置里处理
                openAppSettings()
            }
        }
        LaunchedEffect(agreed) {
            if (agreed && AppRepository.needsInstalledAppsPermission(context)) {
                permissionLauncher.launch(AppRepository.GET_INSTALLED_APPS)
            }
        }
        // 从系统设置里改完权限回来时，没有权限就重新读取一次
        LifecycleResumeEffect(noPermission) {
            if (noPermission) reloadKey++
            onPauseOrDispose {}
        }

        // 列表状态提升到这里，从详情页返回时保持滚动位置与搜索内容
        val listState = rememberLazyListState()
        var query by rememberSaveable { mutableStateOf("") }

        // 页面栈：由 miuix-nav 的 NavDisplay 负责 HyperOS 转场、侧滑返回和预测性返回
        val backStack = remember { navBackStackOf(Route.Main) }
        // 主页两个标签放在可左右滑动的分页里：0 = 应用，1 = 设置
        val pagerState = rememberPagerState { 2 }
        val scope = rememberCoroutineScope()

        // 在"设置"标签按返回，先回到"应用"标签
        BackHandler(enabled = backStack.size == 1 && pagerState.currentPage != 0) {
            scope.launch { pagerState.animateScrollToPage(0) }
        }

        // 液态玻璃底栏模糊的是分页内容；模糊依赖 Android 13+，低版本退回纯色胶囊
        val backdrop = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) rememberLayerBackdrop() else null

        NavDisplay(
            backStack = backStack,
            onBack = {
                if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) else activity?.finish()
            },
        ) {
            entry<Route.Main> {
                Scaffold(
                    bottomBar = {
                        CapsuleBottomBar(
                            backdrop = backdrop,
                            selectedTab = pagerState.targetPage,
                            onTabSelected = { scope.launch { pagerState.animateScrollToPage(it) } },
                        )
                    },
                ) { padding ->
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier)
                            .background(MiuixTheme.colorScheme.surface),
                        beyondViewportPageCount = 1,
                        overscrollEffect = null,
                    ) { page ->
                        when (page) {
                            0 -> AppListScreen(
                                apps = apps,
                                noPermission = noPermission,
                                refreshing = refreshing,
                                onRefresh = {
                                    refreshing = true
                                    reloadKey++
                                },
                                onGrantPermission = onGrantPermission,
                                query = query,
                                onQueryChange = { query = it },
                                showSystemApps = showSystemApps,
                                onShowSystemAppsChange = {
                                    showSystemApps = it
                                    Prefs.setShowSystemApps(context, it)
                                },
                                sortMode = sortMode,
                                onSortModeChange = {
                                    sortMode = it
                                    Prefs.setSortMode(context, it)
                                },
                                listState = listState,
                                onAppClick = { backStack.add(Route.Detail(it.packageName)) },
                                bottomPadding = padding.calculateBottomPadding(),
                            )
                            else -> SettingsScreen(
                                onOpenPolicy = { backStack.add(Route.Policy) },
                                onRevokeConsent = {
                                    Prefs.setAgreed(context, false)
                                    agreed = false
                                    // Android 13+ 可在进程结束时撤回运行时权限
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        runCatching { context.revokeSelfPermissionOnKill(AppRepository.GET_INSTALLED_APPS) }
                                    }
                                },
                                bottomPadding = padding.calculateBottomPadding(),
                            )
                        }
                    }
                }
            }
            entry<Route.Detail> { route ->
                AppDetailScreen(
                    packageName = route.packageName,
                    label = apps?.firstOrNull { it.packageName == route.packageName }?.label ?: route.packageName,
                    onBack = { backStack.removeAt(backStack.lastIndex) },
                )
            }
            entry<Route.Policy> {
                PrivacyPolicyScreen(onBack = { backStack.removeAt(backStack.lastIndex) })
            }
        }


        // 首次使用（或撤回同意后）弹窗；查看隐私政策页时先收起，返回后再弹出
        PrivacyDialog(
            show = !agreed && backStack.lastOrNull() != Route.Policy,
            onAgree = {
                Prefs.setAgreed(context, true)
                agreed = true
            },
            onDisagree = { activity?.finish() },
            onOpenPolicy = { if (backStack.lastOrNull() != Route.Policy) backStack.add(Route.Policy) },
        )
    }
}
