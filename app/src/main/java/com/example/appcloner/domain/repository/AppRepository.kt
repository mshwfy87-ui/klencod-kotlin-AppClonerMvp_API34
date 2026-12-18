package com.example.appcloner.domain.repository

import com.example.appcloner.data.local.entity.CloneLogEntity
import com.example.appcloner.domain.model.CloneRecord
import com.example.appcloner.domain.model.CloneStatus
import com.example.appcloner.domain.model.InstalledApp
import com.example.appcloner.domain.model.InspectionReport
import kotlinx.coroutines.flow.Flow

interface AppRepository {
    suspend fun getInstalledApps(includeSystemApps: Boolean): List<InstalledApp>
    suspend fun inspectApp(app: InstalledApp): InspectionReport
    fun observeCloneRecords(): Flow<List<CloneRecord>>
    fun observeLogs(recordId: Long): Flow<List<CloneLogEntity>>
    suspend fun createCloneRecord(record: CloneRecord): Long
    suspend fun updateCloneStatus(recordId: Long, status: CloneStatus)
    suspend fun addCloneLog(recordId: Long, message: String, level: String)
}
