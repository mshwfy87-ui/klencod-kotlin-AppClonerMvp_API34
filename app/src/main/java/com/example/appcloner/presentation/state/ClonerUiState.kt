package com.example.appcloner.presentation.state

import com.example.appcloner.domain.model.CloneProgress
import com.example.appcloner.domain.model.InstalledApp
import com.example.appcloner.domain.model.InspectionReport

data class ClonerUiState(
    val isLoadingApps: Boolean = false,
    val searchQuery: String = "",
    val showSystemApps: Boolean = false,
    val apps: List<InstalledApp> = emptyList(),
    val selectedApp: InstalledApp? = null,
    val inspectionReport: InspectionReport? = null,
    val isInspecting: Boolean = false,
    val showProgressDialog: Boolean = false,
    val activeProgress: CloneProgress? = null,
    val isCloning: Boolean = false,
    val errorMessage: String? = null
) {
    val filteredApps: List<InstalledApp>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return apps
            return apps.filter {
                it.appName.lowercase().contains(q) || it.packageName.lowercase().contains(q)
            }
        }
}
