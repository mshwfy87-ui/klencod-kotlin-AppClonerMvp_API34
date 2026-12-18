package com.example.appcloner.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appcloner.presentation.ui.screens.AppInspectorSheet
import com.example.appcloner.presentation.ui.screens.AppListScreen
import com.example.appcloner.presentation.ui.screens.CloneHistoryScreen
import com.example.appcloner.presentation.ui.screens.CloneProgressDialog
import com.example.appcloner.presentation.ui.theme.AppClonerTheme
import com.example.appcloner.presentation.viewmodel.ClonerViewModel
import com.example.appcloner.presentation.viewmodel.ClonerViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppClonerTheme {
                val vm: ClonerViewModel = viewModel(
                    factory = ClonerViewModelFactory(application)
                )
                val uiState by vm.uiState.collectAsStateWithLifecycle()
                val history by vm.historyRecords.collectAsStateWithLifecycle()
                var selectedTab by remember { mutableIntStateOf(0) }

                Scaffold(
                    topBar = {
                        @OptIn(ExperimentalMaterial3Api::class)
                        TopAppBar(
                            title = { Text("AppCloner MVP") }
                        )
                    },
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                icon = { Icon(Icons.Default.Apps, contentDescription = null) },
                                label = { Text("التطبيقات") }
                            )
                            NavigationBarItem(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                icon = { Icon(Icons.Default.History, contentDescription = null) },
                                label = { Text("السجل") }
                            )
                        }
                    }
                ) { innerPadding ->
                    when (selectedTab) {
                        0 -> AppListScreen(
                            uiState = uiState,
                            onSearchChange = vm::updateSearchQuery,
                            onToggleSystemApps = { vm.loadApps(it) },
                            onSelectApp = vm::inspectSelectedApp,
                            modifier = Modifier.padding(innerPadding)
                        )
                        1 -> CloneHistoryScreen(
                            records = history,
                            observeLogs = vm::observeLogsFor,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }

                    uiState.selectedApp?.let { app ->
                        AppInspectorSheet(
                            app = app,
                            report = uiState.inspectionReport,
                            isInspecting = uiState.isInspecting,
                            onDismiss = vm::dismissInspector,
                            onStartClone = { strategy, suffix ->
                                vm.dismissInspector()
                                vm.startClone(app, strategy, suffix)
                            }
                        )
                    }

                    if (uiState.showProgressDialog) {
                        CloneProgressDialog(
                            progress = uiState.activeProgress,
                            isCloning = uiState.isCloning,
                            errorMessage = uiState.errorMessage,
                            onCancel = vm::cancelActiveClone,
                            onDismiss = vm::dismissProgressDialog
                        )
                    }
                }
            }
        }
    }
}