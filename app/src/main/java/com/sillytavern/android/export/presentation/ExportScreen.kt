package com.sillytavern.android.export.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sillytavern.android.export.domain.model.ExportFormat

@Composable
fun ExportScreen(
    viewModel: ExportViewModel,
    conversationId: Long,
    messages: List<com.sillytavern.android.core.domain.model.MessageEntity>,
    modifier: Modifier = Modifier
) {
    val isExporting by viewModel.isExporting.collectAsState()
    val exportedFile by viewModel.exportedFile.collectAsState()
    val error by viewModel.error.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "导出对话",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "选择导出格式：",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        ExportFormat.values().forEach { format ->
            Button(
                onClick = { viewModel.exportConversation(conversationId, messages, format) },
                enabled = !isExporting,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text(text = format.name)
            }
        }

        if (isExporting) {
            Text(
                text = "导出中...",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }

        if (exportedFile != null) {
            Text(
                text = "导出成功！文件位置：${exportedFile?.absolutePath}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }

        if (error != null) {
            Text(
                text = "导出失败：$error",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
    }
}