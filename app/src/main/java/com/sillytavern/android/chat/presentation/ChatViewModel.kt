package com.sillytavern.android.chat.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.core.domain.model.MessageEntity
import com.sillytavern.android.core.domain.repository.MessageRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
    private val messageRepository: MessageRepository,
    private val conversationId: Long
) : ViewModel() {

    private val _messages = MutableStateFlow<List<MessageEntity>>(emptyList())
    val messages: StateFlow<List<MessageEntity>> = _messages.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private var inputDebounceJob: Job? = null

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadMessages()
    }

    private fun loadMessages() {
        viewModelScope.launch {
            messageRepository.getMessagesByConversationId(conversationId).collect { messageList ->
                _messages.value = messageList
            }
        }
    }

    fun updateInputText(text: String) {
        _inputText.value = text
        inputDebounceJob?.cancel()
        // 如果需要防抖动，可以在这里添加
    }

    fun sendMessage() {
        val text = _inputText.value.trim()
        if (text.isEmpty()) return

        viewModelScope.launch {
            val userMessage = MessageEntity(
                conversationId = conversationId,
                role = "user",
                content = text
            )
            messageRepository.insertMessage(userMessage)
            _inputText.value = ""

            // TODO: 调用API获取回复
            _isLoading.value = true
            // 模拟AI回复
            val aiMessage = MessageEntity(
                conversationId = conversationId,
                role = "assistant",
                content = "这是AI的回复"
            )
            messageRepository.insertMessage(aiMessage)
            _isLoading.value = false
        }
    }
}