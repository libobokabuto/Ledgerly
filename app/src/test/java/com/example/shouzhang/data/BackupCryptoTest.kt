package com.example.shouzhang.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Base64

class BackupCryptoTest {
    private val iterations = 10_000
    private val password = "test-pass-2026"
    private val plain = """{"app":"shouzhang","marker":"MANUAL-1234","note":"午饭"}"""

    @Test
    fun encryptThenDecryptRoundTrips() {
        val encrypted = BackupCrypto.encrypt(plain, password, iterations)
        assertTrue(BackupCrypto.isEncrypted(encrypted))
        assertFalse(encrypted.contains(password))
        assertFalse(encrypted.contains("MANUAL-1234"))
        assertEquals(plain, BackupCrypto.decrypt(encrypted, password))
    }

    @Test
    fun wrongPasswordIsRejectedWithClearMessage() {
        val encrypted = BackupCrypto.encrypt(plain, password, iterations)
        val error = assertThrows(BackupException::class.java) {
            BackupCrypto.decrypt(encrypted, "wrong-password")
        }
        assertEquals("备份密码不正确", error.message)
    }

    @Test
    fun tamperedCiphertextIsRejected() {
        val encrypted = BackupCrypto.encrypt(plain, password, iterations)
        val root = JSONObject(encrypted)
        val ciphertext = Base64.getDecoder().decode(root.getString("ciphertext"))
        ciphertext[0] = (ciphertext[0].toInt() xor 0x01).toByte()
        root.put("ciphertext", Base64.getEncoder().encodeToString(ciphertext))
        assertThrows(BackupException::class.java) {
            BackupCrypto.decrypt(root.toString(), password)
        }
    }

    @Test
    fun eachEncryptionUsesFreshSaltAndIv() {
        val first = BackupCrypto.encrypt(plain, password, iterations)
        val second = BackupCrypto.encrypt(plain, password, iterations)
        assertNotEquals(first, second)
        assertEquals(plain, BackupCrypto.decrypt(first, password))
        assertEquals(plain, BackupCrypto.decrypt(second, password))
    }

    @Test
    fun plainJsonIsNotTreatedAsEncrypted() {
        assertFalse(BackupCrypto.isEncrypted(plain))
        assertFalse(BackupCrypto.isEncrypted("not json"))
    }
}
