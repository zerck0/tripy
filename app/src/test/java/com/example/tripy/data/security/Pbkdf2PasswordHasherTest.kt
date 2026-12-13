package com.example.tripy.data.security

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Pbkdf2PasswordHasherTest {

    // Peu d'itérations pour garder les tests rapides ; l'algorithme est le même.
    private val hasher = Pbkdf2PasswordHasher(iterations = 1_000)

    @Test
    fun `le bon mot de passe est accepté`() = runTest {
        val salt = hasher.newSalt()
        val hash = hasher.hash("motdepasse", salt)
        assertTrue(hasher.verify("motdepasse", salt, hash))
    }

    @Test
    fun `un mauvais mot de passe est refusé`() = runTest {
        val salt = hasher.newSalt()
        val hash = hasher.hash("motdepasse", salt)
        assertFalse(hasher.verify("motdepasse2", salt, hash))
    }

    @Test
    fun `le hash ne contient pas le mot de passe en clair`() = runTest {
        val hash = hasher.hash("motdepasse", hasher.newSalt())
        assertFalse(hash.contains("motdepasse"))
    }

    @Test
    fun `deux sels différents donnent deux hash différents`() = runTest {
        val salt1 = hasher.newSalt()
        val salt2 = hasher.newSalt()
        assertNotEquals(salt1, salt2)
        assertNotEquals(hasher.hash("motdepasse", salt1), hasher.hash("motdepasse", salt2))
    }
}
