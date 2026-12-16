package com.example.shouzhang.data

import org.json.JSONObject
import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

class BackupException(message: String) : Exception(message)

/**
 * 整份备份 JSON 的密码加密。使用 PBKDF2-HMAC-SHA256 派生 256 位密钥，
 * 再用 AES-GCM 认证加密；盐和 IV 每次随机生成。文件里不包含明文密码，
 * 也不包含任何可以直接恢复明文的信息。
 */
object BackupCrypto {
    const val DEFAULT_ITERATIONS = 210_000
    private const val MIN_ITERATIONS = 10_000
    private const val MAX_ITERATIONS = 1_000_000
    private const val APP_ID = "shouzhang"
    private const val ENVELOPE_VERSION = 1
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val KDF = "PBKDF2WithHmacSHA256"
    private const val CIPHER = "AES-256-GCM"

    fun encrypt(
        plainText: String,
        password: String,
        iterations: Int = DEFAULT_ITERATIONS
    ): String {
        if (password.isEmpty()) throw BackupException("备份密码不能为空")
        if (iterations !in MIN_ITERATIONS..MAX_ITERATIONS) {
            throw BackupException("加密参数不正确")
        }
        val random = SecureRandom()
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val key = deriveKey(password, salt, iterations)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        val ciphertext = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        return JSONObject().apply {
            put("app", APP_ID)
            put("encrypted", true)
            put("envelopeVersion", ENVELOPE_VERSION)
            put("kdf", KDF)
            put("iterations", iterations)
            put("cipher", CIPHER)
            put("salt", encode(salt))
            put("iv", encode(iv))
            put("ciphertext", encode(ciphertext))
        }.toString(2)
    }

    fun isEncrypted(text: String): Boolean =
        runCatching { JSONObject(text).optBoolean("encrypted", false) }.getOrDefault(false)

    fun decrypt(text: String, password: String): String {
        if (password.isEmpty()) throw BackupException("请输入备份密码")
        val root = runCatching { JSONObject(text) }
            .getOrElse { throw BackupException("加密备份文件格式不正确") }
        if (root.optString("app") != APP_ID) {
            throw BackupException("不是简账的备份文件")
        }
        if (!root.optBoolean("encrypted", false)) {
            throw BackupException("这份备份没有加密")
        }
        if (root.optString("cipher") != CIPHER || root.optString("kdf") != KDF ||
            root.optInt("envelopeVersion", 0) != ENVELOPE_VERSION
        ) {
            throw BackupException("加密备份格式不受支持，请先更新简账")
        }
        val iterations = root.optInt("iterations", 0)
        if (iterations !in MIN_ITERATIONS..MAX_ITERATIONS) {
            throw BackupException("加密备份参数不正确")
        }
        val salt = decodeOrNull(root.optString("salt"))
            ?: throw BackupException("加密备份文件不完整")
        val iv = decodeOrNull(root.optString("iv"))
            ?: throw BackupException("加密备份文件不完整")
        val ciphertext = decodeOrNull(root.optString("ciphertext"))
            ?: throw BackupException("加密备份文件不完整")
        if (salt.size != SALT_BYTES || iv.size != IV_BYTES) {
            throw BackupException("加密备份文件不完整")
        }
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                deriveKey(password, salt, iterations),
                GCMParameterSpec(TAG_BITS, iv)
            )
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        } catch (_: AEADBadTagException) {
            throw BackupException("备份密码不正确")
        } catch (_: GeneralSecurityException) {
            throw BackupException("备份密码不正确")
        }
    }

    private fun deriveKey(password: String, salt: ByteArray, iterations: Int): SecretKeySpec {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(KDF)
            SecretKeySpec(factory.generateSecret(spec).encoded, "AES")
        } finally {
            spec.clearPassword()
        }
    }

    private fun encode(bytes: ByteArray): String =
        Base64.getEncoder().encodeToString(bytes)

    private fun decodeOrNull(value: String): ByteArray? {
        if (value.isEmpty()) return null
        return runCatching { Base64.getDecoder().decode(value) }.getOrNull()
    }
}
