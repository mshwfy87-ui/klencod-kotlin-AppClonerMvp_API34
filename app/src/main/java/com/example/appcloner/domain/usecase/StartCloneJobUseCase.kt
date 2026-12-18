package com.example.appcloner.domain.usecase

import com.example.appcloner.domain.engine.CloneStrategy
import com.example.appcloner.domain.model.CloneProgress
import com.example.appcloner.domain.model.CloneStrategyType
import com.example.appcloner.domain.model.InstalledApp
import com.example.appcloner.domain.model.InspectionReport
import kotlinx.coroutines.flow.Flow

class StartCloneJobUseCase(
    private val strategies: Map<CloneStrategyType, CloneStrategy>
) {
    operator fun invoke(
        strategyType: CloneStrategyType,
        app: InstalledApp,
        report: InspectionReport,
        targetSuffix: String,
        outputBaseDir: String
    ): Flow<CloneProgress> {
        val strategy = strategies[strategyType]
            ?: throw IllegalArgumentException("استراتيجية غير مدعومة: $strategyType")
        return strategy.clone(
            app = app,
            report = report,
            targetSuffix = targetSuffix,
            outputBaseDir = outputBaseDir
        )
    }
}
