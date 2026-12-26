package net.alpaka.addons.features.slayer

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** The Bear line's own countdown, for when the tab list does not name Smoldering Polarization. */
class BearTimerTest {
    private val second = 1_000L
    private val minute = 60 * second
    private val hour = 60 * minute

    /** Far from 0, as a real clock is. */
    private val now = 1_000_000L

    @Test
    fun readsTheTimeFromTheTabList() {
        assertEquals("4m 39s", BearTimer.tabTime("Smoldering Polarization I: 4m 39s"))
        assertEquals("3h", BearTimer.tabTime(" Smoldering Polarization I: 3h"))
        assertEquals("54m", BearTimer.tabTime("Smoldering Polarization I 54m"))
        assertNull(BearTimer.tabTime("Active Effects: (42)"))
        assertNull(BearTimer.tabTime("Glowing Mush Mixin I: 1h 33m"))
    }

    @Test
    fun knowsTheChatLines() {
        assertTrue(BearTimer.isBearEaten("You ate a Re-heated Gummy Polar Bear!"))
        assertFalse(BearTimer.isBearEaten("Party > Alpaka: You ate a Re-heated Gummy Polar Bear!"))
        assertTrue(BearTimer.isEffectsCleared("You cleared all of your active effects!"))
    }

    @Test
    fun aBearCountsWithoutTheTabList() {
        val timer = BearTimer()
        assertNull(timer.text())
        timer.ate(now)
        assertEquals("1h 0m", timer.text())
        timer.advance(18 * minute)
        assertEquals("42m", timer.text())
        timer.ate(now)
        assertEquals("1h 42m", timer.text())
        timer.advance(2 * hour)
        assertNull(timer.text())
    }

    @Test
    fun clearedEffectsEndIt() {
        val timer = BearTimer(hour)
        timer.clear()
        assertNull(timer.text())
    }

    @Test
    fun theTabListOnlyCorrectsATimeOutsideItsRange() {
        val timer = BearTimer(42 * minute + 20 * second)
        timer.follow("42m", now)
        assertEquals(42 * minute + 20 * second, timer.remainingMs)
        timer.follow("40m", now)
        assertEquals(41 * minute, timer.remainingMs)
        timer.follow("1h 12m", now)
        assertEquals(72 * minute, timer.remainingMs)
        timer.follow("3h", now)
        assertEquals(3 * hour, timer.remainingMs)
    }

    @Test
    fun aBearIsNotTakenBackByATabListStillShowingTheOldTime() {
        val timer = BearTimer(10 * minute)
        timer.ate(now)
        timer.follow("10m", now + second)
        assertEquals(70 * minute, timer.remainingMs)
        timer.follow("10m", now + 11 * second)
        assertEquals(11 * minute, timer.remainingMs)
    }

    @Test
    fun writesTheTimeAsHypixelRoundsIt() {
        assertEquals("58s", BearTimer(58 * second).text())
        assertEquals("5m 57s", BearTimer(5 * minute + 57 * second).text())
        assertEquals("42m", BearTimer(42 * minute + 59 * second).text())
        assertEquals("1h 35m", BearTimer(95 * minute).text())
        assertEquals("3h", BearTimer(3 * hour + 59 * minute).text())
        assertEquals("45h", BearTimer(45 * hour).text())
        assertEquals("3d", BearTimer(72 * hour).text())
        assertNull(BearTimer(-5L).text())
    }
}
