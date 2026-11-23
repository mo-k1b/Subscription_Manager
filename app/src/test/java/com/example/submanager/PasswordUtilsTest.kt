package com.example.submanager

import com.example.submanager.data.security.PasswordUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class PasswordUtilsTest {

    @Test
    fun testHashPasswordFormat() {
        val password = "StrongPassword123!"
        val hashString = PasswordUtils.hashPassword(password)
        val parts = hashString.split(":")

        assertEquals(3, parts.size)
        assertEquals("120000", parts[0])

        // Verify Base64 decoding of salt and hash
        val saltBytes = Base64.getDecoder().decode(parts[1])
        val hashBytes = Base64.getDecoder().decode(parts[2])

        assertEquals(16, saltBytes.size)
        assertEquals(32, hashBytes.size) // 256 bits = 32 bytes
    }

    @Test
    fun testVerifyPasswordSuccess() {
        val password = "UserSecretPass#2025"
        val hashString = PasswordUtils.hashPassword(password)

        assertTrue(PasswordUtils.verifyPassword(password, hashString))
    }

    @Test
    fun testVerifyPasswordWrongPassword() {
        val password = "UserSecretPass#2025"
        val wrongPassword = "WrongSecretPass#2025"
        val hashString = PasswordUtils.hashPassword(password)

        assertFalse(PasswordUtils.verifyPassword(wrongPassword, hashString))
    }

    @Test
    fun testVerifyPasswordInvalidHashFormat() {
        assertFalse(PasswordUtils.verifyPassword("anyPassword", "invalid_hash_string"))
        assertFalse(PasswordUtils.verifyPassword("anyPassword", "100:invalidBase64:invalidBase64"))
    }

    @Test
    fun testSaltRandomness() {
        val password = "SamePassword"
        val hash1 = PasswordUtils.hashPassword(password)
        val hash2 = PasswordUtils.hashPassword(password)

        assertNotEquals(hash1, hash2)
        assertTrue(PasswordUtils.verifyPassword(password, hash1))
        assertTrue(PasswordUtils.verifyPassword(password, hash2))
    }
}
