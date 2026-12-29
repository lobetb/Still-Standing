package com.blobet.stillstanding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class GameStateTest {
    @Test
    fun startsAtBaseHp() = assertEquals(40, GameState(40).hp)

    @Test
    fun addsAndRemoves() {
        val state = GameState(40).adjust(-10).adjust(-5).adjust(1)
        assertEquals(26, state.hp)
        assertEquals(listOf(-10, -5, 1), state.history)
    }

    @Test
    fun stopsAtZeroAndUndoRestoresTheRealChange() {
        val state = GameState(20).adjust(-10).adjust(-5).adjust(-10)
        assertEquals(0, state.hp)
        assertEquals(-5, state.history.last())
        assertEquals(5, state.undo().hp)
    }

    @Test
    fun removingAtZeroChangesNothing() {
        val dead = GameState(1).adjust(-1)
        assertSame(dead, dead.adjust(-10))
    }

    @Test
    fun canGoAboveBase() = assertEquals(25, GameState(20).adjust(5).hp)

    @Test
    fun undoWithoutHistoryChangesNothing() = assertEquals(GameState(20), GameState(20).undo())

    @Test
    fun undoStaysCorrectOnceOldHistoryIsDropped() {
        var state = GameState(500)
        repeat(150) { state = state.adjust(-1) }
        repeat(150) { state = state.undo() }
        assertEquals(450, state.hp)
    }

    @Test
    fun rejectsInvalidBaseHp() {
        listOf("", "0", "-5", "abc", "100000", "99999999999").forEach { assertNull(it, GameState.parseBaseHp(it)) }
        assertEquals(99_999, GameState.parseBaseHp("99999"))
    }
}
