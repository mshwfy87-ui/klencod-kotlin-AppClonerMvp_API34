package com.example.appcloner.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clone_records")
data class CloneRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourcePackageName: String,
    val clonedPackageName: String,
    val displayName: String,
    val strategyType: String,
    val status: String,
    val sandboxPath: String?,
    val createdAtMillis: Long
)
