package com.tulibun.app.data.csv

import com.tulibun.app.domain.model.TransactionType
import java.io.PushbackReader
import java.io.Reader
import java.io.Writer
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

data class CsvTransaction(
    val dateTime: LocalDateTime,
    val type: TransactionType,
    val categoryName: String,
    val amount: Long,
    val note: String?,
)

data class CsvReadResult(val transactions: List<CsvTransaction>, val invalidRows: Int)
data class CsvImportResult(val imported: Int, val duplicates: Int, val invalid: Int)

object CsvBackup {
    private val header = listOf("ngay", "gio", "loai", "danh_muc", "so_tien", "ghi_chu")
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT)
    private val timePattern = Regex("[0-9]{2}:[0-9]{2}")
    private val amountPattern = Regex("[0-9]+")

    fun write(writer: Writer, transactions: Iterable<CsvTransaction>) {
        writer.write("\uFEFF")
        writer.write(header.joinToString(","))
        writer.write("\r\n")
        transactions.forEach { item ->
            val fields = listOf(
                item.dateTime.toLocalDate().toString(),
                item.dateTime.toLocalTime().format(timeFormat),
                if (item.type == TransactionType.EXPENSE) "chi" else "thu",
                item.categoryName,
                item.amount.toString(),
                item.note.orEmpty(),
            )
            writer.write(fields.joinToString(",") { escape(it) })
            writer.write("\r\n")
        }
    }

    fun read(reader: Reader): CsvReadResult {
        val records = records(reader).iterator()
        val first = if (records.hasNext()) records.next() else null
        require(first != null && first.size == header.size &&
            first.mapIndexed { index, field -> if (index == 0) field.removePrefix("\uFEFF") else field } == header
        ) { "Tiêu đề CSV không hợp lệ" }
        val transactions = mutableListOf<CsvTransaction>()
        var invalid = 0
        while (records.hasNext()) {
            val fields = records.next()
            if (fields != null && fields.size == 1 && fields[0].isEmpty()) continue
            val item = fields?.let(::parse)
            if (item == null) invalid++ else transactions += item
        }
        return CsvReadResult(transactions, invalid)
    }

    private fun parse(fields: List<String>): CsvTransaction? {
        if (fields.size != header.size) return null
        val type = when (fields[2].trim()) {
            "chi" -> TransactionType.EXPENSE
            "thu" -> TransactionType.INCOME
            else -> return null
        }
        val category = fields[3].trim().takeIf { it.isNotEmpty() } ?: return null
        val amountText = fields[4].trim()
        if (!amountPattern.matches(amountText)) return null
        val amount = amountText.toLongOrNull()?.takeIf { it > 0 } ?: return null
        val time = fields[1].trim()
        if (!timePattern.matches(time)) return null
        val dateTime = try {
            val date = LocalDate.parse(fields[0].trim())
            if (date.year !in 1..9999) return null
            date.atTime(LocalTime.parse(time, timeFormat))
        } catch (_: DateTimeParseException) {
            return null
        }
        return CsvTransaction(dateTime, type, category, amount, fields[5].takeIf { it.isNotEmpty() })
    }

    private fun escape(value: String): String =
        if (value.any { it == ',' || it == '"' || it == '\r' || it == '\n' })
            "\"" + value.replace("\"", "\"\"") + "\""
        else value

    private enum class FieldState { START, PLAIN, QUOTED, CLOSED, INVALID }

    // Newlines inside quoted fields belong to the field, including CRLF pairs.
    private fun records(reader: Reader): Sequence<List<String>?> = sequence {
        val input = PushbackReader(reader.buffered(), 1)
        var state = FieldState.START
        var fields = mutableListOf<String>()
        val field = StringBuilder()
        var started = false
        while (true) {
            val code = input.read()
            if (code == -1) {
                if (started || fields.isNotEmpty()) {
                    fields += field.toString()
                    yield(if (state == FieldState.QUOTED || state == FieldState.INVALID) null else fields)
                }
                break
            }
            val char = code.toChar()
            started = true
            if (state != FieldState.QUOTED && (char == '\r' || char == '\n')) {
                if (char == '\r') {
                    val next = input.read()
                    if (next != '\n'.code && next != -1) input.unread(next)
                }
                fields += field.toString()
                yield(if (state == FieldState.INVALID) null else fields)
                fields = mutableListOf()
                field.clear()
                state = FieldState.START
                started = false
            } else if (state != FieldState.QUOTED && char == ',') {
                fields += field.toString()
                field.clear()
                if (state != FieldState.INVALID) state = FieldState.START
            } else {
                when (state) {
                    FieldState.START -> if (char == '"') state = FieldState.QUOTED else {
                        field.append(char)
                        state = FieldState.PLAIN
                    }
                    FieldState.PLAIN -> if (char == '"') state = FieldState.INVALID else field.append(char)
                    FieldState.QUOTED -> if (char == '"') state = FieldState.CLOSED else field.append(char)
                    FieldState.CLOSED -> if (char == '"') {
                        field.append('"')
                        state = FieldState.QUOTED
                    } else state = FieldState.INVALID
                    FieldState.INVALID -> Unit
                }
            }
        }
    }
}
