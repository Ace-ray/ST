package com.sillytavern.android.core.data.repository

import com.sillytavern.android.core.data.local.dao.ConversationDao
import com.sillytavern.android.core.data.local.entity.ConversationEntity
import com.sillytavern.android.core.domain.repository.ConversationRepository
import kotlinx.coroutines.flow.Flow

class ConversationRepositoryImpl(
    private val conversationDao: ConversationDao
) : ConversationRepository {
    override fun getConversationsByCharacterId(characterId: Long): Flow<List<ConversationEntity>> =
        conversationDao.getConversationsByCharacterId(characterId)

    override suspend fun getConversationById(id: Long): ConversationEntity? =
        conversationDao.getConversationById(id)

    override fun getAllConversations(): Flow<List<ConversationEntity>> =
        conversationDao.getAllConversations()

    override suspend fun insertConversation(conversation: ConversationEntity): Long =
        conversationDao.insertConversation(conversation)

    override suspend fun updateConversation(conversation: ConversationEntity) =
        conversationDao.updateConversation(conversation)

    override suspend fun deleteConversation(conversation: ConversationEntity) =
        conversationDao.deleteConversation(conversation)

    override suspend fun deleteConversationById(id: Long) =
        conversationDao.deleteConversationById(id)
}
