package com.example.appcloner.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.appcloner.di.AppModule

class ClonerViewModelFactory(
    private val application: Application
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClonerViewModel::class.java)) {
            return ClonerViewModel(
                application = application,
                getInstalledApps = AppModule.getInstalledAppsUseCase,
                inspectApp = AppModule.inspectAppUseCase,
                startCloneJob = AppModule.startCloneJobUseCase,
                repository = AppModule.appRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
