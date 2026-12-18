package com.example.appcloner.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appcloner.data.local.entity.CloneLogEntity
import com.example.appcloner.domain.model.CloneRecord
import com.example.appcloner.domain.model.CloneStatus
import com.example.appcloner.domain.model.CloneStrategyType
import com.example.appcloner.domain.model.InstalledApp
import com.example.appcloner.domain.repository.AppRepository
import com.example.appcloner.domain.usecase.GetInstalledAppsUseCase
import com.example.appcloner.domain.usecase.InspectAppUseCase
import com.example.appcloner.domain.usecase.StartCloneJobUseCase
import com.example.appcloner.presentation.state.ClonerUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ClonerViewModel(
    application: Application,
    private val getInstalledApps: GetInstalledAppsUseCase,
    private val inspectApp: InspectAppUseCase,
    private val startCloneJob: StartCloneJobUseCase,
    private val repository: AppRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(ClonerUiState())
    val uiState: StateFlow<ClonerUiState> = _uiState.asStateFlow()

    val historyRecords: StateFlow<List<CloneRecord>> = repository.observeCloneRecords()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var activeCloneJob: Job? = null

    init {
        loadApps(includeSystem = false)
    }

    fun loadApps(includeSystem: Boolean = _uiState.value.showSystemApps) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApps = true, showSystemApps = includeSystem) }
            val result = runCatching { getInstalledApps(includeSystem) }
            result.onSuccess { list ->
                _uiState.update { it.copy(isLoadingApps = false, apps = list) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoadingApps = false, errorMessage = err.message ?: "تعذر قراءة التطبيقات")
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun inspectSelectedApp(app: InstalledApp) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedApp = app, isInspecting = true, inspectionReport = null) }
            val result = runCatching { inspectApp(app) }
            result.onSuccess { report ->
                _uiState.update { it.copy(isInspecting = false, inspectionReport = report) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isInspecting = false,
                        errorMessage = err.message ?: "فشل فحص التطبيق"
                    )
                }
            }
        }
    }

    fun dismissInspector() {
        _uiState.update { it.copy(selectedApp = null, inspectionReport = null, isInspecting = false) }
    }

    fun startClone(
        app: InstalledApp,
        strategyType: CloneStrategyType,
        suffix: String = "clone1"
    ) {
        val report = _uiState.value.inspectionReport ?: return

        activeCloneJob?.cancel()
        activeCloneJob = viewModelScope.launch {
            val outputDir = getApplication<Application>().filesDir.absolutePath
            val safeSuffix = suffix.trim().ifEmpty { "clone1" }

            val recordId = repository.createCloneRecord(
                CloneRecord(
                    sourcePackageName = app.packageName,
                    clonedPackageName = "${app.packageName}.$safeSuffix",
                    displayName = "${app.appName} ($safeSuffix)",
                    strategyType = strategyType,
                    status = CloneStatus.RUNNING,
                    sandboxPath = "$outputDir/sandbox/${app.packageName}/$safeSuffix"
                )
            )

            _uiState.update {
                it.copy(
                    isCloning = true,
                    showProgressDialog = true,
                    activeProgress = null,
                    errorMessage = null
                )
            }

            try {
                startCloneJob(
                    strategyType = strategyType,
                    app = app,
                    report = report,
                    targetSuffix = safeSuffix,
                    outputBaseDir = outputDir
                ).collect { progress ->
                    _uiState.update { it.copy(activeProgress = progress) }
                    repository.addCloneLog(recordId, progress.logMessage, "INFO")
                }
                repository.updateCloneStatus(recordId, CloneStatus.COMPLETED)
            } catch (e: CancellationException) {
                repository.updateCloneStatus(recordId, CloneStatus.CANCELLED)
                repository.addCloneLog(recordId, "تم الإلغاء بواسطة المستخدم", "WARN")
                throw e
            } catch (e: Exception) {
                repository.updateCloneStatus(recordId, CloneStatus.FAILED)
                repository.addCloneLog(recordId, e.message ?: "خطأ غير متوقع", "ERROR")
                _uiState.update { it.copy(errorMessage = e.message) }
            } finally {
                _uiState.update { it.copy(isCloning = false) }
            }
        }
    }

    fun cancelActiveClone() {
        activeCloneJob?.cancel()
    }

    fun dismissProgressDialog() {
        if (!_uiState.value.isCloning) {
            _uiState.update { it.copy(showProgressDialog = false, errorMessage = null) }
        }
    }

    fun observeLogsFor(recordId: Long): Flow<List<CloneLogEntity>> {
        return repository.observeLogs(recordId)
    }
}
