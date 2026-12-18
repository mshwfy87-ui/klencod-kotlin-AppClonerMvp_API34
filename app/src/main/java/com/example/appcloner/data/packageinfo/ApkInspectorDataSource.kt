package com.example.appcloner.data.packageinfo

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.example.appcloner.domain.model.InstalledApp
import com.example.appcloner.domain.model.InspectionReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.zip.ZipFile

class ApkInspectorDataSource(private val context: Context) {

    suspend fun inspect(app: InstalledApp): InspectionReport = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_PERMISSIONS or PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_PERMISSIONS or PackageManager.GET_SIGNATURES
        }

        val pkgInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(app.packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(app.packageName, flags)
        }

        val permissions = pkgInfo.requestedPermissions?.toList().orEmpty()
        val abis = detectAbisFromApk(app.sourceDir, app.splitSourceDirs)
        val signingSummary = extractSigningSummary(pkgInfo)

        val warnings = buildList {
            if (app.isSplitApk) {
                add("الحزمة بنظام Split APK / App Bundle (${app.splitSourceDirs.size + 1} ملفات).")
            }
            if (abis.isNotEmpty()) {
                add("يتضمن مكتبات أصلية (Native Libraries): ${abis.joinToString(", ")}.")
            }
            if (signingSummary.contains("مفاتيح متعددة") || signingSummary.contains("Key Rotation")) {
                add("مؤشر قيود توقيع قد يمنع إعادة التثبيت بعد أي تعديل.")
            }
            if (app.isSystemApp) {
                add("تطبيق نظام: يُنصح بعدم محاولة تعديله.")
            }
        }

        val canProceed = !app.isSystemApp && !app.isSplitApk

        InspectionReport(
            packageName = app.packageName,
            requestedPermissions = permissions,
            supportedAbis = abis,
            isSplitApk = app.isSplitApk,
            signingSchemeSummary = signingSummary,
            warnings = warnings,
            canProceedWithRepackage = canProceed
        )
    }

    private fun detectAbisFromApk(baseApk: String, splitApks: List<String>): List<String> {
        val detected = linkedSetOf<String>()
        val targets = listOf(baseApk) + splitApks
        val abiRegex = Regex("^lib/([^/]+)/.+\\.so$")

        targets.forEach { path ->
            runCatching {
                ZipFile(path).use { zip ->
                    val entries = zip.entries()
                    while (entries.hasMoreElements()) {
                        val name = entries.nextElement().name
                        abiRegex.find(name)?.groupValues?.getOrNull(1)?.let { detected.add(it) }
                    }
                }
            }
        }
        return detected.toList()
    }

    private fun extractSigningSummary(pkgInfo: PackageInfo): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = pkgInfo.signingInfo
            when {
                signingInfo == null -> "غير متوفر"
                signingInfo.hasMultipleSigners() -> "مفاتيح متعددة (Multiple Signers)"
                signingInfo.hasPastSigningCertificates() -> "تدوير مفاتيح (Key Rotation)"
                else -> "شهادة توقيع واحدة (v2/v3 مدعوم)"
            }
        } else {
            @Suppress("DEPRECATION")
            val count = pkgInfo.signatures?.size ?: 0
            "عدد التوقيعات (API قديم): $count"
        }
    }
}
