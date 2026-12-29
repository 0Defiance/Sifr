package com.sifr.app.ui.recitation

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.provider.Settings
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sifr.app.R
import com.sifr.app.data.DigitModel
import com.sifr.app.ui.lessons.DigitLesson
import com.sifr.app.ui.settings.SettingsViewModel
import java.io.File
import java.util.Locale

private enum class TtsState { Loading, Ready, Unavailable }

private enum class RecordingPhase { Idle, Recording, Recorded }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecitationScreen(
    onBack: () -> Unit,
    viewModel: RecitationViewModel = viewModel(),
    settingsViewModel: SettingsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val progress by viewModel.progress.collectAsState()
    val settings by settingsViewModel.settings.collectAsState()
    val context = LocalContext.current

    var ttsState by remember { mutableStateOf(TtsState.Loading) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var voiceRetry by remember { mutableStateOf(0) }

    LaunchedEffect(tts, settings.speechRate) {
        tts?.setSpeechRate(settings.speechRate)
    }

    DisposableEffect(settings.voiceEnabled, voiceRetry) {
        if (!settings.voiceEnabled) {
            tts?.stop()
            tts = null
            ttsState = TtsState.Loading
            onDispose {}
        } else {
            var engine: TextToSpeech? = null
            engine = TextToSpeech(context) { status ->
                val current = engine
                if (status == TextToSpeech.SUCCESS && current != null) {
                    val result = current.setLanguage(Locale("ar"))
                    current.setSpeechRate(settings.speechRate)
                    if (result == TextToSpeech.LANG_MISSING_DATA ||
                        result == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        ttsState = TtsState.Unavailable
                    } else {
                        tts = current
                        ttsState = TtsState.Ready
                    }
                } else {
                    ttsState = TtsState.Unavailable
                }
            }
            onDispose {
                engine?.stop()
                engine?.shutdown()
                tts = null
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.section_recitation),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (uiState.finished) {
                RecitationScoreCard(
                    done = uiState.repeatedCount,
                    bestNote = progress.bestScore,
                    sessions = progress.sessions,
                    total = uiState.digits.size,
                    onRestart = viewModel::restart,
                )
            } else {
                val digit = uiState.currentDigit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(
                            R.string.recitation_counter_format,
                            uiState.currentIndex + 1,
                            uiState.digits.size,
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(
                            R.string.progress_best_note_format,
                            progress.bestScore,
                            uiState.digits.size,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                LinearProgressIndicator(
                    progress = { (uiState.currentIndex + 1).toFloat() / uiState.digits.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                )
                RecitationDigitCard(
                    digit = digit,
                    showTransliteration = settings.showTransliteration,
                    digitModel = settings.digitModel,
                )
                if (!settings.voiceEnabled) {
                    VoiceDisabledCard()
                } else when (ttsState) {
                    TtsState.Loading -> Button(
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ListenButtonContent()
                    }
                    TtsState.Ready -> Button(
                        onClick = {
                            tts?.speak(digit.arabicName, TextToSpeech.QUEUE_FLUSH, null, "recitation")
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        ListenButtonContent()
                    }
                    TtsState.Unavailable -> VoiceUnavailableCard(
                        onRetry = {
                            ttsState = TtsState.Loading
                            voiceRetry++
                        },
                    )
                }
                key(digit.value) {
                    RecordingControls()
                }
                Button(
                    onClick = {
                        tts?.stop()
                        viewModel.onRepeated()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.recitation_repeated))
                }
            }
        }
    }
}

@Composable
private fun ListenButtonContent() {
    Icon(
        imageVector = Icons.Filled.PlayArrow,
        contentDescription = null,
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text(text = stringResource(R.string.recitation_listen))
}

@Composable
private fun RecitationDigitCard(
    digit: DigitLesson,
    showTransliteration: Boolean,
    digitModel: DigitModel,
) {
    val easternFirst = digitModel == DigitModel.EASTERN
    val firstDigit = if (easternFirst) digit.easternDigit else digit.westernDigit
    val firstContainer = if (easternFirst) {
        MaterialTheme.colorScheme.tertiaryContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer
    }
    val firstContent = if (easternFirst) {
        MaterialTheme.colorScheme.onTertiaryContainer
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }
    val secondDigit = if (easternFirst) digit.westernDigit else digit.easternDigit
    val secondContainer = if (easternFirst) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.tertiaryContainer
    }
    val secondContent = if (easternFirst) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onTertiaryContainer
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                RecitationGlyph(
                    digit = firstDigit,
                    containerColor = firstContainer,
                    contentColor = firstContent,
                )
                RecitationGlyph(
                    digit = secondDigit,
                    containerColor = secondContainer,
                    contentColor = secondContent,
                )
            }
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = digit.arabicName,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (showTransliteration) {
                Text(
                    text = stringResource(R.string.lesson_transliteration_format, digit.transliteration),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }
    }
}

@Composable
private fun RecitationGlyph(
    digit: String,
    containerColor: Color,
    contentColor: Color,
) {
    Box(
        modifier = Modifier
            .background(color = containerColor, shape = RoundedCornerShape(18.dp))
            .padding(horizontal = 28.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = digit,
            style = MaterialTheme.typography.headlineLarge,
            fontSize = 56.sp,
            color = contentColor,
        )
    }
}

@Composable
private fun VoiceUnavailableCard(onRetry: () -> Unit) {
    val context = LocalContext.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.recitation_voice_unavailable),
                style = MaterialTheme.typography.bodyLarge,
            )
            OutlinedButton(
                onClick = {
                    context.startActivity(Intent(Settings.ACTION_SETTINGS))
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.recitation_open_settings))
            }
            OutlinedButton(
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.recitation_retry_voice))
            }
        }
    }
}

@Composable
private fun VoiceDisabledCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
    ) {
        Text(
            text = stringResource(R.string.recitation_voice_disabled),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Suppress("DEPRECATION")
private fun createRecorder(context: Context): MediaRecorder =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(context)
    } else {
        MediaRecorder()
    }

@Composable
private fun RecordingControls() {
    val context = LocalContext.current
    val file = remember { File(context.cacheDir, "recitation_essai.m4a") }
    var phase by remember { mutableStateOf(RecordingPhase.Idle) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }
    var recordFailed by remember { mutableStateOf(false) }

    fun releasePlayer() {
        player?.let {
            try {
                it.release()
            } catch (_: Exception) {
            }
        }
        player = null
    }

    fun startRecording() {
        releasePlayer()
        if (file.exists()) file.delete()
        val rec = createRecorder(context)
        try {
            rec.setAudioSource(MediaRecorder.AudioSource.MIC)
            rec.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            rec.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            rec.setOutputFile(file.absolutePath)
            rec.prepare()
            rec.start()
            recorder = rec
            phase = RecordingPhase.Recording
            permissionDenied = false
            recordFailed = false
        } catch (_: Exception) {
            try {
                rec.release()
            } catch (_: Exception) {
            }
            recorder = null
            phase = RecordingPhase.Idle
            recordFailed = true
        }
    }

    fun stopRecording() {
        val rec = recorder ?: return
        try {
            rec.stop()
        } catch (_: Exception) {
        }
        try {
            rec.release()
        } catch (_: Exception) {
        }
        recorder = null
        phase = if (file.exists() && file.length() > 0) {
            RecordingPhase.Recorded
        } else {
            RecordingPhase.Idle
        }
    }

    fun playRecording() {
        releasePlayer()
        try {
            val mp = MediaPlayer()
            mp.setDataSource(file.absolutePath)
            mp.setOnCompletionListener {
                if (player === it) player = null
                it.release()
            }
            mp.prepare()
            mp.start()
            player = mp
        } catch (_: Exception) {
            releasePlayer()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            startRecording()
        } else {
            permissionDenied = true
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            recorder?.let {
                try {
                    it.stop()
                } catch (_: Exception) {
                }
                try {
                    it.release()
                } catch (_: Exception) {
                }
            }
            recorder = null
            releasePlayer()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        when (phase) {
            RecordingPhase.Idle -> OutlinedButton(
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        startRecording()
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.recitation_record))
            }
            RecordingPhase.Recording -> {
                Text(
                    text = stringResource(R.string.recitation_recording),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Button(
                    onClick = { stopRecording() },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.recitation_stop))
                }
            }
            RecordingPhase.Recorded -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = { playRecording() },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = stringResource(R.string.recitation_replay))
                }
                OutlinedButton(
                    onClick = {
                        releasePlayer()
                        file.delete()
                        phase = RecordingPhase.Idle
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = stringResource(R.string.recitation_clear))
                }
            }
        }
        if (permissionDenied) {
            Text(
                text = stringResource(R.string.recitation_record_permission_denied),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        if (recordFailed) {
            Text(
                text = stringResource(R.string.recitation_record_failed),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun RecitationScoreCard(
    done: Int,
    bestNote: Int,
    sessions: Int,
    total: Int,
    onRestart: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.recitation_score_title),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.recitation_score_format, done, total),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.recitation_score_message),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.progress_best_note_format, bestNote, total),
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.progress_recitation_sessions_format, sessions),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
            ) {
                Text(text = stringResource(R.string.recitation_restart))
            }
        }
    }
}
