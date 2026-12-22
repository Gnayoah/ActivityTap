package com.gnayoah.activitytap.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.StringRes
import com.gnayoah.activitytap.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppInfo(
    val label: String,
    val packageName: String,
    val isSystem: Boolean,
    val firstInstallTime: Long,
    val lastUpdateTime: Long,
)

/** 应用列表排序方式。 */
enum class SortMode(@StringRes val label: Int) {
    NAME(R.string.sort_name),
    INSTALL_TIME(R.string.sort_install_time),
    UPDATE_TIME(R.string.sort_update_time),
    ;

    /** 名称按字母升序；时间按从新到旧。 */
    val comparator: Comparator<AppInfo>
        get() = when (this) {
            NAME -> compareBy(String.CASE_INSENSITIVE_ORDER) { it.label }
            INSTALL_TIME -> compareByDescending { it.firstInstallTime }
            UPDATE_TIME -> compareByDescending { it.lastUpdateTime }
        }
}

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

    /** 小米 HyperOS / MIUI 的"获取应用列表"权限，其他系统上不存在。 */
    const val GET_INSTALLED_APPS = "com.android.permission.GET_INSTALLED_APPS"

    /** 当前系统定义了该权限且尚未授予时返回 true。 */
    fun needsInstalledAppsPermission(context: Context): Boolean {
        val defined = runCatching { context.packageManager.getPermissionInfo(GET_INSTALLED_APPS, 0) }.isSuccess
        return defined && context.checkSelfPermission(GET_INSTALLED_APPS) != PackageManager.PERMISSION_GRANTED
    }

    suspend fun loadApps(context: Context): List<AppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val flags = PackageManager.MATCH_DISABLED_COMPONENTS
        val packages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getInstalledPackages(flags)
        }
        packages.mapNotNull { info ->
            val app = info.applicationInfo ?: return@mapNotNull null
            AppInfo(
                label = app.loadLabel(pm).toString(),
                packageName = info.packageName,
                isSystem = app.flags and ApplicationInfo.FLAG_SYSTEM != 0,
                firstInstallTime = info.firstInstallTime,
                lastUpdateTime = info.lastUpdateTime,
            )
        }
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
        context.getString(R.string.launch_no_permission)
    } catch (e: Exception) {
        context.getString(R.string.launch_failed, e.javaClass.simpleName)
    }
}
