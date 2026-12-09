package com.example.shouzhang.data

import android.content.Context
import android.net.Uri
import android.util.Xml
import com.example.shouzhang.data.local.CategoryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.lingala.zip4j.ZipFile
import org.xmlpull.v1.XmlPullParser
import java.io.ByteArrayInputStream
import java.io.File
import java.math.BigDecimal
import java.math.RoundingMode
import java.nio.ByteBuffer
import java.nio.charset.CodingErrorAction
import java.security.MessageDigest
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.LocalDate
import kotlin.math.floor
import kotlin.math.roundToLong

enum class BillSource(val label: String, val accountKeyword: String) {
    ALIPAY("支付宝", "支付宝"),
    WECHAT("微信", "微信")
}

data class ParsedBillRow(
    val type: String,
    val amountMinor: Long,
    val occurredAt: Long,
    val note: String,
    val merchant: String,
    val categoryName: String,
    val importHash: String
)

data class ParsedBill(
    val source: BillSource,
    val rows: List<ParsedBillRow>,
    val totalRows: Int,
    val skippedRows: Int,
    val duplicateCount: Int,
    val expenseMinor: Long,
    val incomeMinor: Long,
    val firstOccurredAt: Long?,
    val lastOccurredAt: Long?
)

class BillImportException(message: String) : Exception(message)

object BillImporter {
    private val timeFormats = listOf(
        "yyyy-MM-dd HH:mm:ss",
        "yyyy/MM/dd HH:mm:ss",
        "yyyy-MM-dd HH:mm",
        "yyyy/MM/dd HH:mm",
        "yyyy-MM-dd HH:mm:ss.SSS",
        "yyyy-MM-dd'T'HH:mm:ss"
    )

    suspend fun parse(
        context: Context,
        uri: Uri,
        source: BillSource,
        password: String,
        categories: List<CategoryEntity>,
        existingHashes: Set<String>
    ): ParsedBill = withContext(Dispatchers.IO) {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw BillImportException("无法读取文件")
        val rows = readRows(context, bytes, password)
        parseRows(rows, source, categories, existingHashes)
    }

    private fun isZip(bytes: ByteArray): Boolean =
        bytes.size >= 4 && bytes[0] == 'P'.code.toByte() && bytes[1] == 'K'.code.toByte()

    private fun readRows(context: Context, bytes: ByteArray, password: String): List<List<String>> {
        if (!isZip(bytes)) return parseCsv(decodeText(bytes))
        val temp = File.createTempFile("bill-import", ".zip", context.cacheDir)
        return try {
            temp.writeBytes(bytes)
            val zip = ZipFile(temp)
            if (zip.isEncrypted) {
                if (password.isBlank()) {
                    throw BillImportException("微信压缩包有密码，请先输入密码")
                }
                zip.setPassword(password.toCharArray())
            }
            val headers = zip.fileHeaders.filter { !it.isDirectory }
            if (headers.any {
                    it.fileName == "xl/workbook.xml" || it.fileName.startsWith("xl/worksheets/")
                }
            ) {
                parseXlsx(zip)
            } else {
                val csv = headers.firstOrNull { it.fileName.endsWith(".csv", ignoreCase = true) }
                    ?: throw BillImportException("压缩包里没有 CSV 或 XLSX 文件")
                parseCsv(decodeText(zip.getInputStream(csv).use { it.readBytes() }))
            }
        } catch (e: BillImportException) {
            throw e
        } catch (e: Exception) {
            val message = e.message.orEmpty()
            if (message.contains("password", ignoreCase = true) ||
                message.contains("Wrong Password", ignoreCase = true)
            ) {
                throw BillImportException("压缩包密码不正确")
            }
            throw BillImportException("读取失败：${message.ifBlank { "文件格式不正确" }}")
        } finally {
            temp.delete()
        }
    }

    private fun parseXlsx(zip: ZipFile): List<List<String>> {
        val headers = zip.fileHeaders.filter { !it.isDirectory }
        val sharedStrings = headers.firstOrNull { it.fileName == "xl/sharedStrings.xml" }
            ?.let { parseSharedStrings(zip.getInputStream(it).use { input -> input.readBytes() }) }
            ?: emptyList()
        val sheet = headers.firstOrNull {
            it.fileName.startsWith("xl/worksheets/") && it.fileName.endsWith(".xml")
        } ?: throw BillImportException("Excel 里没有工作表")
        return parseSheet(zip.getInputStream(sheet).use { input -> input.readBytes() }, sharedStrings)
    }

    private fun parseSharedStrings(bytes: ByteArray): List<String> {
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(bytes), "UTF-8")
        val result = mutableListOf<String>()
        var current: StringBuilder? = null
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when {
                event == XmlPullParser.START_TAG && parser.name == "si" -> current = StringBuilder()
                event == XmlPullParser.START_TAG && parser.name == "t" -> {
                    current?.append(parser.nextText())
                }
                event == XmlPullParser.END_TAG && parser.name == "si" -> {
                    result += current?.toString().orEmpty()
                    current = null
                }
            }
            event = parser.next()
        }
        return result
    }

    private fun parseSheet(bytes: ByteArray, sharedStrings: List<String>): List<List<String>> {
        val parser = Xml.newPullParser()
        parser.setInput(ByteArrayInputStream(bytes), "UTF-8")
        val rows = mutableListOf<List<String>>()
        var row: MutableList<String>? = null
        var cellRef = ""
        var cellType = ""
        var cellText = ""
        var inCell = false
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            when (event) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "row" -> row = mutableListOf()
                    "c" -> {
                        inCell = true
                        cellRef = parser.getAttributeValue(null, "r").orEmpty()
                        cellType = parser.getAttributeValue(null, "t").orEmpty()
                        cellText = ""
                    }
                    "v" -> if (inCell) cellText = parser.nextText()
                    "t" -> if (inCell && cellType == "inlineStr") {
                        cellText += parser.nextText()
                    }
                }
                XmlPullParser.END_TAG -> when (parser.name) {
                    "c" -> {
                        val targetRow = row
                        if (targetRow != null) {
                            val column = if (cellRef.isBlank()) targetRow.size else columnIndex(cellRef)
                            while (targetRow.size <= column) targetRow.add("")
                            targetRow[column] = when (cellType) {
                                "s" -> sharedStrings.getOrNull(cellText.toIntOrNull() ?: -1).orEmpty()
                                "b" -> if (cellText == "1") "TRUE" else "FALSE"
                                else -> cellText
                            }
                        }
                        inCell = false
                    }
                    "row" -> {
                        row?.let {
                            while (it.isNotEmpty() && it.last().isBlank()) it.removeAt(it.lastIndex)
                            rows += it.toList()
                        }
                        row = null
                    }
                }
            }
            event = parser.next()
        }
        return rows
    }

    private fun columnIndex(ref: String): Int {
        var index = 0
        for (c in ref.takeWhile { it.isLetter() }.uppercase()) {
            index = index * 26 + (c - 'A' + 1)
        }
        return (index - 1).coerceAtLeast(0)
    }

    private fun decodeText(bytes: ByteArray): String {
        if (bytes.size >= 3 &&
            bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte()
        ) {
            return String(bytes, 3, bytes.size - 3, Charsets.UTF_8)
        }
        return try {
            val decoder = Charsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
            decoder.decode(ByteBuffer.wrap(bytes)).toString()
        } catch (_: Exception) {
            String(bytes, charset("GBK"))
        }
    }

    private fun parseRows(
        rows: List<List<String>>,
        source: BillSource,
        categories: List<CategoryEntity>,
        existingHashes: Set<String>
    ): ParsedBill {
        val headerIndex = rows.indexOfFirst { row ->
            val joined = row.joinToString("|")
            (joined.contains("交易时间") || joined.contains("交易创建时间") || joined.contains("付款时间")) &&
                (joined.contains("收/支") || joined.contains("收支")) &&
                joined.contains("金额")
        }
        if (headerIndex < 0) {
            throw BillImportException("没找到账单表头，请确认是支付宝/微信导出的 CSV / XLSX")
        }
        val header = rows[headerIndex].map { it.trim().removePrefix("\uFEFF") }
        fun index(vararg keys: String): Int = header.indexOfFirst { h ->
            keys.any { h.contains(it) }
        }

        val timeIndex = index("交易时间").takeIf { it >= 0 }
            ?: index("付款时间").takeIf { it >= 0 }
            ?: index("交易创建时间")
        val typeIndex = index("收/支", "收支")
        val amountIndex = header.indexOfFirst {
            it.contains("金额") && !it.contains("退款") && !it.contains("服务费") &&
                !it.contains("优惠")
        }
        val merchantIndex = index("交易对方", "对方")
        val descriptionIndex = index("商品说明", "商品名称", "商品")
        val statusIndex = index("交易状态", "当前状态")
        if (timeIndex < 0 || typeIndex < 0 || amountIndex < 0) {
            throw BillImportException("账单缺少交易时间、收/支或金额列")
        }

        val seenHashes = mutableSetOf<String>()
        val result = mutableListOf<ParsedBillRow>()
        var skipped = 0
        var duplicates = 0
        var totalRows = 0

        for (row in rows.drop(headerIndex + 1)) {
            if (row.all { it.isBlank() }) continue
            val rawTime = row.getOrNull(timeIndex).orEmpty().trim()
            val rawType = row.getOrNull(typeIndex).orEmpty().trim()
            val rawAmount = row.getOrNull(amountIndex).orEmpty().trim()
            if (rawTime.isBlank() || rawAmount.isBlank()) {
                skipped++
                continue
            }
            val status = row.getOrNull(statusIndex).orEmpty()
            if (status.contains("退款") || status.contains("关闭") || status.contains("失败") ||
                status.contains("撤销")
            ) {
                skipped++
                continue
            }
            val type = when {
                rawType.contains("支出") -> "EXPENSE"
                rawType.contains("收入") -> "INCOME"
                rawType.contains("不计") -> {
                    skipped++
                    continue
                }
                rawAmount.startsWith("-") -> "EXPENSE"
                else -> {
                    skipped++
                    continue
                }
            }
            val amountMinor = runCatching {
                BigDecimal(
                    rawAmount.replace("¥", "")
                        .replace("￥", "")
                        .replace(",", "")
                        .replace("元", "")
                        .trim()
                ).abs().movePointRight(2).setScale(0, RoundingMode.HALF_UP).toLong()
            }.getOrNull() ?: run {
                skipped++
                continue
            }
            if (amountMinor <= 0) {
                skipped++
                continue
            }
            val occurredAt = parseTime(rawTime) ?: run {
                skipped++
                continue
            }

            val merchant = row.getOrNull(merchantIndex).orEmpty().trim()
            val description = row.getOrNull(descriptionIndex).orEmpty().trim()
            val note = listOf(merchant, description)
                .filter { it.isNotBlank() }
                .distinct()
                .joinToString(" · ")
                .ifBlank { "导入账单" }
                .take(100)
            val categoryName = categorize("$merchant $description", type, categories)
            val hash = sha256(
                listOf(
                    source.name,
                    rawTime,
                    type,
                    amountMinor.toString(),
                    merchant,
                    description
                ).joinToString("|")
            )

            totalRows++
            if (hash in existingHashes || !seenHashes.add(hash)) {
                duplicates++
                continue
            }
            result += ParsedBillRow(
                type = type,
                amountMinor = amountMinor,
                occurredAt = occurredAt,
                note = note,
                merchant = merchant,
                categoryName = categoryName,
                importHash = hash
            )
        }

        val sorted = result.sortedBy { it.occurredAt }
        return ParsedBill(
            source = source,
            rows = sorted,
            totalRows = totalRows,
            skippedRows = skipped,
            duplicateCount = duplicates,
            expenseMinor = sorted.filter { it.type == "EXPENSE" }.sumOf { it.amountMinor },
            incomeMinor = sorted.filter { it.type == "INCOME" }.sumOf { it.amountMinor },
            firstOccurredAt = sorted.firstOrNull()?.occurredAt,
            lastOccurredAt = sorted.lastOrNull()?.occurredAt
        )
    }

    private fun parseCsv(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val row = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        fun finishField() {
            row += field.toString()
            field.clear()
        }
        fun finishRow() {
            finishField()
            rows += row.toList()
            row.clear()
        }
        while (i < text.length) {
            val c = text[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < text.length && text[i + 1] == '"') {
                        field.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == ',' && !inQuotes -> finishField()
                (c == '\n' || c == '\r') && !inQuotes -> {
                    if (c == '\r' && i + 1 < text.length && text[i + 1] == '\n') i++
                    finishRow()
                }
                else -> field.append(c)
            }
            i++
        }
        if (field.isNotEmpty() || row.isNotEmpty()) finishRow()
        return rows
    }

    private fun parseTime(raw: String): Long? {
        val cleaned = raw.trim()
            .replace(",", "")
            .replace("年", "-")
            .replace("月", "-")
            .replace("日", " ")
            .replace("T", " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        for (pattern in timeFormats) {
            val parsed = runCatching {
                LocalDateTime.parse(cleaned, DateTimeFormatter.ofPattern(pattern))
            }.getOrNull()
            if (parsed != null) {
                return parsed.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            }
        }
        val serial = cleaned.toDoubleOrNull()
        if (serial != null && serial > 20000 && serial < 100000) {
            val days = floor(serial).toLong()
            val seconds = ((serial - days) * 86400).roundToLong()
            return LocalDate.of(1899, 12, 30)
                .plusDays(days)
                .atStartOfDay()
                .plusSeconds(seconds)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }
        val dateOnly = runCatching {
            LocalDate.parse(cleaned, DateTimeFormatter.ofPattern("yyyy-MM-dd"))
        }.getOrNull()
        return dateOnly?.atStartOfDay(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()
    }

    private fun categorize(
        text: String,
        type: String,
        categories: List<CategoryEntity>
    ): String {
        val lower = text.lowercase()
        val incomeRules = listOf(
            "工资" to listOf("工资", "薪资", "salary"),
            "奖金" to listOf("奖金", "红包", "奖励"),
            "退款" to listOf("退款", "退货"),
            "理财" to listOf("理财", "利息", "收益")
        )
        val expenseRules = listOf(
            "咖啡" to listOf("瑞幸", "星巴克", "manner", "咖啡", "库迪"),
            "餐饮" to listOf("美团", "饿了么", "麦当劳", "肯德基", "海底捞", "餐厅", "饭店", "食堂", "外卖"),
            "交通" to listOf("滴滴", "高德", "地铁", "公交", "打车", "铁路", "12306", "加油"),
            "购物" to listOf("京东", "淘宝", "天猫", "拼多多", "山姆", "超市", "便利店"),
            "居住" to listOf("房租", "物业", "水电", "燃气", "宽带", "话费")
        )
        val rules = if (type == "INCOME") incomeRules else expenseRules
        val matched = rules.firstOrNull { (_, keywords) ->
            keywords.any { lower.contains(it.lowercase()) }
        }?.first
        val wantedType = if (type == "INCOME") "INCOME" else "EXPENSE"
        val names = categories.filter { it.type == wantedType }.map { it.name }
        return when {
            matched != null && matched in names -> matched
            type == "INCOME" && "其他收入" in names -> "其他收入"
            type == "INCOME" && "工资" in names -> "工资"
            "其他" in names -> "其他"
            names.isNotEmpty() -> names.first()
            else -> if (type == "INCOME") "工资" else "其他"
        }
    }

    private fun sha256(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
