package com.example.appcloner.domain.engine

import com.example.appcloner.domain.model.CloneProgress
import com.example.appcloner.domain.model.CloneStrategyType
import com.example.appcloner.domain.model.InstalledApp
import com.example.appcloner.domain.model.InspectionReport
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * مسار تعليمي يوضح مراحل تجهيز حزمة تجريبية غير محمية (بدون أي شفرات لتجاوز الحماية).
 */
class RepackagePipelineStrategy : CloneStrategy {
    override val type: CloneStrategyType = CloneStrategyType.REPACKAGE_PIPELINE

    override fun clone(
        app: InstalledApp,
        report: InspectionReport,
        targetSuffix: String,
        outputBaseDir: String
    ): Flow<CloneProgress> = flow {
        if (!report.canProceedWithRepackage) {
            throw IllegalStateException(
                "تعذّر إكمال المسار: ${report.warnings.joinToString(" | ")}"
            )
        }

        val targetPackage = "${app.packageName}.$targetSuffix"

        emit(CloneProgress("التحقق من الحزمة", 15, "قراءة ملف APK الأساسي: ${app.sourceDir}"))
        delay(450)

        emit(
            CloneProgress(
                "تجهيز بيئة العمل المعزولة",
                35,
                "نسخ الحزمة إلى مساحة التطبيق الداخلية (Scoped Storage): $outputBaseDir/$targetPackage"
            )
        )
        delay(550)

        emit(
            CloneProgress(
                "تحديث بيانات الحزمة (تجريبي)",
                65,
                "خطة تعديل المعرّف إلى: $targetPackage وتعديل authorities لتجنب التعارض"
            )
        )
        delay(600)

        emit(
            CloneProgress(
                "المحاذاة والتوقيع التجريبي",
                90,
                "تجهيز خطوة zipalign والتوقيع بمفتاح التطوير المحلي (v2/v3 Debug Keystore)"
            )
        )
        delay(500)

        emit(CloneProgress("اكتمل التجهيز", 100, "المخرجات التخطيطية جاهزة داخل مجلد التطبيق الخاص"))
    }
}
