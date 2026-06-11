package com.sillytavern.android.vn.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sillytavern.android.vn.presentation.components.BackgroundView
import com.sillytavern.android.vn.presentation.components.BgmControls
import com.sillytavern.android.vn.presentation.components.CharacterSpriteView
import com.sillytavern.android.vn.presentation.components.DialogueBox

@Composable
fun VnScreen(
    viewModel: VnViewModel,
    modifier: Modifier = Modifier
) {
    val currentDialogue by viewModel.currentDialogue.collectAsState()
    val sprites by viewModel.sprites.collectAsState()
    val background by viewModel.background.collectAsState()
    val isBgmPlaying by viewModel.isBgmPlaying.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        // Background
        background?.let { bg ->
            BackgroundView(background = bg)
        }

        // Character sprites
        sprites.forEach { sprite ->
            CharacterSpriteView(sprite = sprite)
        }

        // Dialogue box
        currentDialogue?.let { dialogue ->
            DialogueBox(
                dialogue = dialogue,
                onClick = { viewModel.nextDialogue() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }

        // BGM controls
        BgmControls(
            isPlaying = isBgmPlaying,
            onToggle = { viewModel.toggleBgm() },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        )
    }
}
