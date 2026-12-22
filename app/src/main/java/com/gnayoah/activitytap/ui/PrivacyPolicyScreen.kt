package com.gnayoah.activitytap.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gnayoah.activitytap.R
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.overScrollVertical

/** 隐私政策各节：标题、正文。 */
private val PolicySections = listOf(
    R.string.policy_intro_title to R.string.policy_intro,
    R.string.policy_access_title to R.string.policy_access,
    R.string.policy_use_title to R.string.policy_use,
    R.string.policy_store_title to R.string.policy_store,
    R.string.policy_perm_title to R.string.policy_perm,
    R.string.policy_risk_title to R.string.policy_risk,
    R.string.policy_rights_title to R.string.policy_rights,
    R.string.policy_update_title to R.string.policy_update,
    R.string.policy_contact_title to R.string.policy_contact,
)

/** 隐私政策单页，纯文本排版。 */
@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    val scrollBehavior = MiuixScrollBehavior()
    Scaffold(
        topBar = {
            TopAppBar(
                title = stringResource(R.string.privacy_policy),
                subtitle = stringResource(R.string.policy_updated, stringResource(R.string.policy_date)),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.padding(start = 16.dp)) {
                        Icon(imageVector = rememberSymbol(MiuixIcons.Symbol.Back), contentDescription = stringResource(R.string.back))
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .overScrollVertical()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(top = padding.calculateTopPadding(), start = 28.dp, end = 28.dp),
            overscrollEffect = null,
        ) {
            items(PolicySections, key = { it.first }) { (title, body) ->
                Text(
                    text = stringResource(title),
                    style = MiuixTheme.textStyles.headline1,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 20.dp, bottom = 8.dp),
                )
                Text(
                    text = stringResource(body),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceSecondary,
                )
            }
            item(key = "bottom") {
                Spacer(Modifier.height(24.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()))
            }
        }
    }
}

