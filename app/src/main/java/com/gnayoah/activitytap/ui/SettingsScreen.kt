package com.gnayoah.activitytap.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gnayoah.activitytap.R
import com.gnayoah.activitytap.data.AppLanguage
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.DropdownArrowEndAction
import top.yukonga.miuix.kmp.basic.DropdownImpl
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.ListPopupColumn
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.PopupPositionProvider
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical
import top.yukonga.miuix.kmp.window.WindowDialog
import top.yukonga.miuix.kmp.window.WindowListPopup

@Composable
fun SettingsScreen(
    onOpenPolicy: () -> Unit,
    onRevokeConsent: () -> Unit,
    /** 底部悬浮导航栏占用的高度，列表底部留出这段空间 */
    bottomPadding: Dp,
) {
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()
    val versionName = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull()
    }
    var showRevokeDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = stringResource(R.string.tab_settings), scrollBehavior = scrollBehavior) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .background(MiuixTheme.colorScheme.surface)
                .overScrollVertical()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = bottomPadding),
            overscrollEffect = null,
        ) {
            item(key = "general") {
                SmallTitle(text = stringResource(R.string.section_general))
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    LanguageItem()
                }
            }
            item(key = "privacy") {
                SmallTitle(text = stringResource(R.string.section_privacy))
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    ArrowPreference(
                        title = stringResource(R.string.privacy_policy),
                        onClick = onOpenPolicy,
                    )
                    ArrowPreference(
                        title = stringResource(R.string.revoke_consent),
                        onClick = { showRevokeDialog = true },
                    )
                }
            }
            item(key = "about") {
                SmallTitle(text = stringResource(R.string.section_about))
                Card(modifier = Modifier.padding(horizontal = 12.dp)) {
                    // 版本号与标题同一行，显示在右侧
                    BasicComponent(
                        title = stringResource(R.string.version),
                        endActions = {
                            Text(
                                text = versionName ?: stringResource(R.string.unknown),
                                style = MiuixTheme.textStyles.body2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                            )
                        },
                    )
                    // 项目仓库，用浏览器打开
                    ArrowPreference(
                        title = stringResource(R.string.github),
                        summary = GITHUB_REPO,
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_URL)))
                            }
                        },
                    )
                }
            }
        }
    }

    WindowDialog(
        show = showRevokeDialog,
        title = stringResource(R.string.revoke_confirm_title),
        summary = stringResource(R.string.revoke_confirm_message),
        onDismissRequest = { showRevokeDialog = false },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TextButton(
                text = stringResource(R.string.cancel),
                onClick = { showRevokeDialog = false },
                modifier = Modifier.weight(1f),
            )
            TextButton(
                text = stringResource(R.string.revoke),
                onClick = {
                    showRevokeDialog = false
                    onRevokeConsent()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.textButtonColorsPrimary(),
            )
        }
    }
}

/** 语言切换：跟随系统 / 简体中文 / English。 */
@Composable
private fun LanguageItem() {
    val activity = LocalActivity.current
    val context = LocalContext.current
    // 语言变化不再重建界面，以 configuration 为 key 重新读取当前语言
    val configuration = LocalConfiguration.current
    val current = remember(configuration) { AppLanguage.current(context) }
    var expanded by remember { mutableStateOf(false) }
    val options = AppLanguage.entries

    Box {
        BasicComponent(
            title = stringResource(R.string.language),
            holdDownState = expanded,
            endActions = {
                Text(
                    text = stringResource(current.label),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceVariantActions,
                    modifier = Modifier.padding(end = 8.dp),
                )
                DropdownArrowEndAction(actionColor = MiuixTheme.colorScheme.onSurfaceVariantActions)
            },
            onClick = { expanded = true },
        )
        WindowListPopup(
            show = expanded,
            alignment = PopupPositionProvider.Align.End,
            onDismissRequest = { expanded = false },
        ) {
            ListPopupColumn {
                options.forEachIndexed { index, language ->
                    DropdownImpl(
                        text = stringResource(language.label),
                        optionSize = options.size,
                        isSelected = language == current,
                        index = index,
                        onSelectedIndexChange = {
                            expanded = false
                            if (language != current && activity != null) AppLanguage.apply(activity, language)
                        },
                    )
                }
            }
        }
    }
}

private const val GITHUB_REPO = "Gnayoah/ActivityTap"
private const val GITHUB_URL = "https://github.com/$GITHUB_REPO"

