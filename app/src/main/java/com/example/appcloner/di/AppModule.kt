package com.example.appcloner.di

import android.content.Context
import androidx.room.Room
import com.example.appcloner.data.local.ClonerDatabase
import com.example.appcloner.data.packageinfo.ApkInspectorDataSource
import com.example.appcloner.data.packageinfo.InstalledAppsDataSource
import com.example.appcloner.data.repository.AppRepositoryImpl
import com.example.appcloner.domain.engine.CloneStrategy
import com.example.appcloner.domain.engine.RepackagePipelineStrategy
import com.example.appcloner.domain.engine.VirtualSandboxStubStrategy
import com.example.appcloner.domain.model.CloneStrategyType
import com.example.appcloner.domain.repository.AppRepository
import com.example.appcloner.domain.usecase.GetInstalledAppsUseCase
import com.example.appcloner.domain.usecase.InspectAppUseCase
import com.example.appcloner.domain.usecase.StartCloneJobUseCase

object AppModule {
    lateinit var database: ClonerDatabase
        private set

    lateinit var appRepository: AppRepository
        private set

    lateinit var getInstalledAppsUseCase: GetInstalledAppsUseCase
        private set

    lateinit var inspectAppUseCase: InspectAppUseCase
        private set

    lateinit var startCloneJobUseCase: StartCloneJobUseCase
        private set

    fun init(context: Context) {
        val appContext = context.applicationContext

        database = Room.databaseBuilder(
            appContext,
            ClonerDatabase::class.java,
            "app_cloner_mvp.db"
        ).build()

        val appsDataSource = InstalledAppsDataSource(appContext)
        val inspectorDataSource = ApkInspectorDataSource(appContext)

        appRepository = AppRepositoryImpl(
            installedAppsDataSource = appsDataSource,
            apkInspectorDataSource = inspectorDataSource,
            dao = database.cloneRecordDao()
        )

        val strategies: Map<CloneStrategyType, CloneStrategy> = mapOf(
            CloneStrategyType.REPACKAGE_PIPELINE to RepackagePipelineStrategy(),
            CloneStrategyType.VIRTUAL_SANDBOX_STUB to VirtualSandboxStubStrategy()
        )

        getInstalledAppsUseCase = GetInstalledAppsUseCase(appRepository)
        inspectAppUseCase = InspectAppUseCase(appRepository)
        startCloneJobUseCase = StartCloneJobUseCase(strategies)
    }
}
