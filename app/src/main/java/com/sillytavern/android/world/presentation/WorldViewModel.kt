package com.sillytavern.android.world.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.world.domain.model.WorldBook
import com.sillytavern.android.world.domain.repository.WorldBookRepository
import com.sillytavern.android.world.domain.usecase.CreateWorldBookUseCase
import com.sillytavern.android.world.domain.usecase.GetWorldBooksUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WorldViewModel(
    private val getWorldBooksUseCase: GetWorldBooksUseCase,
    private val createWorldBookUseCase: CreateWorldBookUseCase,
    private val worldBookRepository: WorldBookRepository
) : ViewModel() {

    private val _worldBooks = MutableStateFlow<List<WorldBook>>(emptyList())
    val worldBooks: StateFlow<List<WorldBook>> = _worldBooks.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var currentPage = 0
    private val pageSize = 20

    init {
        loadWorldBooks()
    }

    private fun loadWorldBooks() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                getWorldBooksUseCase().collect { books ->
                    _worldBooks.value = books
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load world books"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadMoreWorldBooks() {
        viewModelScope.launch {
            _isLoading.value = true
            // 实现分页加载逻辑
            _isLoading.value = false
        }
    }

    fun createWorldBook(name: String, description: String) {
        viewModelScope.launch {
            try {
                val worldBook = WorldBook(name = name, description = description)
                createWorldBookUseCase(worldBook)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to create world book"
            }
        }
    }

    fun deleteWorldBook(worldBook: WorldBook) {
        viewModelScope.launch {
            try {
                worldBookRepository.deleteWorldBook(worldBook)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to delete world book"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
