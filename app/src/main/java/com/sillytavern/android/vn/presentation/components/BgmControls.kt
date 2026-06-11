package com.sillytavern.android.vn.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BgmControls(
    isPlaying: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggle) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.MusicNote else Icons.Default.MusicOff,
                contentDescription = if (isPlaying) "暂停BGM" else "播放BGM"
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (isPlaying) "BGM播放中" else "BGM已暂停",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
