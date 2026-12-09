package com.example.shouzhang.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.example.shouzhang.data.BillImporter
import com.example.shouzhang.data.BillSource
import com.example.shouzhang.data.LedgerRepository
import com.example.shouzhang.data.local.LedgerDatabase
import com.example.shouzhang.data.local.TransactionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

data class ImportRow(
    val type: String,
    val amountMinor: Long,
    val occurredAt: Long,
    val note: String,
    val merchant: String,
    val categoryId: Long,
    val categoryName: String,
    val importHash: String,
    val importSource: String
)

data class ImportPreview(
    val source: BillSource,
    val rows: List<ImportRow>,
    val totalRows: Int,
    val skippedRows: Int,
    val duplicateCount: Int,
    val expenseMinor: Long,
    val incomeMinor: Long,
    val firstOccurredAt: Long?,
    val lastOccurredAt: Long?,
    val accountId: Long,
    val accountName: String
)

class BillImportViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LedgerRepository(LedgerDatabase.get(application))

    suspend fun parse(
        uri: Uri,
        source: BillSource,
        password: String
    ): ImportPreview = withContext(Dispatchers.IO) {
        val categories = repository.categories.first()
        val accounts = repository.accounts.first()
        if (accounts.isEmpty()) {
            throw IllegalStateException("还没有账户，请先到钱包里添加账户")
        }
        val parsed = BillImporter.parse(
            context = getApplication(),
            uri = uri,
            source = source,
            password = password,
            categories = categories,
            existingHashes = repository.existingImportHashes()
        )
        val account = accounts.firstOrNull { it.name.contains(source.accountKeyword) }
            ?: accounts.first()
        val rows = parsed.rows.map { row ->
            val category = categories.firstOrNull {
                it.name == row.categoryName && it.type == row.type
            } ?: categories.firstOrNull { it.type == row.type }
            ?: categories.first()
            ImportRow(
                type = row.type,
                amountMinor = row.amountMinor,
                occurredAt = row.occurredAt,
                note = row.note,
                merchant = row.merchant,
                categoryId = category.id,
                categoryName = category.name,
                importHash = row.importHash,
                importSource = source.name
            )
        }
        ImportPreview(
            source = source,
            rows = rows,
            totalRows = parsed.totalRows,
            skippedRows = parsed.skippedRows,
            duplicateCount = parsed.duplicateCount,
            expenseMinor = parsed.expenseMinor,
            incomeMinor = parsed.incomeMinor,
            firstOccurredAt = parsed.firstOccurredAt,
            lastOccurredAt = parsed.lastOccurredAt,
            accountId = account.id,
            accountName = account.name
        )
    }

    suspend fun commit(preview: ImportPreview): Int = withContext(Dispatchers.IO) {
        repository.importTransactions(
            preview.rows.map { row ->
                TransactionEntity(
                    type = row.type,
                    amountMinor = row.amountMinor,
                    accountId = preview.accountId,
                    categoryId = row.categoryId,
                    note = row.note,
                    merchant = row.merchant.ifBlank { null },
                    occurredAt = row.occurredAt,
                    affectsBalance = false,
                    importHash = row.importHash,
                    importSource = row.importSource
                )
            }
        )
    }
}
