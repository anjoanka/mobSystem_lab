package com.example.impactlogger

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.impactlogger.domain.engine.SmartSystemEngine
import com.example.impactlogger.presentation.main.MainScreen
import com.example.impactlogger.presentation.theme.ImpactLoggerTheme
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val engine: SmartSystemEngine by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ImpactLoggerTheme {
                MainScreen()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        engine.start()
    }

    override fun onPause() {
        engine.stop()
        super.onPause()
    }

    override fun onDestroy() {
        if (isFinishing) engine.resetAlarm()
        super.onDestroy()
    }
}
