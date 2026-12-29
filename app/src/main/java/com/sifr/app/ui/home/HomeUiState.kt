package com.sifr.app.ui.home

data class HomeUiState(
    val learnerName: String = "Lina",
    val level: Int = 1,
    val dailyGoalMinutes: Int = 10,
    val completedMinutes: Int = 0,
    val nextLessonModule: Int = 1,
    val nextLessonTitle: String = "Les chiffres de 0 à 9",
    val nextLessonSubtitle: String = "Découvre ٠ ١ ٢ ٣ ٤ ٥ ٦ ٧ ٨ ٩",
    val nextLessonProgress: Float = 0.25f,
)
