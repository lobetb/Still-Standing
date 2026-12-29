package com.blobet.stillstanding

import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.drawable.toDrawable

class MainActivity : AppCompatActivity() {
    private val model: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // Avoids a white flash before the first frame of a dark skin.
        val night = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        val startSkin = skinOf(model.skin, night == Configuration.UI_MODE_NIGHT_YES)
        window.setBackgroundDrawable(startSkin.background.toArgb().toDrawable())
        setContent {
            val skin = skinOf(model.skin, isSystemInDarkTheme())
            LaunchedEffect(skin.dark) {
                val bars = if (skin.dark) SystemBarStyle.dark(Color.TRANSPARENT)
                else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(bars, bars)
            }
            SkinTheme(skin) {
                var showDice by rememberSaveable { mutableStateOf(false) }
                var showSettings by rememberSaveable { mutableStateOf(false) }
                SkinBackground {
                    val game = model.game
                    if (game == null) {
                        SetupScreen(
                            lastBaseHp = model.lastBaseHp,
                            onStart = model::startGame,
                            onDice = { showDice = true },
                            onSettings = { showSettings = true },
                        )
                    } else {
                        GameScreen(
                            game = game,
                            onAdjust = model::adjust,
                            onUndo = model::undo,
                            onNewGame = model::endGame,
                            onDice = { showDice = true },
                            onSettings = { showSettings = true },
                        )
                    }
                }
                if (showDice) DiceSheet(onDismiss = { showDice = false })
                if (showSettings) {
                    SettingsSheet(model.skin, onSkin = model::chooseSkin, onDismiss = { showSettings = false })
                }
            }
        }
    }
}
