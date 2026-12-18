package com.example.appcloner.domain.usecase

import com.example.appcloner.domain.model.InstalledApp
import com.example.appcloner.domain.repository.AppRepository

class GetInstalledAppsUseCase(
    private val repository: AppRepository
) {
    suspend operator fun invoke(includeSystemApps: Boolean): List<InstalledApp> {
        return repository.getInstalledApps(includeSystemApps)
    }
}
