package com.example.appcloner.domain.model

data class InspectionReport(
    val packageName: String,
    val requestedPermissions: List<String>,
    val supportedAbis: List<String>,
    val isSplitApk: Boolean,
    val signingSchemeSummary: String,
    val warnings: List<String>,
    val canProceedWithRepackage: Boolean
)
