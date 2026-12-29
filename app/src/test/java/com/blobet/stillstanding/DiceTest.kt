package com.blobet.stillstanding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class DiceTest {
    @Test
    fun everyFaceComesUpAndNothingElse() {
        val random = Random(1)
        for (sides in Dice.COMMON_SIDES + listOf(2, 3, 7)) {
            val seen = (1..sides * 50).flatMap { Dice.roll(sides, 1, random).values }.toSortedSet()
            assertEquals((1..sides).toSortedSet(), seen)
        }
    }

    @Test
    fun rollsSeveralDice() {
        val roll = Dice.roll(6, 3)
        assertEquals(3, roll.values.size)
        assertEquals(roll.values.sum(), roll.total)
        assertEquals("3d6", roll.label)
        assertEquals("d20", Dice.roll(20).label)
    }

    @Test
    fun rejectsInvalidSides() {
        listOf("", "0", "1", "x", "10000").forEach { assertNull(it, Dice.parseSides(it)) }
        assertEquals(7, Dice.parseSides("7"))
    }
}
