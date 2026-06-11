package com.sillytavern.android.vn.presentation.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.sillytavern.android.vn.domain.model.Background

@Composable
fun BackgroundView(
    background: Background,
    modifier: Modifier = Modifier
) {
    AsyncImage(
        model = background.imageUrl,
        contentDescription = background.name,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize()
    )
}
