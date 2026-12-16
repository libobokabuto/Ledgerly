package com.example.shouzhang.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * 自动备份密码的安全存储。
 *
 * 偏好设置里只保存 Android Keystore AES-GCM 加密后的密文和 IV；
 * 明文密码不落盘、不写日志。Keystore 密钥丢失或被系统清除时，
 * 已保存的备份密码不可恢复，需要用户重新设置。
 */
object BackupSecretStore {
    private const val PREFS = "shouzhang_auto_backup_secure"
    private const val KEY_BLOB = "backup_password_v1"
    private const val KEY_ALIAS = "shouzhang_auto_backup_password"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val TAG_BITS = 128

    fun hasPassword(context: Context): Boolean =
        prefs(context).getString(KEY_BLOB, null)?.isNotBlank() == true

    fun setPassword(context: Context, password: String) {
        if (password.isEmpty()) throw BackupException("备份密码不能为空")
        try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            // Keystore 要求由系统生成随机 IV（调用方自带 IV 会被拒绝）。
            cipher.init(Cipher.ENCRYPT_MODE, loadOrCreateKey())
            val iv = cipher.iv
            val encrypted = cipher.doFinal(password.toByteArray(Charsets.UTF_8))
            val blob = encode(iv) + ":" + encode(encrypted)
            prefs(context).edit().putString(KEY_BLOB, blob).apply()
        } catch (e: BackupException) {
            throw e
        } catch (_: Exception) {
            throw BackupException("无法使用系统密钥保存备份密码")
        }
    }

    fun getPassword(context: Context): String? {
        val blob = prefs(context).getString(KEY_BLOB, null)?.takeIf { it.isNotBlank() }
            ?: return null
        val parts = blob.split(":", limit = 2)
        if (parts.size != 2) throw BackupException("备份密码不可用，请重新设置加密密码")
        return try {
            val iv = decode(parts[0])
            val encrypted = decode(parts[1])
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                loadOrCreateKey(),
                GCMParameterSpec(TAG_BITS, iv)
            )
            String(cipher.doFinal(encrypted), Charsets.UTF_8)
        } catch (_: Exception) {
            throw BackupException("备份密码不可用，请重新设置加密密码")
        }
    }

    fun clear(context: Context) {
        prefs(context).edit().remove(KEY_BLOB).apply()
        runCatching {
            val keyStore = KeyStore.getInstance(KEY_PROVIDER).apply { load(null) }
            if (keyStore.containsAlias(KEY_ALIAS)) keyStore.deleteEntry(KEY_ALIAS)
        }
    }

    private fun loadOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEY_PROVIDER).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEY_PROVIDER)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setUserAuthenticationRequired(false)
                .build()
        )
        return generator.generateKey()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun encode(bytes: ByteArray): String =
        Base64.getEncoder().encodeToString(bytes)

    private fun decode(value: String): ByteArray =
        Base64.getDecoder().decode(value)

    private const val KEY_PROVIDER = "AndroidKeyStore"
}
