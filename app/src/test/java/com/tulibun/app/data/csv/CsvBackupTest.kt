package com.tulibun.app.data.csv

import com.tulibun.app.domain.model.TransactionType
import java.io.StringReader
import java.io.StringWriter
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvBackupTest {
    @Test fun `round trip preserves Vietnamese commas quotes and newlines`() {
        val rows = listOf(
            CsvTransaction(LocalDateTime.of(2026, 12, 17, 20, 30), TransactionType.EXPENSE, "Ăn, uống", 125_000, "Cà phê \"đá\"\r\nBuổi tối"),
            CsvTransaction(LocalDateTime.of(2026, 12, 18, 8, 0), TransactionType.INCOME, "Lương", 9_000_000, null),
        )
        val output = StringWriter()
        CsvBackup.write(output, rows)
        assertTrue(output.toString().startsWith("\uFEFFngay,gio,loai,danh_muc,so_tien,ghi_chu\r\n"))
        assertEquals(CsvReadResult(rows, 0), CsvBackup.read(StringReader(output.toString())))
    }

    @Test fun `invalid rows are counted while valid rows survive`() {
        val input = "ngay,gio,loai,danh_muc,so_tien,ghi_chu\n" +
            "2026-02-30,12:00,chi,Ăn uống,100,\n" +
            "2026-12-17,24:00,chi,Ăn uống,100,\n" +
            "2026-12-17,12:00,chi,Ăn uống,0,\n" +
            "2026-12-17,12:00,chi,Ăn uống,9223372036854775808,\n" +
            "2026-12-17,12:00,khac,Ăn uống,100,\n" +
            "2026-12-17,12:00,chi,Ăn uống,100,ghi\"chu\n" +
            "2026-12-17,12:00,thu,Lương,1000,\n"
        val result = CsvBackup.read(StringReader(input))
        assertEquals(6, result.invalidRows)
        assertEquals(1, result.transactions.size)
        assertEquals(TransactionType.INCOME, result.transactions.single().type)
    }

    @Test fun `invalid header is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { CsvBackup.read(StringReader("wrong,header\n")) }
    }
}
