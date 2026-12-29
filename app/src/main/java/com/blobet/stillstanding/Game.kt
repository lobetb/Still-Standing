package com.blobet.stillstanding

/** One player. [history] holds the changes really applied, oldest first, so they can be undone. */
data class Player(
    val baseHp: Int,
    val hp: Int = baseHp,
    val history: List<Int> = emptyList(),
) {
    /** HP may rise above the base (bonus HP, life gain...) and drop below 0. */
    fun adjust(amount: Int): Player {
        val newHp = (hp + amount).coerceIn(-MAX_HP, MAX_HP)
        if (newHp == hp) return this
        return copy(hp = newHp, history = (history + (newHp - hp)).takeLast(MAX_HISTORY))
    }

    fun undo(): Player {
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

/** A running game of 1 to [MAX_PLAYERS] players, who all start with the same HP. */
data class Game(val players: List<Player>) {
    constructor(baseHp: Int, playerCount: Int) : this(List(playerCount) { Player(baseHp) })

    fun adjust(index: Int, amount: Int) = update(index) { it.adjust(amount) }

    fun undo(index: Int) = update(index) { it.undo() }

    private fun update(index: Int, change: (Player) -> Player) =
        Game(players.mapIndexed { i, player -> if (i == index) change(player) else player })

    companion object {
        const val MAX_PLAYERS = 4
    }
}
