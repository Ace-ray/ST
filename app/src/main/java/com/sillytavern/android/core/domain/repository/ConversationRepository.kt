package com.sillytavern.android.core.domain.repository

import com.sillytavern.android.core.data.local.entity.ConversationEntity
import kotlinx.coroutines.flow.Flow

interface ConversationRepository {
    fun getConversationsByCharacterId(characterId: Long): Flow<List<ConversationEntity>>
    suspend fun getConversationById(id: Long): ConversationEntity?
    fun getAllConversations(): Flow<List<ConversationEntity>>
    suspend fun insertConversation(conversation: ConversationEntity): Long
    suspend fun updateConversation(conversation: ConversationEntity)
    suspend fun deleteConversation(conversation: ConversationEntity)
    suspend fun deleteConversationById(id: Long)
}
