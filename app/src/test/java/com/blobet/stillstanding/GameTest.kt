package com.blobet.stillstanding

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class GameTest {
    @Test
    fun startsAtBaseHp() = assertEquals(40, Player(40).hp)

    @Test
    fun addsAndRemoves() {
        val player = Player(40).adjust(-10).adjust(-5).adjust(1)
        assertEquals(26, player.hp)
        assertEquals(listOf(-10, -5, 1), player.history)
    }

    @Test
    fun goesBelowZeroAndComesBack() {
        val player = Player(20).adjust(-10).adjust(-5).adjust(-10)
        assertEquals(-5, player.hp)
        assertEquals(5, player.undo().hp)
        assertEquals(5, player.adjust(10).hp)
    }

    @Test
    fun undoRestoresTheRealChangeAtTheLimits() {
        val lowest = Player(1, hp = -Player.MAX_HP + 3).adjust(-10)
        assertEquals(-Player.MAX_HP, lowest.hp)
        assertSame(lowest, lowest.adjust(-1))
        assertEquals(-Player.MAX_HP + 3, lowest.undo().hp)
    }

    @Test
    fun canGoAboveBase() = assertEquals(25, Player(20).adjust(5).hp)

    @Test
    fun undoWithoutHistoryChangesNothing() = assertEquals(Player(20), Player(20).undo())

    @Test
    fun undoStaysCorrectOnceOldHistoryIsDropped() {
        var player = Player(500)
        repeat(150) { player = player.adjust(-1) }
        repeat(150) { player = player.undo() }
        assertEquals(450, player.hp)
    }

    @Test
    fun playersAreIndependent() {
        val game = Game(baseHp = 20, playerCount = 4).adjust(1, -5).adjust(3, 1).adjust(1, -1)
        assertEquals(listOf(20, 14, 20, 21), game.players.map { it.hp })
        assertEquals(listOf(20, 15, 20, 21), game.undo(1).players.map { it.hp })
        assertEquals(game, game.undo(0))
    }

    @Test
    fun rejectsInvalidBaseHp() {
        listOf("", "0", "-5", "abc", "100000", "99999999999").forEach { assertNull(it, Player.parseBaseHp(it)) }
        assertEquals(99_999, Player.parseBaseHp("99999"))
    }
}
