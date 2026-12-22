package com.gnayoah.activitytap.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.gnayoah.activitytap.R
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.window.WindowDialog

/**
 * 首次使用（或撤回同意后）的弹窗：应用图标、欢迎语和说明；
 * 按钮上方一行文字带《隐私政策》链接，点开进入单独的隐私政策页。必须选择同意或不同意。
 */
@Composable
fun PrivacyDialog(show: Boolean, onAgree: () -> Unit, onDisagree: () -> Unit, onOpenPolicy: () -> Unit) {
    val context = LocalContext.current
    WindowDialog(show = show, onDismissRequest = null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AppIcon(packageName = context.packageName, size = 64.dp)
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.welcome_title),
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.consent_body),
                style = MiuixTheme.textStyles.body1,
                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                textAlign = TextAlign.Center,
            )
        }

        val linkColor = MiuixTheme.colorScheme.primary
        val prefix = stringResource(R.string.consent_read_prefix)
        val link = stringResource(R.string.consent_link)
        val suffix = stringResource(R.string.consent_read_suffix)
        Text(
            text = buildAnnotatedString {
                append(prefix)
                withLink(
                    LinkAnnotation.Clickable(
                        tag = "policy",
                        styles = TextLinkStyles(SpanStyle(color = linkColor)),
                    ) { onOpenPolicy() },
                ) { append(link) }
                append(suffix)
            },
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 20.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TextButton(text = stringResource(R.string.disagree), onClick = onDisagree, modifier = Modifier.weight(1f))
            TextButton(
                text = stringResource(R.string.agree),
                onClick = onAgree,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.textButtonColorsPrimary(),
            )
        }
    }
}
