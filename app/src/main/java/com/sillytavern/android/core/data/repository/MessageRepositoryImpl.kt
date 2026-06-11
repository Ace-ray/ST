package com.sillytavern.android.core.data.repository

import com.sillytavern.android.core.data.local.dao.MessageDao
import com.sillytavern.android.core.data.local.entity.MessageEntity
import com.sillytavern.android.core.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow

class MessageRepositoryImpl(
    private val messageDao: MessageDao
) : MessageRepository {
    override fun getMessagesByConversationId(conversationId: Long): Flow<List<MessageEntity>> =
        messageDao.getMessagesByConversationId(conversationId)

    override suspend fun getMessageById(id: Long): MessageEntity? =
        messageDao.getMessageById(id)

    override suspend fun insertMessage(message: MessageEntity): Long =
        messageDao.insertMessage(message)

    override suspend fun insertMessages(messages: List<MessageEntity>) =
        messageDao.insertMessages(messages)

    override suspend fun updateMessage(message: MessageEntity) =
        messageDao.updateMessage(message)

    override suspend fun deleteMessage(message: MessageEntity) =
        messageDao.deleteMessage(message)

    override suspend fun deleteMessagesByConversationId(conversationId: Long) =
        messageDao.deleteMessagesByConversationId(conversationId)
}
