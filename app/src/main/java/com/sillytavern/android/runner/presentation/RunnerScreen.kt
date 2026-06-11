package com.sillytavern.android.runner.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sillytavern.android.runner.presentation.components.ScriptConsole
import com.sillytavern.android.runner.presentation.components.ScriptEditor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunnerScreen(
    viewModel: RunnerViewModel,
    modifier: Modifier = Modifier
) {
    val scripts by viewModel.scripts.collectAsState()
    val selectedScript by viewModel.selectedScript.collectAsState()
    val consoleOutput by viewModel.consoleOutput.collectAsState()
    val error by viewModel.error.collectAsState()
    val isExecuting by viewModel.isExecuting.collectAsState()

    var dropdownExpanded by remember { mutableStateOf(false) }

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
            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                OutlinedTextField(
                    value = selectedScript?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("选择脚本") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )

                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    scripts.forEach { script ->
                        DropdownMenuItem(
                            text = { Text(script.name) },
                            onClick = {
                                viewModel.selectScript(script)
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }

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
