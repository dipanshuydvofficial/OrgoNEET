package com.orgoneet.app

import com.orgoneet.app.util.FormatUtils
import com.orgoneet.app.util.SecurityUtils
import org.junit.Assert.*
import org.junit.Test

class OrgoUnitTest {

    @Test
    fun passwordHashing_isSaltedAndVerifiesCorrectly() {
        val saltA = SecurityUtils.generateSalt()
        val saltB = SecurityUtils.generateSalt()
        assertNotEquals(saltA, saltB)

        val hashA = SecurityUtils.hashPassword("student123", saltA)
        val hashB = SecurityUtils.hashPassword("student123", saltB)
        assertNotEquals(hashA, hashB)

        assertTrue(SecurityUtils.verifyPassword("student123", saltA, hashA))
        assertFalse(SecurityUtils.verifyPassword("wrongpass", saltA, hashA))
    }

    @Test
    fun emailValidation_acceptsValidAndRejectsInvalid() {
        assertTrue(SecurityUtils.isValidEmail("student@orgoneet.in"))
        assertTrue(SecurityUtils.isValidEmail("dr.meera+1@college.edu.in"))
        assertFalse(SecurityUtils.isValidEmail("not-an-email"))
        assertFalse(SecurityUtils.isValidEmail("user@domain"))
        assertFalse(SecurityUtils.isValidEmail(""))
    }

    @Test
    fun formatMinutes_formatsShortAndLongDurations() {
        assertEquals("45 min", FormatUtils.formatMinutes(45))
        assertEquals("1h", FormatUtils.formatMinutes(60))
        assertEquals("2h 15m", FormatUtils.formatMinutes(135))
    }
}
