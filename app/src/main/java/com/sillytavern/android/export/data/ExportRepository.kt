package com.sillytavern.android.export.data

import android.content.Context
import com.sillytavern.android.core.domain.model.MessageEntity
import com.sillytavern.android.export.domain.model.ExportFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class ExportRepository(private val context: Context) {
    suspend fun exportConversation(
        conversationId: Long,
        messages: List<MessageEntity>,
        format: ExportFormat
    ): File = withContext(Dispatchers.IO) {
        val fileName = "conversation_$conversationId.${format.name.lowercase()}"
        val file = File(context.getExternalFilesDir(null), fileName)

        when (format) {
            ExportFormat.JSON -> exportAsJson(file, messages)
            ExportFormat.MARKDOWN -> exportAsMarkdown(file, messages)
            ExportFormat.TXT -> exportAsTxt(file, messages)
            ExportFormat.CSV -> exportAsCsv(file, messages)
        }

        file
    }

    private fun exportAsJson(file: File, messages: List<MessageEntity>) {
        val json = buildString {
            append("[\n")
            messages.forEachIndexed { index, message ->
                append("  {\n")
                append("    \"role\": \"${message.role}\",\n")
                append("    \"content\": \"${message.content.replace("\"", "\\\"")}\",\n")
                append("    \"timestamp\": ${message.timestamp}\n")
                append("  }")
                if (index < messages.size - 1) append(",")
                append("\n")
            }
            append("]")
        }
        file.writeText(json)
    }

    private fun exportAsMarkdown(file: File, messages: List<MessageEntity>) {
        val markdown = buildString {
            append("# Conversation Export\n\n")
            messages.forEach { message ->
                append("**${message.role}**: ${message.content}\n\n")
            }
        }
        file.writeText(markdown)
    }

    private fun exportAsTxt(file: File, messages: List<MessageEntity>) {
        val txt = buildString {
            messages.forEach { message ->
                append("${message.role}: ${message.content}\n")
            }
        }
        file.writeText(txt)
    }

    private fun exportAsCsv(file: File, messages: List<MessageEntity>) {
        val csv = buildString {
            append("role,content,timestamp\n")
            messages.forEach { message ->
                append("\"${message.role}\",\"${message.content.replace("\"", "\"\"")}\",${message.timestamp}\n")
            }
        }
        file.writeText(csv)
    }
}