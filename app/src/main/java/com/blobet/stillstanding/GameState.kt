package com.blobet.stillstanding

/** One running game. [history] holds the changes really applied, oldest first, so they can be undone. */
data class GameState(
    val baseHp: Int,
    val hp: Int = baseHp,
    val history: List<Int> = emptyList(),
) {
    /** HP never drops below 0, but may rise above the base (bonus HP, life gain...). */
    fun adjust(amount: Int): GameState {
        val newHp = (hp + amount).coerceIn(0, MAX_HP)
        if (newHp == hp) return this
        return copy(hp = newHp, history = (history + (newHp - hp)).takeLast(MAX_HISTORY))
    }

    fun undo(): GameState {
        val last = history.lastOrNull() ?: return this
        return copy(hp = hp - last, history = history.dropLast(1))
    }

    companion object {
        const val MAX_HP = 99_999
        private const val MAX_HISTORY = 100

        /** Returns the base HP typed by the user, or null if it can't start a game. */
        fun parseBaseHp(text: String): Int? = text.trim().toIntOrNull()?.takeIf { it in 1..MAX_HP }
    }
}
