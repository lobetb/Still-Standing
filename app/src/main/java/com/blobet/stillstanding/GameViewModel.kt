package com.blobet.stillstanding

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel

/** What to show when a player reaches 0 HP. */
data class SkullOptions(val shown: Boolean = true, val animated: Boolean = true)

/** Holds the game and the settings; every change is saved so the game survives closing the app. */
class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("still_standing", Context.MODE_PRIVATE)

    /** Null when no game is going: the app then asks for the base HP. */
    var game by mutableStateOf(prefs.readGame())
        private set

    var lastBaseHp by mutableStateOf(prefs.getInt(LAST_BASE, 0).takeIf { it > 0 })
        private set

    var lastPlayerCount by mutableStateOf(prefs.getInt(LAST_PLAYERS, 1).coerceIn(1, Game.MAX_PLAYERS))
        private set

    var skin by mutableStateOf(SkinId.fromKey(prefs.getString(SKIN, null)))
        private set

    var skull by mutableStateOf(SkullOptions(prefs.getBoolean(SKULL, true), prefs.getBoolean(SKULL_ANIMATED, true)))
        private set

    /** Quarter turns of each player's panel. Kept between games, as people tend to keep their seats. */
    var panelTurns by mutableStateOf(List(Game.MAX_PLAYERS) { prefs.getInt("$TURNS$it", 0) })
        private set

    var keepScreenOn by mutableStateOf(prefs.getBoolean(KEEP_SCREEN_ON, false))
        private set

    fun startGame(baseHp: Int, playerCount: Int) {
        lastBaseHp = baseHp
        lastPlayerCount = playerCount
        prefs.edit { putInt(LAST_BASE, baseHp).putInt(LAST_PLAYERS, playerCount) }
        save(Game(baseHp, playerCount))
    }

    fun endGame() = save(null)

    fun adjust(player: Int, amount: Int) {
        game?.let { save(it.adjust(player, amount)) }
    }

    fun undo(player: Int) {
        game?.let { save(it.undo(player)) }
    }

    fun rotatePanel(player: Int) {
        val turns = (panelTurns[player] + 1) % 4
        panelTurns = panelTurns.mapIndexed { i, old -> if (i == player) turns else old }
        prefs.edit { putInt("$TURNS$player", turns) }
    }

    fun chooseSkin(id: SkinId) {
        skin = id
        prefs.edit { putString(SKIN, id.key) }
    }

    fun chooseSkull(options: SkullOptions) {
        skull = options
        prefs.edit { putBoolean(SKULL, options.shown).putBoolean(SKULL_ANIMATED, options.animated) }
    }

    fun chooseKeepScreenOn(on: Boolean) {
        keepScreenOn = on
        prefs.edit { putBoolean(KEEP_SCREEN_ON, on) }
    }

    private fun save(state: Game?) {
        game = state
        prefs.edit {
            if (state == null) {
                remove(BASE)
                return@edit
            }
            putInt(BASE, state.players.first().baseHp)
            putInt(PLAYERS, state.players.size)
            state.players.forEachIndexed { i, player ->
                putInt(HP + suffix(i), player.hp)
                putString(HISTORY + suffix(i), player.history.joinToString(","))
            }
        }
    }

    private fun SharedPreferences.readGame(): Game? {
        val base = getInt(BASE, 0)
        if (base <= 0) return null
        return Game(
            List(getInt(PLAYERS, 1).coerceIn(1, Game.MAX_PLAYERS)) { i ->
                val history = getString(HISTORY + suffix(i), "").orEmpty().split(",").mapNotNull { it.toIntOrNull() }
                Player(base, getInt(HP + suffix(i), base), history)
            },
        )
    }

    /** The first player has no suffix, so games saved by version 1.0 still load. */
    private fun suffix(player: Int) = if (player == 0) "" else "_$player"

    private companion object {
        const val BASE = "base_hp"
        const val PLAYERS = "players"
        const val HP = "hp"
        const val HISTORY = "history"
        const val LAST_BASE = "last_base_hp"
        const val LAST_PLAYERS = "last_players"
        const val TURNS = "panel_turns_"
        const val SKIN = "skin"
        const val SKULL = "skull"
        const val KEEP_SCREEN_ON = "keep_screen_on"
        const val SKULL_ANIMATED = "skull_animated"
    }
}
