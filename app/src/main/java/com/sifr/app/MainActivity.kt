package com.sifr.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.sifr.app.navigation.SifrNavHost
import com.sifr.app.ui.theme.SifrTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SifrTheme {
                SifrNavHost()
            }
        }
    }
}
