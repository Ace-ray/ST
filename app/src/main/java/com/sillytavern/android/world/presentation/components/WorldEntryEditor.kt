package com.sillytavern.android.world.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sillytavern.android.world.domain.model.WorldEntry

@Composable
fun WorldEntryEditor(
    entry: WorldEntry,
    onEntryChange: (WorldEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "编辑条目",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = entry.key,
            onValueChange = { onEntryChange(entry.copy(key = it)) },
            label = { Text("关键词") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        OutlinedTextField(
            value = entry.content,
            onValueChange = { onEntryChange(entry.copy(content = it)) },
            label = { Text("内容") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            minLines = 3
        )

        OutlinedTextField(
            value = entry.comment,
            onValueChange = { onEntryChange(entry.copy(comment = it)) },
            label = { Text("备注") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
    }
}
