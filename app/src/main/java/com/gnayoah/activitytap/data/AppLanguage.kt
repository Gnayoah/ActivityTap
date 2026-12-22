package com.gnayoah.activitytap.data

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.annotation.StringRes
import com.gnayoah.activitytap.R
import java.util.Locale

/** 应用内语言。tag 为空表示跟随系统。 */
enum class AppLanguage(val tag: String, @StringRes val label: Int) {
    SYSTEM("", R.string.lang_system),
    ZH("zh-CN", R.string.lang_zh),
    EN("en", R.string.lang_en),
    ;

    companion object {
        fun current(context: Context): AppLanguage {
            val tag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.getSystemService(LocaleManager::class.java).applicationLocales.toLanguageTags()
            } else {
                Prefs.language(context)
            }
            return when {
                tag.isEmpty() -> SYSTEM
                tag.startsWith("zh") -> ZH
                tag.startsWith("en") -> EN
                else -> SYSTEM
            }
        }

        /** 切换语言。13+ 交给系统（会自动重建界面），12 及以下保存后手动重建。 */
        fun apply(activity: Activity, language: AppLanguage) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                activity.getSystemService(LocaleManager::class.java).applicationLocales =
                    LocaleList.forLanguageTags(language.tag)
            } else {
                Prefs.setLanguage(activity, language.tag)
                activity.recreate()
            }
        }

        /** Android 12 及以下在 attachBaseContext 中套用保存的语言。 */
        fun wrap(base: Context): Context {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return base
            val tag = Prefs.language(base)
            if (tag.isEmpty()) return base
            val config = Configuration(base.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }
            return base.createConfigurationContext(config)
        }
    }
}
