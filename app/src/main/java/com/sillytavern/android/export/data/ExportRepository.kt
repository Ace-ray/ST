package com.sillytavern.android.export.data

import com.sillytavern.android.core.domain.model.MessageEntity
import com.sillytavern.android.export.domain.model.ExportFormat
import java.io.File

interface ExportRepository {
    suspend fun exportConversation(
        conversationId: Long,
        messages: List<MessageEntity>,
        format: ExportFormat
    ): File
}
