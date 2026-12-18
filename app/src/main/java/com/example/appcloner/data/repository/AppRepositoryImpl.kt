package com.example.appcloner.data.repository

import com.example.appcloner.data.local.CloneRecordDao
import com.example.appcloner.data.local.entity.CloneLogEntity
import com.example.appcloner.data.local.entity.CloneRecordEntity
import com.example.appcloner.data.packageinfo.ApkInspectorDataSource
import com.example.appcloner.data.packageinfo.InstalledAppsDataSource
import com.example.appcloner.domain.model.CloneRecord
import com.example.appcloner.domain.model.CloneStatus
import com.example.appcloner.domain.model.CloneStrategyType
import com.example.appcloner.domain.model.InstalledApp
import com.example.appcloner.domain.model.InspectionReport
import com.example.appcloner.domain.repository.AppRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AppRepositoryImpl(
    private val installedAppsDataSource: InstalledAppsDataSource,
    private val apkInspectorDataSource: ApkInspectorDataSource,
    private val dao: CloneRecordDao
) : AppRepository {

    override suspend fun getInstalledApps(includeSystemApps: Boolean): List<InstalledApp> {
        return installedAppsDataSource.loadInstalledApps(includeSystemApps)
    }

    override suspend fun inspectApp(app: InstalledApp): InspectionReport {
        return apkInspectorDataSource.inspect(app)
    }

    override fun observeCloneRecords(): Flow<List<CloneRecord>> {
        return dao.observeAllRecords().map { list ->
            list.map { entity ->
                CloneRecord(
                    id = entity.id,
                    sourcePackageName = entity.sourcePackageName,
                    clonedPackageName = entity.clonedPackageName,
                    displayName = entity.displayName,
                    strategyType = CloneStrategyType.valueOf(entity.strategyType),
                    status = CloneStatus.valueOf(entity.status),
                    sandboxPath = entity.sandboxPath,
                    createdAtMillis = entity.createdAtMillis
                )
            }
        }
    }

    override fun observeLogs(recordId: Long): Flow<List<CloneLogEntity>> {
        return dao.observeLogsForRecord(recordId)
    }

    override suspend fun createCloneRecord(record: CloneRecord): Long {
        return dao.insertRecord(
            CloneRecordEntity(
                sourcePackageName = record.sourcePackageName,
                clonedPackageName = record.clonedPackageName,
                displayName = record.displayName,
                strategyType = record.strategyType.name,
                status = record.status.name,
                sandboxPath = record.sandboxPath,
                createdAtMillis = record.createdAtMillis
            )
        )
    }

    override suspend fun updateCloneStatus(recordId: Long, status: CloneStatus) {
        dao.updateStatus(recordId, status.name)
    }

    override suspend fun addCloneLog(recordId: Long, message: String, level: String) {
        dao.insertLog(
            CloneLogEntity(
                recordId = recordId,
                message = message,
                level = level
            )
        )
    }
}
