package com.yahya.frameplayer.core.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class AppDestinationTest {
    @Test
    fun `home is the initial destination`() {
        assertEquals(AppDestination.Home, AppDestination.initial())
    }

    @Test
    fun `each primary destination has a stable navigation label`() {
        assertEquals("Home", AppDestination.Home.label)
        assertEquals("Shorts", AppDestination.Shorts.label)
        assertEquals("Library", AppDestination.Library.label)
        assertEquals("Online", AppDestination.Online.label)
    }

    @Test
    fun `all primary destinations are represented exactly once`() {
        assertEquals(
            listOf(AppDestination.Home, AppDestination.Shorts, AppDestination.Library, AppDestination.Online),
            AppDestination.primaryDestinations
        )
    }
}
