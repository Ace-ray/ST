package com.sillytavern.android.vn.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.sillytavern.android.vn.domain.model.CharacterSprite
import com.sillytavern.android.vn.domain.model.SpritePosition

@Composable
fun CharacterSpriteView(
    sprite: CharacterSprite,
    modifier: Modifier = Modifier
) {
    val alignment = when (sprite.position) {
        SpritePosition.LEFT -> Alignment.BottomStart
        SpritePosition.CENTER -> Alignment.BottomCenter
        SpritePosition.RIGHT -> Alignment.BottomEnd
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = alignment
    ) {
        AsyncImage(
            model = sprite.imageUrl,
            contentDescription = sprite.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(0.7f)
        )
    }
}
