package com.example.appcloner.domain.model

import android.graphics.drawable.Drawable

data class InstalledApp(
    val appName: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val icon: Drawable?,
    val isSystemApp: Boolean,
    val isSplitApk: Boolean,
    val sourceDir: String,
    val splitSourceDirs: List<String> = emptyList()
)
