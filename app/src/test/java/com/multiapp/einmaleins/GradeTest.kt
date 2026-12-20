package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Test

class GradeTest {
    @Test
    fun missingOrUnknownIsVs2() {
        assertEquals(Grade.VS2, Grade.fromCode(null))
        assertEquals(Grade.VS2, Grade.fromCode(""))
        assertEquals(Grade.VS2, Grade.fromCode("XY"))
    }

    @Test
    fun codesRoundTrip() {
        Grade.entries.forEach { assertEquals(it, Grade.fromCode(it.code)) }
    }

    @Test
    fun orderAndLabels() {
        assertEquals(listOf("VS1", "VS2", "VS3", "VS4", "MS1", "MS2", "MS3", "MS4"), Grade.entries.map { it.code })
        assertEquals("4. Klasse Mittelschule", Grade.MS4.label)
        assertEquals("1. Klasse Volksschule", Grade.VS1.label)
        assertEquals(Grade.VS2, Grade.DEFAULT)
    }

    @Test
    fun keyName() {
        assertEquals("grade_3", GradeRules.key(3))
    }
}
