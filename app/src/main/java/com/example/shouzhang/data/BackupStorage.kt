package com.example.shouzhang.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import java.io.IOException

data class BackupFile(
    val name: String,
    val documentId: String,
    val lastModified: Long
)

/**
 * 通过 SAF 访问用户选择的本地备份文件夹。只依赖系统 DocumentsContract，
 * 不请求存储权限，也不访问文件夹之外的内容。
 */
object BackupStorage {
    const val AUTO_PREFIX = "shouzhang-auto-"
    private const val MIME_JSON = "application/json"

    fun hasPersistedWriteAccess(context: Context, treeUri: Uri): Boolean =
        context.contentResolver.persistedUriPermissions.any {
            it.uri == treeUri && it.isWritePermission
        }

    fun folderName(context: Context, treeUri: Uri): String? {
        val resolver = context.contentResolver
        return runCatching {
            resolver.query(
                treeDocumentUri(treeUri),
                arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
    }

    fun listAutoBackups(context: Context, treeUri: Uri): List<BackupFile> {
        val resolver = context.contentResolver
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(
            treeUri,
            DocumentsContract.getTreeDocumentId(treeUri)
        )
        val result = mutableListOf<BackupFile>()
        resolver.query(
            childrenUri,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED
            ),
            null,
            null,
            null
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIndex = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val modifiedIndex = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
            while (cursor.moveToNext()) {
                val name = if (nameIndex >= 0) cursor.getString(nameIndex) else null
                val id = if (idIndex >= 0) cursor.getString(idIndex) else null
                if (name != null && id != null && name.startsWith(AUTO_PREFIX) &&
                    name.endsWith(".json", ignoreCase = true)
                ) {
                    result += BackupFile(
                        name = name,
                        documentId = id,
                        lastModified = if (modifiedIndex >= 0 && !cursor.isNull(modifiedIndex)) {
                            cursor.getLong(modifiedIndex)
                        } else {
                            0L
                        }
                    )
                }
            }
        } ?: throw IOException("无法读取备份文件夹")
        return result
    }

    fun writeText(
        context: Context,
        treeUri: Uri,
        displayName: String,
        content: String
    ): String {
        val resolver = context.contentResolver
        val documentUri = DocumentsContract.createDocument(
            resolver,
            treeDocumentUri(treeUri),
            MIME_JSON,
            displayName
        ) ?: throw IOException("无法在备份文件夹创建文件")
        try {
            resolver.openOutputStream(documentUri, "w")?.use { output ->
                output.write(content.toByteArray(Charsets.UTF_8))
                output.flush()
            } ?: throw IOException("无法写入备份文件")
        } catch (e: Exception) {
            runCatching { DocumentsContract.deleteDocument(resolver, documentUri) }
            throw e
        }
        return displayName
    }

    fun delete(context: Context, treeUri: Uri, file: BackupFile) {
        val documentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, file.documentId)
        val deleted = DocumentsContract.deleteDocument(context.contentResolver, documentUri)
        if (!deleted) throw IOException("无法删除旧备份 ${file.name}")
    }

    private fun treeDocumentUri(treeUri: Uri): Uri =
        DocumentsContract.buildDocumentUriUsingTree(
            treeUri,
            DocumentsContract.getTreeDocumentId(treeUri)
        )
}
