package com.vanta.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.ui.graphics.toArgb
import com.vanta.app.ui.Carbon
import com.vanta.app.ui.Graphite
import com.vanta.app.ui.VantaApp
import com.vanta.app.ui.VantaTheme
import com.vanta.app.ui.VantaViewModel


class MainActivity : ComponentActivity() {
    private val vm: VantaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Carbon.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Graphite.toArgb()),
        )
        setContent { VantaTheme { VantaApp(vm) } }
    }
}
