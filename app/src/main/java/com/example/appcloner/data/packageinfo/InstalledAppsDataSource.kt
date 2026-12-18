package com.example.appcloner.data.packageinfo

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.example.appcloner.domain.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledAppsDataSource(private val context: Context) {

    suspend fun loadInstalledApps(includeSystemApps: Boolean = false): List<InstalledApp> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val packages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getInstalledPackages(0)
            }

            packages.mapNotNull { pkgInfo ->
                val appInfo = pkgInfo.applicationInfo ?: return@mapNotNull null
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                if (!includeSystemApps && isSystem) return@mapNotNull null

                val splitDirs = appInfo.splitSourceDirs?.toList().orEmpty()
                val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    pkgInfo.longVersionCode
                } else {
                    @Suppress("DEPRECATION")
                    pkgInfo.versionCode.toLong()
                }

                InstalledApp(
                    appName = appInfo.loadLabel(pm).toString(),
                    packageName = pkgInfo.packageName,
                    versionName = pkgInfo.versionName ?: "N/A",
                    versionCode = versionCode,
                    icon = appInfo.loadIcon(pm),
                    isSystemApp = isSystem,
                    isSplitApk = splitDirs.isNotEmpty(),
                    sourceDir = appInfo.sourceDir,
                    splitSourceDirs = splitDirs
                )
            }.sortedBy { it.appName.lowercase() }
        }
}
