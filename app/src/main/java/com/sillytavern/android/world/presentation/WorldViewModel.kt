package com.sillytavern.android.world.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.world.domain.model.WorldBook
import com.sillytavern.android.world.domain.repository.WorldBookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WorldViewModel(
    private val worldBookRepository: WorldBookRepository
) : ViewModel() {

    private val _worldBooks = MutableStateFlow<List<WorldBook>>(emptyList())
    val worldBooks: StateFlow<List<WorldBook>> = _worldBooks.asStateFlow()

    private val _selectedWorldBook = MutableStateFlow<WorldBook?>(null)
    val selectedWorldBook: StateFlow<WorldBook?> = _selectedWorldBook.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadWorldBooks()
    }

    private fun loadWorldBooks() {
        viewModelScope.launch {
            _isLoading.value = true
            worldBookRepository.getAllWorldBooks().collect { books ->
                _worldBooks.value = books
                _isLoading.value = false
            }
        }
    }

    fun selectWorldBook(worldBook: WorldBook) {
        _selectedWorldBook.value = worldBook
    }

    fun createWorldBook(name: String, description: String) {
        viewModelScope.launch {
            val worldBook = WorldBook(name = name, description = description)
            worldBookRepository.createWorldBook(worldBook)
        }
    }

    fun deleteWorldBook(worldBook: WorldBook) {
        viewModelScope.launch {
            worldBookRepository.deleteWorldBook(worldBook)
            if (_selectedWorldBook.value?.id == worldBook.id) {
                _selectedWorldBook.value = null
            }
        }
    }
}
