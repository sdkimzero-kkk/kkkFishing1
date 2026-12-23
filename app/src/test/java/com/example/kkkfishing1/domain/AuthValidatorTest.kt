package com.example.kkkfishing1.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorTest {

    @Test
    fun emailValidationAcceptsValidAndRejectsInvalidFormats() {
        assertTrue(AuthValidator.isValidEmail("angler@example.com"))
        assertTrue(AuthValidator.isValidEmail("  sea.fisher+01@fishing.co.kr  "))
        assertFalse(AuthValidator.isValidEmail(""))
        assertFalse(AuthValidator.isValidEmail("not-an-email"))
        assertFalse(AuthValidator.isValidEmail("user@domain"))
        assertFalse(AuthValidator.isValidEmail("a".repeat(250) + "@b.com"))
    }

    @Test
    fun nicknameValidationEnforcesTrimmedBoundsTwoToFifteen() {
        assertFalse(AuthValidator.isValidNickname(""))
        assertFalse(AuthValidator.isValidNickname("   "))
        assertFalse(AuthValidator.isValidNickname(" 김 "))
        assertTrue(AuthValidator.isValidNickname("바다"))
        assertTrue(AuthValidator.isValidNickname("  바다낚시왕  "))
        assertTrue(AuthValidator.isValidNickname("123456789012345"))
        assertFalse(AuthValidator.isValidNickname("1234567890123456"))
    }

    @Test
    fun signUpValidationChecksAllRulesInOrder() {
        assertEquals(
            AuthValidator.ValidationError.INVALID_NICKNAME,
            AuthValidator.validateSignUp("김", "a@b.com", "123456", "123456")
        )
        assertEquals(
            AuthValidator.ValidationError.INVALID_EMAIL,
            AuthValidator.validateSignUp("낚시왕", "bad", "123456", "123456")
        )
        assertEquals(
            AuthValidator.ValidationError.PASSWORD_TOO_SHORT,
            AuthValidator.validateSignUp("낚시왕", "a@b.com", "12345", "12345")
        )
        assertEquals(
            AuthValidator.ValidationError.PASSWORD_MISMATCH,
            AuthValidator.validateSignUp("낚시왕", "a@b.com", "123456", "654321")
        )
        assertNull(
            AuthValidator.validateSignUp("낚시왕", "a@b.com", "123456", "123456")
        )
    }

    @Test
    fun googleDisplayNameNormalizesToValidNicknameBounds() {
        assertEquals("낚시인", AuthValidator.normalizeGoogleDisplayName(null))
        assertEquals("낚시인", AuthValidator.normalizeGoogleDisplayName("   "))
        assertEquals("낚시인", AuthValidator.normalizeGoogleDisplayName("김"))
        assertEquals("동해 낚시꾼", AuthValidator.normalizeGoogleDisplayName("  동해   낚시꾼  "))
        assertEquals(
            "ABCDEFGHIJKLMNO",
            AuthValidator.normalizeGoogleDisplayName("ABCDEFGHIJKLMNOPQRSTUVWXYZ")
        )
    }
}
