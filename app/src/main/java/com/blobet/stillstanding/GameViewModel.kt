package com.blobet.stillstanding

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel

/** Holds the game and the chosen skin; every change is saved so the game survives closing the app. */
class GameViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("still_standing", Context.MODE_PRIVATE)

    /** Null when no game is going: the app then asks for the base HP. */
    var game by mutableStateOf(prefs.readGame())
        private set

    var lastBaseHp by mutableStateOf(prefs.getInt(LAST_BASE, 0).takeIf { it > 0 })
        private set

    var skin by mutableStateOf(SkinId.fromKey(prefs.getString(SKIN, null)))
        private set

    fun startGame(baseHp: Int) {
        lastBaseHp = baseHp
        prefs.edit { putInt(LAST_BASE, baseHp) }
        save(GameState(baseHp))
    }

    fun endGame() = save(null)

    fun adjust(amount: Int) {
        game?.let { save(it.adjust(amount)) }
    }

    fun undo() {
        game?.let { save(it.undo()) }
    }

    fun chooseSkin(id: SkinId) {
        skin = id
        prefs.edit { putString(SKIN, id.key) }
    }

    private fun save(state: GameState?) {
        game = state
        prefs.edit {
            if (state == null) {
                remove(BASE)
                remove(HP)
                remove(HISTORY)
            } else {
                putInt(BASE, state.baseHp)
                putInt(HP, state.hp)
                putString(HISTORY, state.history.joinToString(","))
            }
        }
    }

    private fun SharedPreferences.readGame(): GameState? {
        val base = getInt(BASE, 0)
        if (base <= 0) return null
        val history = getString(HISTORY, "").orEmpty().split(",").mapNotNull { it.toIntOrNull() }
        return GameState(base, getInt(HP, base), history)
    }

    private companion object {
        const val BASE = "base_hp"
        const val HP = "hp"
        const val HISTORY = "history"
        const val LAST_BASE = "last_base_hp"
        const val SKIN = "skin"
    }
}
