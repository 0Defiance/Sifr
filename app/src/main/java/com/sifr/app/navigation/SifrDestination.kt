package com.sifr.app.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.ui.graphics.vector.ImageVector
import com.sifr.app.R

sealed class SifrDestination(
    val route: String,
    @get:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    data object Home : SifrDestination("accueil", R.string.home_title, Icons.Filled.Home)
    data object Profiles : SifrDestination("profils", R.string.home_profile_content_description, Icons.Filled.Person)
    data object Lessons : SifrDestination("lecons", R.string.section_lessons, Icons.AutoMirrored.Filled.List)
    data object Revision : SifrDestination("revision", R.string.section_revision, Icons.Filled.Refresh)
    data object Recitation : SifrDestination("recitation", R.string.section_recitation, Icons.Filled.Star)
    data object Games : SifrDestination("jeux", R.string.section_games, Icons.Filled.PlayArrow)
    data object Progress : SifrDestination("progression", R.string.section_progress, Icons.Filled.ThumbUp)
    data object Settings : SifrDestination("reglages", R.string.section_settings, Icons.Filled.Settings)

    companion object {
        val homeSections: List<SifrDestination> = listOf(
            Lessons,
            Revision,
            Recitation,
            Games,
            Progress,
            Settings,
        )
    }
}
