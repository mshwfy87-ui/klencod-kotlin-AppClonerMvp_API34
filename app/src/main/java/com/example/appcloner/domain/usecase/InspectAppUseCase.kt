package com.example.appcloner.domain.usecase

import com.example.appcloner.domain.model.InstalledApp
import com.example.appcloner.domain.model.InspectionReport
import com.example.appcloner.domain.repository.AppRepository

class InspectAppUseCase(
    private val repository: AppRepository
) {
    suspend operator fun invoke(app: InstalledApp): InspectionReport {
        return repository.inspectApp(app)
    }
}
