package com.sillytavern.android.world.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.sillytavern.android.world.presentation.components.WorldBookList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldScreen(
    viewModel: WorldViewModel,
    modifier: Modifier = Modifier
) {
    val worldBooks by viewModel.worldBooks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("世界书") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.createWorldBook("新世界书", "描述") }
            ) {
                Icon(Icons.Default.Add, contentDescription = "创建世界书")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                Text(
                    text = "加载中...",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                WorldBookList(
                    worldBooks = worldBooks,
                    onWorldBookClick = { /* TODO: Navigate to world book detail */ }
                )
            }
        }
    }
}
