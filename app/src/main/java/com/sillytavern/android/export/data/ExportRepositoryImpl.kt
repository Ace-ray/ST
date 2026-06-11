package com.sillytavern.android.export.data

import android.content.Context
import com.sillytavern.android.core.domain.model.MessageEntity
import com.sillytavern.android.export.domain.model.ExportFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.io.File

class ExportRepositoryImpl(private val context: Context) : ExportRepository {

    override suspend fun exportConversation(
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
        val jsonArray = JsonArray(messages.map { message ->
            JsonObject(
                mapOf(
                    "role" to JsonPrimitive(message.role),
                    "content" to JsonPrimitive(message.content),
                    "timestamp" to JsonPrimitive(message.timestamp)
                )
            )
        })
        file.writeText(Json.encodeToString(JsonArray.serializer(), jsonArray))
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
                val escapedRole = escapeCsvField(message.role)
                val escapedContent = escapeCsvField(message.content)
                append("$escapedRole,$escapedContent,${message.timestamp}\n")
            }
        }
        file.writeText(csv)
    }

    private fun escapeCsvField(value: String): String {
        val needsQuoting = value.contains(',') || value.contains('"') ||
                value.contains('\n') || value.contains('\r') || value.contains('\t')
        return if (needsQuoting) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
