package com.sifr.app.ui.games

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sifr.app.data.ActivityProgress
import com.sifr.app.data.ArabicGender
import com.sifr.app.data.ArabicNumbers
import com.sifr.app.data.SifrProgress
import com.sifr.app.data.SifrSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

const val DAILY_ROUNDS = 5

enum class DailyKind { CLOCK, DATE, MONEY, TEMPERATURE }

data class DailyOption(
    val text: String = "",
    val number: Int? = null,
    val unit: String = "",
    val spoken: String = "",
)

data class DailyQuestion(
    val kind: DailyKind,
    val hour: Int = 0,
    val minute: Int = 0,
    val day: Int = 0,
    val month: Int = 0,
    val coins: List<Int> = emptyList(),
    val arabic: String = "",
    val transliteration: String = "",
    val options: List<DailyOption>,
    val answerIndex: Int,
)

data class DailyUiState(
    val started: Boolean = false,
    val level: GameLevel = GameLevel.FACILE,
    val questions: List<DailyQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedIndex: Int? = null,
    val score: Int = 0,
    val finished: Boolean = false,
) {
    val currentQuestion: DailyQuestion
        get() = questions[currentIndex]

    val isAnswered: Boolean
        get() = selectedIndex != null

    val isCorrect: Boolean
        get() = selectedIndex == currentQuestion.answerIndex
}

private val HOUR_NAMES = listOf(
    "السَّاعَةُ الوَاحِدَة" to "as-sa'a al-wahida",
    "السَّاعَةُ الثَّانِيَة" to "as-sa'a ath-thaniya",
    "السَّاعَةُ الثَّالِثَة" to "as-sa'a ath-thalitha",
    "السَّاعَةُ الرَّابِعَة" to "as-sa'a ar-rabi'a",
    "السَّاعَةُ الخَامِسَة" to "as-sa'a al-khamisa",
    "السَّاعَةُ السَّادِسَة" to "as-sa'a as-sadisa",
    "السَّاعَةُ السَّابِعَة" to "as-sa'a as-sabi'a",
    "السَّاعَةُ الثَّامِنَة" to "as-sa'a ath-thamina",
    "السَّاعَةُ التَّاسِعَة" to "as-sa'a at-tasi'a",
    "السَّاعَةُ العَاشِرَة" to "as-sa'a al-'achira",
    "السَّاعَةُ الحَادِيَةَ عَشْرَة" to "as-sa'a al-hadiya 'achra",
    "السَّاعَةُ الثَّانِيَةَ عَشْرَة" to "as-sa'a ath-thaniya 'achra",
)

private val MONTHS = listOf(
    "يَنَايِر" to "yanayir",
    "فِبْرَايِر" to "fabrayir",
    "مَارْس" to "mars",
    "أَبْرِيل" to "abril",
    "مَايُو" to "mayou",
    "يُونِيُو" to "youniyou",
    "يُولِيُو" to "youliyou",
    "أَغُسْتُس" to "aghoustous",
    "سِبْتَمْبِر" to "sibtambir",
    "أُكْتُوبِر" to "ouktoubir",
    "نُوفَمْبِر" to "noufambir",
    "دِيسَمْبِر" to "disambir",
)

private const val DINAR = "دِينَار"
private const val DEGREE = "دَرَجَة"
private const val DEGREE_CELSIUS = "دَرَجَة مِئَوِيَّة"
private const val NEGATIVE_PREFIX = "سَالِب "
private const val NEGATIVE_TRANSLIT = "salib "

@OptIn(ExperimentalCoroutinesApi::class)
class DailyGameViewModel(application: Application) : AndroidViewModel(application) {
    private val store = SifrProgress.get(application)
    private val settingsStore = SifrSettings.get(application)
    private val sound = GameSound()
    private var soundEnabled = true
    private var activeProfile = "Lina"

    init {
        viewModelScope.launch {
            settingsStore.settings.collect {
                soundEnabled = it.soundEnabled
                activeProfile = it.activeProfile
            }
        }
    }

    private val _uiState = MutableStateFlow(DailyUiState())
    val uiState: StateFlow<DailyUiState> = _uiState.asStateFlow()

    val progress: StateFlow<ActivityProgress> = settingsStore.settings
        .map { it.activeProfile }
        .distinctUntilChanged()
        .flatMapLatest { profile -> store.progress(profile).map { it.daily } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActivityProgress())

    fun start(level: GameLevel) {
        _uiState.value = DailyUiState(
            started = true,
            level = level,
            questions = buildQuestions(level),
        )
    }

    fun selectAnswer(index: Int) {
        val state = _uiState.value
        if (!state.started || state.isAnswered || state.finished) return
        val correct = index == state.currentQuestion.answerIndex
        _uiState.value = state.copy(
            selectedIndex = index,
            score = if (correct) state.score + 1 else state.score,
        )
        sound.play(correct, soundEnabled)
    }

    fun nextQuestion() {
        val state = _uiState.value
        if (!state.started || !state.isAnswered || state.finished) return
        if (state.currentIndex == state.questions.lastIndex) {
            _uiState.value = state.copy(finished = true)
            val score = state.score
            viewModelScope.launch { store.recordDaily(activeProfile, score) }
        } else {
            _uiState.value = state.copy(
                currentIndex = state.currentIndex + 1,
                selectedIndex = null,
            )
        }
    }

    fun restart() {
        val state = _uiState.value
        _uiState.value = DailyUiState(
            started = true,
            level = state.level,
            questions = buildQuestions(state.level),
        )
    }

    override fun onCleared() {
        sound.release()
        super.onCleared()
    }

    private fun buildQuestions(level: GameLevel): List<DailyQuestion> {
        val kinds = (DailyKind.entries + DailyKind.entries.random()).shuffled()
        return kinds.map { kind ->
            when (kind) {
                DailyKind.CLOCK -> buildClockQuestion(level)
                DailyKind.DATE -> buildDateQuestion()
                DailyKind.MONEY -> buildMoneyQuestion(level)
                DailyKind.TEMPERATURE -> buildTemperatureQuestion(level)
            }
        }
    }

    private fun clockText(hour: Int, minute: Int): Pair<String, String> {
        val displayHour = if (minute == 45) (hour % 12) + 1 else hour
        val (name, translit) = HOUR_NAMES[displayHour - 1]
        return when (minute) {
            15 -> (name + " وَالرُّبُع") to (translit + " wa-r-roubou'")
            30 -> (name + " وَالنِّصْف") to (translit + " wa-n-nisf")
            45 -> (name + " إِلَّا رُبُعًا") to (translit + " illa roubou'an")
            else -> name to translit
        }
    }

    private fun buildClockQuestion(level: GameLevel): DailyQuestion {
        val minuteChoices = when (level) {
            GameLevel.FACILE -> listOf(0)
            GameLevel.MOYEN -> listOf(0, 30)
            GameLevel.DIFFICILE -> listOf(0, 15, 30, 45)
        }
        val hour = Random.nextInt(1, 13)
        val minute = minuteChoices.random()
        val answer = clockText(hour, minute).first
        val optionTexts = mutableListOf(answer)
        var guard = 0
        while (optionTexts.size < 4 && guard < 100) {
            guard++
            val candidate = clockText(Random.nextInt(1, 13), minuteChoices.random()).first
            if (candidate !in optionTexts) optionTexts.add(candidate)
        }
        val shuffled = optionTexts.shuffled()
        return DailyQuestion(
            kind = DailyKind.CLOCK,
            hour = hour,
            minute = minute,
            options = shuffled.map { DailyOption(text = it, spoken = it) },
            answerIndex = shuffled.indexOf(answer),
        )
    }

    private fun buildDateQuestion(): DailyQuestion {
        val day = Random.nextInt(1, 29)
        val month = Random.nextInt(1, 13)
        val correct = month - 1
        val optionIndexes = mutableSetOf(correct)
        while (optionIndexes.size < 4) optionIndexes.add(Random.nextInt(0, 12))
        val shuffled = optionIndexes.shuffled()
        return DailyQuestion(
            kind = DailyKind.DATE,
            day = day,
            month = month,
            options = shuffled.map { DailyOption(text = MONTHS[it].first, spoken = MONTHS[it].first) },
            answerIndex = shuffled.indexOf(correct),
        )
    }

    private fun buildMoneyQuestion(level: GameLevel): DailyQuestion {
        val coinSet = when (level) {
            GameLevel.FACILE -> listOf(1, 5, 10, 20)
            GameLevel.MOYEN -> listOf(5, 10, 20, 50)
            GameLevel.DIFFICILE -> listOf(10, 20, 50, 100, 200)
        }
        val count = when (level) {
            GameLevel.FACILE -> Random.nextInt(2, 4)
            GameLevel.MOYEN -> Random.nextInt(2, 5)
            GameLevel.DIFFICILE -> Random.nextInt(3, 6)
        }
        val coins = List(count) { coinSet.random() }.sortedDescending()
        val total = coins.sum()
        val candidates = mutableSetOf(total)
        var guard = 0
        while (candidates.size < 4 && guard < 100) {
            guard++
            val delta = Random.nextInt(1, 30) * (if (Random.nextBoolean()) 1 else -1)
            val candidate = total + delta
            if (candidate > 0) candidates.add(candidate)
        }
        var extra = total + 1
        while (candidates.size < 4) {
            candidates.add(extra)
            extra++
        }
        val shuffled = candidates.shuffled()
        return DailyQuestion(
            kind = DailyKind.MONEY,
            coins = coins,
            options = shuffled.map { value ->
                DailyOption(
                    number = value,
                    unit = DINAR,
                    spoken = ArabicNumbers.name(value, ArabicGender.MASCULINE).arabic + " " + DINAR,
                )
            },
            answerIndex = shuffled.indexOf(total),
        )
    }

    private fun buildTemperatureQuestion(level: GameLevel): DailyQuestion {
        val range = when (level) {
            GameLevel.FACILE -> 0..20
            GameLevel.MOYEN -> 0..35
            GameLevel.DIFFICILE -> -10..45
        }
        val value = Random.nextInt(range.first, range.last + 1)
        val name = ArabicNumbers.name(abs(value), ArabicGender.FEMININE)
        val arabic = (if (value < 0) NEGATIVE_PREFIX else "") + name.arabic + " " + DEGREE
        val transliteration = (if (value < 0) NEGATIVE_TRANSLIT else "") + name.transliteration + " daraja"
        val candidates = mutableSetOf(value)
        var guard = 0
        while (candidates.size < 4 && guard < 100) {
            guard++
            val candidate = value + Random.nextInt(-6, 7)
            if (candidate in range && candidate != value) candidates.add(candidate)
        }
        var extra = range.first
        while (candidates.size < 4) {
            candidates.add(extra)
            extra++
        }
        val shuffled = candidates.shuffled()
        return DailyQuestion(
            kind = DailyKind.TEMPERATURE,
            arabic = arabic,
            transliteration = transliteration,
            options = shuffled.map { optionValue ->
                val spokenName = ArabicNumbers.name(abs(optionValue), ArabicGender.FEMININE).arabic
                DailyOption(
                    number = optionValue,
                    unit = "°",
                    spoken = (if (optionValue < 0) NEGATIVE_PREFIX else "") + spokenName + " " + DEGREE_CELSIUS,
                )
            },
            answerIndex = shuffled.indexOf(value),
        )
    }
}
