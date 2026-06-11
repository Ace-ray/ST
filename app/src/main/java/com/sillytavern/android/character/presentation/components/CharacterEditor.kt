package com.sillytavern.android.character.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sillytavern.android.character.domain.model.Character

@Composable
fun CharacterEditor(
    character: Character?,
    onCharacterChange: (Character) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "角色编辑器",
            style = MaterialTheme.typography.titleMedium
        )

        if (character != null) {
            OutlinedTextField(
                value = character.name,
                onValueChange = { onCharacterChange(character.copy(name = it)) },
                label = { Text("名称") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            OutlinedTextField(
                value = character.description,
                onValueChange = { onCharacterChange(character.copy(description = it)) },
                label = { Text("描述") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            OutlinedTextField(
                value = character.personality,
                onValueChange = { onCharacterChange(character.copy(personality = it)) },
                label = { Text("性格") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            OutlinedTextField(
                value = character.scenario,
                onValueChange = { onCharacterChange(character.copy(scenario = it)) },
                label = { Text("场景") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            OutlinedTextField(
                value = character.firstMessage,
                onValueChange = { onCharacterChange(character.copy(firstMessage = it)) },
                label = { Text("第一条消息") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                minLines = 3
            )
        } else {
            Text(
                text = "选择一个角色进行编辑",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
    }
}
