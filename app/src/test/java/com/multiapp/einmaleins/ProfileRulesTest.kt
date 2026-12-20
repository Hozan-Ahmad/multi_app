package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProfileRulesTest {
    @Test
    fun cleansNames() {
        assertEquals("Lea Marie", ProfileRules.cleanName("  Lea   Marie "))
        assertNull(ProfileRules.cleanName("   "))
        assertEquals(ProfileRules.MAX_NAME, ProfileRules.cleanName("A".repeat(40))!!.length)
    }

    @Test
    fun firstChildKeepsExistingProgress() {
        assertEquals("progress", ProfileRules.progressFile(1))
        assertEquals("progress_2", ProfileRules.progressFile(2))
    }
}
