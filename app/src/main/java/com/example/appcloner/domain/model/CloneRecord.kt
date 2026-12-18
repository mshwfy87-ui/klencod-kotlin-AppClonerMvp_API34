package com.example.appcloner.domain.model

data class CloneRecord(
    val id: Long = 0,
    val sourcePackageName: String,
    val clonedPackageName: String,
    val displayName: String,
    val strategyType: CloneStrategyType,
    val status: CloneStatus,
    val sandboxPath: String?,
    val createdAtMillis: Long = System.currentTimeMillis()
)
