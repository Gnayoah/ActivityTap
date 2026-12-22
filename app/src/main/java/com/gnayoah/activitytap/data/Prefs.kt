package com.gnayoah.activitytap.data

import android.content.Context
import androidx.core.content.edit

/** 本地偏好设置。 */
object Prefs {
    private const val NAME = "settings"
    private const val KEY_AGREED = "privacy_agreed"
    private const val KEY_SHOW_SYSTEM = "show_system_apps"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_SORT = "sort_mode"

    private fun sp(context: Context) = context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun isAgreed(context: Context) = sp(context).getBoolean(KEY_AGREED, false)
    fun setAgreed(context: Context, agreed: Boolean) = sp(context).edit { putBoolean(KEY_AGREED, agreed) }

    fun showSystemApps(context: Context) = sp(context).getBoolean(KEY_SHOW_SYSTEM, false)
    fun setShowSystemApps(context: Context, show: Boolean) = sp(context).edit { putBoolean(KEY_SHOW_SYSTEM, show) }

    fun sortMode(context: Context): SortMode =
        runCatching { SortMode.valueOf(sp(context).getString(KEY_SORT, null) ?: "") }.getOrDefault(SortMode.NAME)
    fun setSortMode(context: Context, mode: SortMode) = sp(context).edit { putString(KEY_SORT, mode.name) }

    /** 仅 Android 12 及以下使用；13+ 由系统的按应用语言保存。 */
    fun language(context: Context): String = sp(context).getString(KEY_LANGUAGE, "") ?: ""
    fun setLanguage(context: Context, tag: String) = sp(context).edit(commit = true) { putString(KEY_LANGUAGE, tag) }
}
