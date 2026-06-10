package com.example.crypto

import android.util.Log
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object SecuritySubsystem {
    const val ITERATIONS = 250000
    val SALT = "FEDERAL_SECURE_MATRIX_v1".toByteArray(Charsets.UTF_8)

    /**
     * Derives a 256-bit AES key from the master password using PBKDF2WithHmacSHA256
     */
    fun getMasterKey(password: String): ByteArray {
        val keyspec = PBEKeySpec(password.toCharArray(), SALT, ITERATIONS, 256)
        val skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return skf.generateSecret(keyspec).encoded
    }
}

object FileCryptoEngine {
    private const val ALGORITHM = "AES/GCM/NoPadding"
    private const val GCM_TAG_LENGTH = 128 // bits (16 bytes)

    /**
     * Encrypts a byte array using AES-GCM-256.
     * Returns: nonce (12 bytes) + ciphertext (includes 16-byte GCM tag appended automatically by Java Cipher)
     */
    fun encrypt(data: ByteArray, keyBytes: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(ALGORITHM)
        val nonce = ByteArray(12)
        SecureRandom().nextBytes(nonce)
        val keySpec = SecretKeySpec(keyBytes, "AES")
        val gcmSpec = GCMParameterSpec(GCM_TAG_LENGTH, nonce)
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmSpec)
        val ciphertextWithTag = cipher.doFinal(data)
        return nonce + ciphertextWithTag
    }

    /**
     * Decrypts combined byte array (nonce + ciphertext with appended GCM tag).
     */
    fun decrypt(combinedData: ByteArray, keyBytes: ByteArray): ByteArray {
        if (combinedData.size < 12 + 16) {
            throw IllegalArgumentException("Ciphertext stream too short (malformed input).")
        }
        val nonce = combinedData.copyOfRange(0, 12)
        val ciphertextWithTag = combinedData.copyOfRange(12, combinedData.size)
        val cipher = Cipher.getInstance(ALGORITHM)
        val keySpec = SecretKeySpec(keyBytes, "AES")
        val gcmSpec = GCMParameterSpec(GCM_TAG_LENGTH, nonce)
        cipher.init(Cipher.DECRYPT_MODE, keySpec, gcmSpec)
        return cipher.doFinal(ciphertextWithTag)
    }

    /**
     * Helper to convert a ByteArray to an uppercase Hex String
     */
    fun bytesToHex(bytes: ByteArray): String {
        return bytes.joinToString("") { String.format("%02X", it) }
    }

    /**
     * Helper to convert an uppercase/lowercase Hex String back to a ByteArray
     */
    fun hexToBytes(hex: String): ByteArray {
        val cleaned = hex.trim().replace(" ", "").replace("\n", "")
        if (cleaned.length % 2 != 0) {
            throw IllegalArgumentException("Hex string must have an even length")
        }
        val result = ByteArray(cleaned.length / 2)
        for (i in cleaned.indices step 2) {
            val element = cleaned.substring(i, i + 2).toInt(16).toByte()
            result[i / 2] = element
        }
        return result
    }
}
