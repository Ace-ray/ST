package com.sillytavern.android.tts.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sillytavern.android.tts.presentation.components.TtsControls
import com.sillytavern.android.tts.presentation.components.TtsEngineSelector

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TtsScreen(
    viewModel: TtsViewModel,
    modifier: Modifier = Modifier
) {
    val engines by viewModel.engines.collectAsState()
    val selectedEngine by viewModel.selectedEngine.collectAsState()
    val speechRate by viewModel.speechRate.collectAsState()
    val pitch by viewModel.pitch.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TTS设置") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            TtsEngineSelector(
                engines = engines,
                selectedEngine = selectedEngine,
                onEngineSelected = viewModel::selectEngine
            )

            Spacer(modifier = Modifier.height(16.dp))

            TtsControls(
                speechRate = speechRate,
                pitch = pitch,
                isSpeaking = isSpeaking,
                onSpeechRateChange = viewModel::setSpeechRate,
                onPitchChange = viewModel::setPitch,
                onSpeakClick = { viewModel.speak("测试语音") },
                onStopClick = viewModel::stop
            )
        }
    }
}
