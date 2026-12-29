package com.sifr.app.ui.lessons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sifr.app.R
import com.sifr.app.data.DigitModel
import com.sifr.app.ui.settings.SettingsViewModel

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
    viewModel: SettingsViewModel = viewModel(),
) {
    val settings by viewModel.settings.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.section_lessons),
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
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = 20.dp,
                vertical = 12.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                LessonHeader()
            }
            items(digitLessons, key = { it.value }) { lesson ->
                DigitCard(
                    lesson = lesson,
                    showTransliteration = settings.showTransliteration,
                    digitModel = settings.digitModel,
                )
            }
        }
    }
}

@Composable
private fun LessonHeader() {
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
                text = stringResource(R.string.lesson_module_label),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                text = stringResource(R.string.lesson_digits_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.lesson_digits_intro),
                style = MaterialTheme.typography.bodyLarge,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ScriptChip(
                    label = stringResource(R.string.lesson_eastern_label),
                    sample = stringResource(R.string.lesson_eastern_digits),
                    modifier = Modifier.weight(1f),
                )
                ScriptChip(
                    label = stringResource(R.string.lesson_western_label),
                    sample = stringResource(R.string.lesson_western_digits),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun ScriptChip(
    label: String,
    sample: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(14.dp),
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = sample,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DigitCard(
    lesson: DigitLesson,
    showTransliteration: Boolean,
    digitModel: DigitModel,
) {
    val easternFirst = digitModel == DigitModel.EASTERN
    val firstDigit = if (easternFirst) lesson.easternDigit else lesson.westernDigit
    val firstLabel = stringResource(
        if (easternFirst) R.string.lesson_eastern_label_short else R.string.lesson_western_label_short,
    )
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
    val secondDigit = if (easternFirst) lesson.westernDigit else lesson.easternDigit
    val secondLabel = stringResource(
        if (easternFirst) R.string.lesson_western_label_short else R.string.lesson_eastern_label_short,
    )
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
                    containerColor = firstContainer,
                    contentColor = firstContent,
                )
                DigitGlyph(
                    digit = secondDigit,
                    label = secondLabel,
                    containerColor = secondContainer,
                    contentColor = secondContent,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                TextWithArabicDirection(
                    text = lesson.arabicName,
                    style = MaterialTheme.typography.titleLarge,
                )
                if (showTransliteration) {
                    Text(
                        text = stringResource(
                            R.string.lesson_transliteration_format,
                            lesson.transliteration,
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun DigitGlyph(
    digit: String,
    label: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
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
    style: androidx.compose.ui.text.TextStyle,
) {
    val layoutDirection = LocalLayoutDirection.current
    androidx.compose.runtime.CompositionLocalProvider(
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
