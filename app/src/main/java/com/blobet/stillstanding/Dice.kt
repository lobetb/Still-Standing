package com.blobet.stillstanding

import kotlin.random.Random

data class DiceRoll(val sides: Int, val values: List<Int>) {
    val total: Int get() = values.sum()
    val label: String get() = if (values.size == 1) "d$sides" else "${values.size}d$sides"
}

object Dice {
    val COMMON_SIDES = listOf(4, 6, 8, 10, 12, 20, 100)
    const val MAX_COUNT = 20
    const val MAX_SIDES = 9_999

    fun roll(sides: Int, count: Int = 1, random: Random = Random.Default): DiceRoll {
        require(sides in 2..MAX_SIDES && count in 1..MAX_COUNT)
        return DiceRoll(sides, List(count) { random.nextInt(1, sides + 1) })
    }

    fun parseSides(text: String): Int? = text.trim().toIntOrNull()?.takeIf { it in 2..MAX_SIDES }
}
