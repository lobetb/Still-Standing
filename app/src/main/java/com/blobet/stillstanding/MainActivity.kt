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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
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
                val view = LocalView.current
                LaunchedEffect(view, model.keepScreenOn) { view.keepScreenOn = model.keepScreenOn }
                val topActions = @Composable {
                    KeepScreenOnButton(model.keepScreenOn, model::chooseKeepScreenOn)
                    SettingsButton { showSettings = true }
                }
                SkinBackground {
                    val game = model.game
                    if (game == null) {
                        SetupScreen(
                            lastBaseHp = model.lastBaseHp,
                            lastPlayerCount = model.lastPlayerCount,
                            onStart = model::startGame,
                            onDice = { showDice = true },
                            topActions = topActions,
                        )
                    } else {
                        GameScreen(
                            game = game,
                            skull = model.skull,
                            panelTurns = model.panelTurns,
                            onAdjust = model::adjust,
                            onUndo = model::undo,
                            onRotate = model::rotatePanel,
                            onNewGame = model::endGame,
                            onDice = { showDice = true },
                            topActions = topActions,
                        )
                    }
                }
                if (showDice) DiceSheet(onDismiss = { showDice = false })
                if (showSettings) {
                    SettingsSheet(
                        model.skin, model.skull,
                        onSkin = model::chooseSkin, onSkull = model::chooseSkull,
                        onDismiss = { showSettings = false },
                    )
                }
            }
        }
    }
}
