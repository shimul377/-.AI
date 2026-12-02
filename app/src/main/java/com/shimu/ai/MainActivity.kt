package com.shimu.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.shimu.ai.ui.nav.ShimuNavHost
import com.shimu.ai.ui.theme.ShimuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ShimuTheme { ShimuNavHost() } }
    }
}
