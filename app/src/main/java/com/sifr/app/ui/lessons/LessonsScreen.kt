package com.sifr.app.ui.lessons

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sifr.app.R
import com.sifr.app.data.AppSettings
import com.sifr.app.data.DigitModel
import com.sifr.app.data.SifrAudio
import com.sifr.app.ui.audio.rememberSifrSpeaker
import com.sifr.app.ui.theme.OnSuccessContainer
import com.sifr.app.ui.theme.SuccessContainer

data class DigitLesson(
    val value: Int,
    val westernDigit: String,
    val easternDigit: String,
    val arabicName: String,
    val transliteration: String,
)

val digitLessons: List<DigitLesson> = listOf(
    DigitLesson(0, "0", "٠", "صِفْر", "sifr"),
    DigitLesson(1, "1", "١", "وَاحِد", "wahid"),
    DigitLesson(2, "2", "٢", "اِثْنَان", "ithnan"),
    DigitLesson(3, "3", "٣", "ثَلَاثَة", "thalatha"),
    DigitLesson(4, "4", "٤", "أَرْبَعَة", "arba'a"),
    DigitLesson(5, "5", "٥", "خَمْسَة", "khamsa"),
    DigitLesson(6, "6", "٦", "سِتَّة", "sitta"),
    DigitLesson(7, "7", "٧", "سَبْعَة", "sab'a"),
    DigitLesson(8, "8", "٨", "ثَمَانِيَة", "thamaniya"),
    DigitLesson(9, "9", "٩", "تِسْعَة", "tis'a"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonsScreen(
    onBack: () -> Unit,
    viewModel: LessonsViewModel = viewModel(),
) {
    val settings by viewModel.settings.collectAsState()
    val completed by viewModel.completedModules.collectAsState()
    var openModuleId by rememberSaveable { mutableIntStateOf(0) }
    val openModule = lessonModules.firstOrNull { it.id == openModuleId }

    BackHandler(enabled = openModule != null) { openModuleId = 0 }

    if (openModule == null) {
        ModulePathScreen(
            completed = completed,
            onBack = onBack,
            onOpenModule = { module -> openModuleId = module.id },
        )
    } else {
        ModuleDetailScreen(
            module = openModule,
            completed = openModule.id in completed,
            settings = settings,
            onBack = { openModuleId = 0 },
            onComplete = { viewModel.completeModule(openModule.id) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModulePathScreen(
    completed: Set<Int>,
    onBack: () -> Unit,
    onOpenModule: (LessonModule) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SifrTopBar(
                title = stringResource(R.string.section_lessons),
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                PathHeader(completedCount = completed.size)
            }
            items(lessonModules, key = { it.id }) { module ->
                val unlocked = module.id == 1 || (module.id - 1) in completed
                ModuleCard(
                    module = module,
                    unlocked = unlocked,
                    completed = module.id in completed,
                    onClick = { onOpenModule(module) },
                )
            }
        }
    }
}

@Composable
private fun PathHeader(completedCount: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.lesson_path_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.lesson_path_intro),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = "$completedCount / ${lessonModules.size}",
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun ModuleCard(
    module: LessonModule,
    unlocked: Boolean,
    completed: Boolean,
    onClick: () -> Unit,
) {
    val container = when {
        completed -> SuccessContainer
        unlocked -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val content = when {
        completed -> OnSuccessContainer
        unlocked -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = unlocked, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container,
            disabledContentColor = content,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (completed) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.tertiaryContainer
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    completed -> Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondary,
                        modifier = Modifier.size(24.dp),
                    )
                    unlocked -> Text(
                        text = module.id.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                    else -> Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = stringResource(R.string.lesson_locked),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Text(
                text = module.title,
                style = MaterialTheme.typography.titleMedium,
            )
            if (completed) {
                Text(
                    text = stringResource(R.string.lesson_completed),
                    style = MaterialTheme.typography.bodySmall,
                )
            } else if (!unlocked) {
                Text(
                    text = stringResource(R.string.lesson_locked),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModuleDetailScreen(
    module: LessonModule,
    completed: Boolean,
    settings: AppSettings,
    onBack: () -> Unit,
    onComplete: () -> Unit,
) {
    val speaker = rememberSifrSpeaker(settings.voiceEnabled, settings.speechRate)

    LaunchedEffect(module.id) {
        speaker.stop()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            SifrTopBar(
                title = stringResource(R.string.lesson_module_label, module.id),
                onBack = onBack,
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(
                            R.string.lesson_module_counter,
                            module.id,
                            lessonModules.size,
                        ),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Text(
                        text = module.title,
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = module.intro,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }

            module.notes.forEach { note ->
                val clip = (note.audioId?.let { SifrAudio.vocab(it) } ?: SifrAudio.vocabByArabic(note.arabic) ?: SifrAudio.instruction(note.audioId.orEmpty()))
                NoteCard(
                    note = note,
                    showTransliteration = settings.showTransliteration,
                    canListen = speaker.canPlay(clip),
                    onListen = { speaker.playOrSpeak(clip, note.arabic) },
                )
            }

            module.numbers.forEach { number ->
                val clip = SifrAudio.digit(number.value)
                NumberCard(
                    number = number,
                    showTransliteration = settings.showTransliteration,
                    digitModel = settings.digitModel,
                    canListen = speaker.canPlay(clip),
                    onListen = { speaker.playOrSpeak(clip, number.masculine.arabic) },
                )
            }

            if (completed) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = SuccessContainer,
                        contentColor = OnSuccessContainer,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.lesson_completed_title),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            } else {
                Button(
                    onClick = onComplete,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 14.dp),
                ) {
                    Text(text = stringResource(R.string.lesson_mark_complete))
                }
            }
        }
    }
}

@Composable
private fun NumberCard(
    number: LessonNumber,
    showTransliteration: Boolean,
    digitModel: DigitModel,
    canListen: Boolean,
    onListen: () -> Unit,
) {
    val easternFirst = digitModel == DigitModel.EASTERN
    val firstDigit = if (easternFirst) number.eastern else number.western
    val firstLabel = stringResource(
        if (easternFirst) R.string.lesson_eastern_label_short else R.string.lesson_western_label_short,
    )
    val secondDigit = if (easternFirst) number.western else number.eastern
    val secondLabel = stringResource(
        if (easternFirst) R.string.lesson_western_label_short else R.string.lesson_eastern_label_short,
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DigitGlyph(
                    digit = firstDigit,
                    label = firstLabel,
                    containerColor = if (easternFirst) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    contentColor = if (easternFirst) {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    },
                )
                DigitGlyph(
                    digit = secondDigit,
                    label = secondLabel,
                    containerColor = if (easternFirst) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.tertiaryContainer
                    },
                    contentColor = if (easternFirst) {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    } else {
                        MaterialTheme.colorScheme.onTertiaryContainer
                    },
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                TextWithArabicDirection(
                    text = number.masculine.arabic,
                    style = MaterialTheme.typography.titleLarge,
                )
                if (showTransliteration) {
                    Text(
                        text = stringResource(
                            R.string.lesson_transliteration_format,
                            number.masculine.transliteration,
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                number.feminine?.let { feminine ->
                    TextWithArabicDirection(
                        text = feminine.arabic,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (showTransliteration) {
                        Text(
                            text = stringResource(
                                R.string.lesson_feminine_format,
                                feminine.arabic,
                                feminine.transliteration,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (canListen) {
                ListenButton(onClick = onListen)
            }
        }
    }
}

@Composable
private fun NoteCard(
    note: LessonNote,
    showTransliteration: Boolean,
    canListen: Boolean,
    onListen: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = note.french,
                style = MaterialTheme.typography.bodyLarge,
            )
            TextWithArabicDirection(
                text = note.arabic,
                style = MaterialTheme.typography.titleLarge,
            )
            if (showTransliteration) {
                Text(
                    text = stringResource(
                        R.string.lesson_transliteration_format,
                        note.transliteration,
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            if (canListen) {
                ListenButton(onClick = onListen)
            }
        }
    }
}

@Composable
private fun ListenButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = stringResource(R.string.recitation_listen))
    }
}

@Composable
private fun DigitGlyph(
    digit: String,
    label: String,
    containerColor: Color,
    contentColor: Color,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(
            modifier = Modifier
                .background(color = containerColor, shape = RoundedCornerShape(14.dp))
                .padding(horizontal = 18.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = digit,
                style = MaterialTheme.typography.headlineLarge,
                color = contentColor,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun TextWithArabicDirection(
    text: String,
    style: TextStyle,
) {
    val layoutDirection = LocalLayoutDirection.current
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        Text(
            text = text,
            style = style,
            textAlign = if (layoutDirection == LayoutDirection.Rtl) {
                TextAlign.Right
            } else {
                TextAlign.Left
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SifrTopBar(
    title: String,
    onBack: () -> Unit,
) {
    TopAppBar(
        title = {
            Text(
                text = title,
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
}
