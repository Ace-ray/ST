package com.sillytavern.android.world.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sillytavern.android.world.domain.model.CharacterRelation

@Composable
fun RelationGraph(
    relations: List<CharacterRelation>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (relations.isEmpty()) {
            Text(
                text = "暂无角色关系",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                text = "关系图谱（${relations.size}条关系）",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
