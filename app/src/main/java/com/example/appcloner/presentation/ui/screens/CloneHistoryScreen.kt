package com.example.appcloner.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appcloner.data.local.entity.CloneLogEntity
import com.example.appcloner.domain.model.CloneRecord
import kotlinx.coroutines.flow.Flow

@Composable
fun CloneHistoryScreen(
    records: List<CloneRecord>,
    observeLogs: (Long) -> Flow<List<CloneLogEntity>>,
    modifier: Modifier = Modifier
) {
    var expandedRecordId by remember { mutableStateOf<Long?>(null) }

    if (records.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("لا توجد سجلات استنساخ بعد.")
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(items = records, key = { it.id }) { record ->
            val isExpanded = expandedRecordId == record.id
            Card(
                onClick = { expandedRecordId = if (isExpanded) null else record.id },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(record.displayName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        record.clonedPackageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = {}, label = { Text(record.status.label) })
                        AssistChip(onClick = {}, label = { Text(record.strategyType.displayTitle) })
                    }

                    if (isExpanded) {
                        val logs by observeLogs(record.id).collectAsState(initial = emptyList())
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("سجل الخطوات:", style = MaterialTheme.typography.labelLarge)
                        logs.forEach { log ->
                            Text(
                                text = "[${log.level}] ${log.message}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
