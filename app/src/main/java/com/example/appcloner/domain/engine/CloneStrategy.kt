package com.example.appcloner.domain.engine

import com.example.appcloner.domain.model.CloneProgress
import com.example.appcloner.domain.model.CloneStrategyType
import com.example.appcloner.domain.model.InstalledApp
import com.example.appcloner.domain.model.InspectionReport
import kotlinx.coroutines.flow.Flow

interface CloneStrategy {
    val type: CloneStrategyType

    fun clone(
        app: InstalledApp,
        report: InspectionReport,
        targetSuffix: String,
        outputBaseDir: String
    ): Flow<CloneProgress>
}
