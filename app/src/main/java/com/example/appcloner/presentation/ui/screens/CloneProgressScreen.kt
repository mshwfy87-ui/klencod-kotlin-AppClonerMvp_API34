package com.example.appcloner.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appcloner.domain.model.CloneProgress

@Composable
fun CloneProgressDialog(
    progress: CloneProgress?,
    isCloning: Boolean,
    errorMessage: String?,
    onCancel: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isCloning) onDismiss() },
        title = { Text(progress?.stepTitle ?: "جاري التحضير...") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LinearProgressIndicator(
                    progress = { (progress?.progressPercent ?: 0) / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = progress?.logMessage.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium
                )
                errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            if (!isCloning) {
                Button(onClick = onDismiss) {
                    Text("إغلاق")
                }
            }
        },
        dismissButton = {
            if (isCloning) {
                OutlinedButton(onClick = onCancel) {
                    Text("إلغاء العملية")
                }
            }
        }
    )
}
