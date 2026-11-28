package com.alisohrabi.essential4000

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.alisohrabi.essential4000.data.Prefs
import com.alisohrabi.essential4000.data.WordRepository
import com.alisohrabi.essential4000.tts.Speaker
import com.alisohrabi.essential4000.ui.AppRoot
import com.alisohrabi.essential4000.ui.theme.Essential4000Theme

class MainActivity : ComponentActivity() {

    private lateinit var speaker: Speaker

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        val prefs = Prefs(this)
        speaker = Speaker(this)
        speaker.rate = prefs.speechRate
        speaker.accentUk = prefs.accentUk

        val words = WordRepository.load(this)
        val appState = AppState(words, prefs, speaker)

        setContent {
            Essential4000Theme {
                AppRoot(appState)
            }
        }
    }

    override fun onDestroy() {
        speaker.shutdown()
        super.onDestroy()
    }
}
