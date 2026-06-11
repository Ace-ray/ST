package com.sillytavern.android.runner.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.runner.domain.model.Script
import com.sillytavern.android.runner.domain.usecase.ExecuteScriptUseCase
import com.sillytavern.android.runner.domain.usecase.ManageScriptsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RunnerViewModel(
    private val executeScriptUseCase: ExecuteScriptUseCase,
    private val manageScriptsUseCase: ManageScriptsUseCase
) : ViewModel() {

    private val _scripts = MutableStateFlow<List<Script>>(emptyList())
    val scripts: StateFlow<List<Script>> = _scripts.asStateFlow()

    private val _selectedScript = MutableStateFlow<Script?>(null)
    val selectedScript: StateFlow<Script?> = _selectedScript.asStateFlow()

    private val _consoleOutput = MutableStateFlow<String>("")
    val consoleOutput: StateFlow<String> = _consoleOutput.asStateFlow()

    private val _isExecuting = MutableStateFlow(false)
    val isExecuting: StateFlow<Boolean> = _isExecuting.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val scriptCache = mutableMapOf<String, String>()

    init {
        loadScripts()
    }

    private fun loadScripts() {
        viewModelScope.launch {
            manageScriptsUseCase.getAllScripts().collect { scriptList ->
                _scripts.value = scriptList
            }
        }
    }

    fun selectScript(script: Script) {
        _selectedScript.value = script
    }

    fun executeScript(scriptName: String) {
        viewModelScope.launch {
            _isExecuting.value = true
            _error.value = null
            _consoleOutput.value = ""

            // 检查缓存
            val cachedOutput = scriptCache[scriptName]
            if (cachedOutput != null) {
                _consoleOutput.value = cachedOutput
                _isExecuting.value = false
                return@launch
            }

            try {
                val result = executeScriptUseCase(scriptName)
                result.fold(
                    onSuccess = { output ->
                        scriptCache[scriptName] = output
                        _consoleOutput.value = output
                    },
                    onFailure = { exception ->
                        _error.value = exception.message
                    }
                )
            } finally {
                _isExecuting.value = false
            }
        }
    }

    fun saveScript(script: Script) {
        viewModelScope.launch {
            manageScriptsUseCase.saveScript(script)
        }
    }

    fun deleteScript(name: String) {
        viewModelScope.launch {
            manageScriptsUseCase.deleteScript(name)
            if (_selectedScript.value?.name == name) {
                _selectedScript.value = null
            }
        }
    }

    fun clearConsole() {
        _consoleOutput.value = ""
        _error.value = null
    }
}
