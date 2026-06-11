package com.sillytavern.android.runner.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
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
import com.sillytavern.android.runner.presentation.components.ScriptConsole
import com.sillytavern.android.runner.presentation.components.ScriptEditor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunnerScreen(
    viewModel: RunnerViewModel,
    modifier: Modifier = Modifier
) {
    val selectedScript by viewModel.selectedScript.collectAsState()
    val consoleOutput by viewModel.consoleOutput.collectAsState()
    val error by viewModel.error.collectAsState()
    val isExecuting by viewModel.isExecuting.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("脚本运行器") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    selectedScript?.let { viewModel.executeScript(it.name) }
                },
                enabled = selectedScript != null && !isExecuting
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "执行脚本")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            ScriptEditor(
                script = selectedScript,
                onScriptChange = { viewModel.saveScript(it) }
            )

            ScriptConsole(
                output = consoleOutput,
                error = error
            )
        }
    }
}
