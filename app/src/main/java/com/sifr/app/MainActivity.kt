package com.sifr.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.lifecycleScope
import com.sifr.app.data.AppSettings
import com.sifr.app.data.SifrSettings
import com.sifr.app.data.UsageTracker
import com.sifr.app.navigation.SifrNavHost
import com.sifr.app.ui.theme.SifrTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = SifrSettings.get(applicationContext)
        setContent {
            val settings by store.settings.collectAsState(initial = AppSettings())
            SifrTheme {
                val density = LocalDensity.current
                CompositionLocalProvider(
                    LocalDensity provides Density(density.density, settings.textScale),
                ) {
                    SifrNavHost()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        UsageTracker.start()
    }

    override fun onStop() {
        super.onStop()
        val sessionMillis = UsageTracker.stop()
        if (sessionMillis > 0L) {
            val appContext = applicationContext
            lifecycleScope.launch(Dispatchers.IO) {
                SifrSettings.get(appContext).addUsageMillis(sessionMillis)
            }
        }
    }
}
