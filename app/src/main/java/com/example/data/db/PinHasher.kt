package com.example.data.db

import android.os.Build
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PinHasher {
    private const val ITERATIONS = 100_000
    private const val KEY_BITS = 256

    fun randomSaltHex(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.toHex()
    }

    fun preferredAlgorithm(): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) "PBKDF2WithHmacSHA256" else "PBKDF2WithHmacSHA1"

    fun hashPin(pin: String, saltHex: String, algorithm: String = preferredAlgorithm()): String {
        val salt = saltHex.hexToBytes()
        return try {
            val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_BITS)
            val factory = SecretKeyFactory.getInstance(algorithm)
            factory.generateSecret(spec).encoded.toHex()
        } catch (_: Exception) {
            // Safe fallback using iterated SHA-256
            val md = MessageDigest.getInstance("SHA-256")
            var current = (saltHex + pin).toByteArray(Charsets.UTF_8)
            repeat(5000) {
                md.reset()
                md.update(salt)
                current = md.digest(current)
            }
            current.toHex()
        }
    }

    fun constantTimeEquals(a: String, b: String): Boolean {
        val ba = a.toByteArray(Charsets.UTF_8)
        val bb = b.toByteArray(Charsets.UTF_8)
        return MessageDigest.isEqual(ba, bb)
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.hexToBytes(): ByteArray {
        val clean = this.trim()
        val out = ByteArray(clean.length / 2)
        for (i in out.indices) {
            out[i] = clean.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
        return out
    }
}
