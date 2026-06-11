package com.sillytavern.android.export.domain.usecase

import com.sillytavern.android.core.domain.model.MessageEntity
import com.sillytavern.android.export.data.ExportRepository
import com.sillytavern.android.export.domain.model.ExportFormat
import java.io.File

class ExportConversationUseCase(private val exportRepository: ExportRepository) {
    suspend operator fun invoke(
        conversationId: Long,
        messages: List<MessageEntity>,
        format: ExportFormat
    ): Result<File> {
        return try {
            val file = exportRepository.exportConversation(conversationId, messages, format)
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}