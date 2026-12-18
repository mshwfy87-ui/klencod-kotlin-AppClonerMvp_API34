package com.example.appcloner.presentation.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appcloner.domain.model.CloneStrategyType
import com.example.appcloner.domain.model.InstalledApp
import com.example.appcloner.domain.model.InspectionReport

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppInspectorSheet(
    app: InstalledApp,
    report: InspectionReport?,
    isInspecting: Boolean,
    onDismiss: () -> Unit,
    onStartClone: (CloneStrategyType, String) -> Unit
) {
    var suffix by remember { mutableStateOf("clone1") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = app.appName, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = app.packageName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (isInspecting || report == null) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text("جاري فحص الحزمة والأذونات والمكتبات الأصلية...")
            } else {
                Text(
                    text = "التوقيع: ${report.signingSchemeSummary}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "النوع: ${if (report.isSplitApk) "Split APK / App Bundle" else "APK واحد"}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "معمارية المكتبات (ABI): ${if (report.supportedAbis.isEmpty()) "لا توجد مكتبات أصلية" else report.supportedAbis.joinToString(", ")}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "عدد الأذونات المطلوبة: ${report.requestedPermissions.size}",
                    style = MaterialTheme.typography.bodyMedium
                )

                if (report.warnings.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "ملاحظات وتحذيرات الفحص",
                                style = MaterialTheme.typography.titleSmall
                            )
                            report.warnings.forEach { w ->
                                Text("• $w", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = suffix,
                    onValueChange = { suffix = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("لاحقة النسخة (مثال: clone1)") }
                )

                Button(
                    onClick = { onStartClone(CloneStrategyType.VIRTUAL_SANDBOX_STUB, suffix) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("إنشاء مساحة افتراضية (Stub)")
                }

                OutlinedButton(
                    onClick = { onStartClone(CloneStrategyType.REPACKAGE_PIPELINE, suffix) },
                    enabled = report.canProceedWithRepackage,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("تشغيل مسار إعادة التغليف التجريبي")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
