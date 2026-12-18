package com.example.appcloner.domain.model

data class CloneProgress(
    val stepTitle: String,
    val progressPercent: Int,
    val logMessage: String
)
