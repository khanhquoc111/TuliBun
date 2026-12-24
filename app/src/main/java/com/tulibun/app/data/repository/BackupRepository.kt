package com.tulibun.app.data.repository

import android.content.ContentResolver
import android.net.Uri
import androidx.room.withTransaction
import com.tulibun.app.data.csv.CsvBackup
import com.tulibun.app.data.csv.CsvImportResult
import com.tulibun.app.data.csv.CsvReadResult
import com.tulibun.app.data.csv.CsvTransaction
import com.tulibun.app.data.db.TulibunDatabase
import com.tulibun.app.data.db.entity.CategoryEntity
import com.tulibun.app.data.db.entity.TransactionEntity
import com.tulibun.app.domain.CategoryColorAssignment
import com.tulibun.app.domain.NoAvailableCategoryColor
import com.tulibun.app.domain.firstAvailableCategoryColor
import java.io.IOException
import java.io.InputStreamReader
import java.nio.charset.CodingErrorAction
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BackupRepository(
    private val database: TulibunDatabase,
    private val resolver: ContentResolver,
) {
    private val categories get() = database.categoryDao()
    private val transactions get() = database.transactionDao()

    suspend fun export(uri: Uri): Int = withContext(Dispatchers.IO) {
        val zone = ZoneId.systemDefault()
        val rows = database.withTransaction {
            val names = categories.getAll().associate { it.id to it.name }
            transactions.getAll().sortedBy { it.occurredAt }.map { item ->
                CsvTransaction(
                    LocalDateTime.ofInstant(Instant.ofEpochMilli(item.occurredAt), zone),
                    com.tulibun.app.domain.model.TransactionType.valueOf(item.type),
                    requireNotNull(names[item.categoryId]), item.amount, item.note,
                )
            }
        }
        val stream = resolver.openOutputStream(uri, "wt") ?: throw IOException("Không mở được tệp")
        stream.bufferedWriter(StandardCharsets.UTF_8).use { CsvBackup.write(it, rows) }
        rows.size
    }

    suspend fun read(uri: Uri): CsvReadResult = withContext(Dispatchers.IO) {
        val stream = resolver.openInputStream(uri) ?: throw IOException("Không mở được tệp")
        val decoder = StandardCharsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
        InputStreamReader(stream, decoder).buffered().use(CsvBackup::read)
    }

    suspend fun import(result: CsvReadResult): CsvImportResult = withContext(Dispatchers.IO) {
        val zone = ZoneId.systemDefault()
        database.withTransaction {
            val known = categories.getAll().toMutableList()
            val byName = known.associateBy { it.type to categoryNameKey(it.name) }.toMutableMap()
            val seen = transactions.getAll().mapTo(mutableSetOf()) {
                DuplicateKey(Math.floorDiv(it.occurredAt, 60_000L), it.type, it.categoryId, it.amount, it.note.orEmpty())
            }
            var imported = 0
            var duplicates = 0
            var invalid = result.invalidRows
            val now = System.currentTimeMillis()
            for (row in result.transactions) {
                if (zone.rules.getValidOffsets(row.dateTime).isEmpty()) {
                    invalid++
                    continue
                }
                val key = row.type.name to categoryNameKey(row.categoryName)
                val category = byName[key] ?: run {
                    val colorKey = firstAvailableCategoryColor(
                        known.map { CategoryColorAssignment(it.id, it.name, it.colorKey, it.isArchived) },
                    ) ?: throw NoAvailableCategoryColor()
                    val entity = CategoryEntity(
                        name = row.categoryName, iconKey = "gift", colorKey = colorKey, type = row.type.name,
                        sortOrder = (known.filter { it.type == row.type.name }.maxOfOrNull { it.sortOrder } ?: -1) + 1,
                    )
                    entity.copy(id = categories.insert(entity)).also {
                        known += it
                        byName[key] = it
                    }
                }
                val occurredAt = row.dateTime.atZone(zone).toInstant().toEpochMilli()
                val duplicateKey = DuplicateKey(Math.floorDiv(occurredAt, 60_000L), row.type.name, category.id, row.amount, row.note.orEmpty())
                if (!seen.add(duplicateKey)) {
                    duplicates++
                    continue
                }
                transactions.insert(
                    TransactionEntity(
                        type = row.type.name, amount = row.amount, categoryId = category.id, note = row.note,
                        occurredAt = occurredAt, createdAt = now, updatedAt = now,
                    ),
                )
                imported++
            }
            CsvImportResult(imported, duplicates, invalid)
        }
    }

    private data class DuplicateKey(val minute: Long, val type: String, val categoryId: Long, val amount: Long, val note: String)
}
