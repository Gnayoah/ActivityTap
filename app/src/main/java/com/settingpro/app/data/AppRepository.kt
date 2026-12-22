package com.settingpro.app.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppInfo(
    val label: String,
    val packageName: String,
    val isSystem: Boolean,
)

data class AppDetail(
    val versionName: String?,
    val activities: List<ActivityEntry>,
)

data class ActivityEntry(
    /** 完整类名，如 com.android.settings.Settings$WifiSettingsActivity */
    val name: String,
    val exported: Boolean,
    val enabled: Boolean,
) {
    val shortName: String get() = name.substringAfterLast('.')
}

object AppRepository {

    suspend fun loadApps(context: Context): List<AppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        pm.getInstalledApplications(PackageManager.MATCH_DISABLED_COMPONENTS)
            .map {
                AppInfo(
                    label = it.loadLabel(pm).toString(),
                    packageName = it.packageName,
                    isSystem = it.flags and ApplicationInfo.FLAG_SYSTEM != 0,
                )
            }
            .sortedWith(compareBy<AppInfo> { it.isSystem }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.label })
    }

    suspend fun loadDetail(context: Context, packageName: String): AppDetail = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val flags = PackageManager.GET_ACTIVITIES or PackageManager.MATCH_DISABLED_COMPONENTS
        val info = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, flags)
            }
        }.getOrNull()
        AppDetail(
            versionName = info?.versionName,
            activities = info?.activities.orEmpty()
                .map { ActivityEntry(name = it.name, exported = it.exported, enabled = it.enabled) }
                .sortedWith(compareByDescending<ActivityEntry> { it.exported }.thenBy { it.name }),
        )
    }

    /** 尝试启动指定活动，返回失败原因（成功时为 null）。 */
    fun launch(context: Context, packageName: String, activity: String): String? = try {
        context.startActivity(
            Intent(Intent.ACTION_MAIN)
                .setClassName(packageName, activity)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
        null
    } catch (e: SecurityException) {
        "没有权限启动该活动"
    } catch (e: Exception) {
        "启动失败：${e.javaClass.simpleName}"
    }
}
