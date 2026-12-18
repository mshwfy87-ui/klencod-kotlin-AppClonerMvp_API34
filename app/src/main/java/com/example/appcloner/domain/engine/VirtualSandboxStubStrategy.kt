package com.example.appcloner.domain.engine

import com.example.appcloner.domain.model.CloneProgress
import com.example.appcloner.domain.model.CloneStrategyType
import com.example.appcloner.domain.model.InstalledApp
import com.example.appcloner.domain.model.InspectionReport
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.File

/**
 * هيكل أولي لإنشاء مسارات بيانات مستقلة لكل نسخة داخل مساحة التطبيق (Scoped Storage).
 */
class VirtualSandboxStubStrategy : CloneStrategy {
    override val type: CloneStrategyType = CloneStrategyType.VIRTUAL_SANDBOX_STUB

    override fun clone(
        app: InstalledApp,
        report: InspectionReport,
        targetSuffix: String,
        outputBaseDir: String
    ): Flow<CloneProgress> = flow {
        val instanceDir = File(outputBaseDir, "sandbox/${app.packageName}/$targetSuffix")

        emit(CloneProgress("تهيئة المساحة الافتراضية", 25, "إنشاء مجلدات العزل للنسخة"))
        File(instanceDir, "files").mkdirs()
        File(instanceDir, "cache").mkdirs()
        File(instanceDir, "shared_prefs").mkdirs()
        File(instanceDir, "databases").mkdirs()
        delay(450)

        emit(
            CloneProgress(
                "ربط مسارات البيانات",
                65,
                "تم تسجيل ملف تعريف النسخة داخل: ${instanceDir.absolutePath}"
            )
        )
        delay(450)

        emit(
            CloneProgress(
                "جاهز للمحاكاة",
                100,
                "تم إنشاء بيئة بيانات مستقلة (Stub). تشغيل كود خارجي فعلي يتطلب محرك عزل عمليات متقدم."
            )
        )
    }
}
