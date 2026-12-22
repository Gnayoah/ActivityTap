package com.gnayoah.activitytap.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import top.yukonga.miuix.kmp.basic.InputField
import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.core.content.getSystemService
import com.gnayoah.activitytap.R
import com.gnayoah.activitytap.data.ActivityEntry
import com.gnayoah.activitytap.data.AppDetail
import com.gnayoah.activitytap.data.AppRepository
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical

@Composable
fun AppDetailScreen(
    packageName: String,
    label: String,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior()
    val versionText = stringResource(R.string.version_fmt)
    val detail by produceState<AppDetail?>(null, packageName) {
        value = AppRepository.loadDetail(context, packageName)
    }
    // 按活动类名搜索（不区分大小写）
    var query by rememberSaveable { mutableStateOf("") }

    fun copy(text: String) {
        context.getSystemService<ClipboardManager>()
            ?.setPrimaryClip(ClipData.newPlainText("activity", text))
        Toast.makeText(context, context.getString(R.string.copied), Toast.LENGTH_SHORT).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = label,
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.padding(start = 16.dp)) {
                        Icon(imageVector = rememberSymbol(MiuixIcons.Symbol.Back), contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        val d = detail
        if (d == null) {
            CenterLoading(Modifier.padding(padding))
            return@Scaffold
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .overScrollVertical()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(top = padding.calculateTopPadding()),
            overscrollEffect = null,
        ) {
            item(key = "header") {
                Card(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    BasicComponent(
                        title = label,
                        summary = buildString {
                            append(packageName)
                            d.versionName?.let { append("\n").append(versionText.format(it)) }
                        },
                        startAction = { AppIcon(packageName, Modifier.padding(end = 12.dp), size = 52.dp) },
                        endActions = { CopyButton { copy(packageName) } },
                    )
                }
            }
            item(key = "search") {
                InputField(
                    query = query,
                    onQueryChange = { query = it },
                    onSearch = {},
                    expanded = false,
                    onExpandedChange = {},
                    label = stringResource(R.string.search_activity_hint),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
            item(key = "title") {
                SmallTitle(text = stringResource(R.string.activities_title, d.activities.size))
            }
            val q = query.trim()
            val shown = if (q.isEmpty()) d.activities else d.activities.filter { it.name.contains(q, ignoreCase = true) }
            if (d.activities.isEmpty()) {
                item(key = "empty") { EmptyHint(stringResource(R.string.no_activities)) }
            } else if (shown.isEmpty()) {
                item(key = "no_match") { EmptyHint(stringResource(R.string.no_match)) }
            }
            itemsIndexed(shown, key = { _, a -> a.name }) { index, activity ->
                ActivityItem(
                    activity = activity,
                    modifier = Modifier.cardGroupItem(index, shown.size),
                    onClick = {
                        AppRepository.launch(context, packageName, activity.name)?.let {
                            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onCopy = { copy(activity.name) },
                )
            }
            item(key = "bottom") {
                Spacer(Modifier.height(12.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()))
            }
        }
    }
}

@Composable
private fun ActivityItem(
    activity: ActivityEntry,
    modifier: Modifier,
    onClick: () -> Unit,
    onCopy: () -> Unit,
) {
    BasicComponent(
        modifier = modifier,
        onClick = onClick,
        endActions = { CopyButton(onCopy) },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = activity.shortName,
                style = MiuixTheme.textStyles.headline1,
                color = MiuixTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (!activity.exported) Tag(stringResource(R.string.not_exported))
            if (!activity.enabled) Tag(stringResource(R.string.disabled))
        }
        Column {
            Text(
                text = activity.name,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )
        }
    }
}

@Composable
private fun Tag(text: String) {
    Text(
        text = text,
        style = MiuixTheme.textStyles.footnote2,
        color = MiuixTheme.colorScheme.onSurfaceVariantActions,
        modifier = Modifier.padding(start = 6.dp),
    )
}

@Composable
private fun CopyButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = rememberSymbol(MiuixIcons.Symbol.Copy),
            contentDescription = stringResource(R.string.copy),
            tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
        )
    }
}
