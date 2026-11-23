package com.example.submanager.data.security

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordUtils {
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH = 256
    private const val SALT_SIZE = 16

    fun hashPassword(password: String): String {
        val random = SecureRandom()
        val salt = ByteArray(SALT_SIZE)
        random.nextBytes(salt)

        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        val hash = factory.generateSecret(spec).encoded

        val saltBase64 = Base64.getEncoder().encodeToString(salt)
        val hashBase64 = Base64.getEncoder().encodeToString(hash)

        return "$ITERATIONS:$saltBase64:$hashBase64"
    }

    fun verifyPassword(password: String, storedHash: String): Boolean {
        val parts = storedHash.split(":")
        if (parts.size != 3) return false

        val iterations = parts[0].toIntOrNull() ?: return false
        val salt = try {
            Base64.getDecoder().decode(parts[1])
        } catch (e: Exception) {
            return false
        }
        val expectedHash = try {
            Base64.getDecoder().decode(parts[2])
        } catch (e: Exception) {
            return false
        }

        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, expectedHash.size * 8)
        val factory = SecretKeyFactory.getInstance(ALGORITHM)
        val actualHash = factory.generateSecret(spec).encoded

        if (actualHash.size != expectedHash.size) return false

        var diff = 0
        for (i in actualHash.indices) {
            diff = diff or (actualHash[i].toInt() xor expectedHash[i].toInt())
        }
        return diff == 0
    }
}
