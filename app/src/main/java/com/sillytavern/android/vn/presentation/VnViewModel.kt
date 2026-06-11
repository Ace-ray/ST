package com.sillytavern.android.vn.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.vn.domain.model.Background
import com.sillytavern.android.vn.domain.model.CharacterSprite
import com.sillytavern.android.vn.domain.model.Dialogue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VnViewModel : ViewModel() {

    private val _currentDialogue = MutableStateFlow<Dialogue?>(null)
    val currentDialogue: StateFlow<Dialogue?> = _currentDialogue.asStateFlow()

    private val _sprites = MutableStateFlow<List<CharacterSprite>>(emptyList())
    val sprites: StateFlow<List<CharacterSprite>> = _sprites.asStateFlow()

    private val _background = MutableStateFlow<Background?>(null)
    val background: StateFlow<Background?> = _background.asStateFlow()

    private val _isBgmPlaying = MutableStateFlow(false)
    val isBgmPlaying: StateFlow<Boolean> = _isBgmPlaying.asStateFlow()

    private val _dialogueIndex = MutableStateFlow(0)
    val dialogueIndex: StateFlow<Int> = _dialogueIndex.asStateFlow()

    private val dialogues = mutableListOf<Dialogue>()

    fun loadDialogues(newDialogues: List<Dialogue>) {
        dialogues.clear()
        dialogues.addAll(newDialogues)
        _dialogueIndex.value = 0
        if (dialogues.isNotEmpty()) {
            showDialogue(0)
        }
    }

    fun nextDialogue() {
        val nextIndex = _dialogueIndex.value + 1
        if (nextIndex < dialogues.size) {
            showDialogue(nextIndex)
        }
    }

    fun previousDialogue() {
        val prevIndex = _dialogueIndex.value - 1
        if (prevIndex >= 0) {
            showDialogue(prevIndex)
        }
    }

    private fun showDialogue(index: Int) {
        _dialogueIndex.value = index
        val dialogue = dialogues[index]
        _currentDialogue.value = dialogue
        _sprites.value = dialogue.sprites
        dialogue.background?.let { _background.value = it }
    }

    fun toggleBgm() {
        _isBgmPlaying.value = !_isBgmPlaying.value
    }
}
