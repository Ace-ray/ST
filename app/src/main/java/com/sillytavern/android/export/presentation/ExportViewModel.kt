package com.sillytavern.android.export.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.core.domain.model.MessageEntity
import com.sillytavern.android.export.domain.model.ExportFormat
import com.sillytavern.android.export.domain.usecase.ExportConversationUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class ExportViewModel(
    private val exportConversationUseCase: ExportConversationUseCase
) : ViewModel() {

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _exportedFile = MutableStateFlow<File?>(null)
    val exportedFile: StateFlow<File?> = _exportedFile.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun exportConversation(
        conversationId: Long,
        messages: List<MessageEntity>,
        format: ExportFormat
    ) {
        viewModelScope.launch {
            _isExporting.value = true
            _error.value = null

            val result = exportConversationUseCase(conversationId, messages, format)
            result.fold(
                onSuccess = { file ->
                    _exportedFile.value = file
                },
                onFailure = { exception ->
                    _error.value = exception.message
                }
            )

            _isExporting.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun clearExportedFile() {
        _exportedFile.value = null
    }
}