package com.sillytavern.android.core.domain.repository

import com.sillytavern.android.core.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

interface MessageRepository {
    fun getMessagesByConversationId(conversationId: Long): Flow<List<MessageEntity>>
    suspend fun getMessageById(id: Long): MessageEntity?
    suspend fun insertMessage(message: MessageEntity): Long
    suspend fun insertMessages(messages: List<MessageEntity>)
    suspend fun updateMessage(message: MessageEntity)
    suspend fun deleteMessage(message: MessageEntity)
    suspend fun deleteMessagesByConversationId(conversationId: Long)
}
