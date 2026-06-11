package com.sillytavern.android.character.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.character.domain.model.Character
import com.sillytavern.android.character.domain.repository.CharacterRepository
import com.sillytavern.android.character.domain.usecase.CreateCharacterUseCase
import com.sillytavern.android.character.domain.usecase.GetCharactersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CharacterViewModel(
    private val getCharactersUseCase: GetCharactersUseCase,
    private val createCharacterUseCase: CreateCharacterUseCase,
    private val characterRepository: CharacterRepository
) : ViewModel() {

    private val _characters = MutableStateFlow<List<Character>>(emptyList())
    val characters: StateFlow<List<Character>> = _characters.asStateFlow()

    private val _selectedCharacter = MutableStateFlow<Character?>(null)
    val selectedCharacter: StateFlow<Character?> = _selectedCharacter.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadCharacters()
    }

    private fun loadCharacters() {
        viewModelScope.launch {
            _isLoading.value = true
            getCharactersUseCase().collect { characterList ->
                _characters.value = characterList
                _isLoading.value = false
            }
        }
    }

    fun selectCharacter(character: Character) {
        _selectedCharacter.value = character
    }

    fun createCharacter(name: String, description: String, personality: String, scenario: String, firstMessage: String) {
        viewModelScope.launch {
            val character = Character(
                name = name,
                description = description,
                personality = personality,
                scenario = scenario,
                firstMessage = firstMessage
            )
            createCharacterUseCase(character)
        }
    }

    fun updateCharacter(character: Character) {
        viewModelScope.launch {
            characterRepository.updateCharacter(character)
        }
    }

    fun deleteCharacter(character: Character) {
        viewModelScope.launch {
            characterRepository.deleteCharacter(character)
            if (_selectedCharacter.value?.id == character.id) {
                _selectedCharacter.value = null
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
