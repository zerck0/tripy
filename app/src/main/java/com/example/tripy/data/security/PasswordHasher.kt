package com.example.tripy.data.security

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject

interface PasswordHasher {
    fun newSalt(): String
    suspend fun hash(password: String, salt: String): String
    suspend fun verify(password: String, salt: String, expectedHash: String): Boolean
}

/** PBKDF2-HMAC-SHA256 avec un sel aléatoire par utilisateur. */
class Pbkdf2PasswordHasher(private val iterations: Int) : PasswordHasher {

    @Inject constructor() : this(DEFAULT_ITERATIONS)

    private val random = SecureRandom()

    override fun newSalt(): String {
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        return Base64.getEncoder().encodeToString(salt)
    }

    // Calcul volontairement coûteux : on le sort du thread principal.
    override suspend fun hash(password: String, salt: String): String = withContext(Dispatchers.Default) {
        val spec = PBEKeySpec(password.toCharArray(), Base64.getDecoder().decode(salt), iterations, KEY_BITS)
        try {
            val key = SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
            Base64.getEncoder().encodeToString(key)
        } finally {
            spec.clearPassword()
        }
    }

    override suspend fun verify(password: String, salt: String, expectedHash: String): Boolean {
        val actual = Base64.getDecoder().decode(hash(password, salt))
        // Comparaison en temps constant.
        return MessageDigest.isEqual(actual, Base64.getDecoder().decode(expectedHash))
    }

    private companion object {
        const val ALGORITHM = "PBKDF2WithHmacSHA256"
        const val DEFAULT_ITERATIONS = 120_000
        const val SALT_BYTES = 16
        const val KEY_BITS = 256
    }
}
