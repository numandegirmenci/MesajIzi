package app.clearsms.ui.inbox

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import app.clearsms.ui.common.ClockFormat
import java.io.OutputStream
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

internal data class ActionReportRow(
    val sender: String,
    val timestamp: Long,
    val status: String,
)

internal fun actionReportRows(queue: ActionQueue): List<ActionReportRow> =
    queue.pending.map { ActionReportRow(it.sender, it.timestamp, "Bekleyen") } +
        queue.deferred.map { ActionReportRow(it.sender, it.timestamp, "Ertelenen") } +
        queue.completed.map { ActionReportRow(it.sender, it.timestamp, "Tamamlanan") }

/** Summary-only exports: no SMS bodies, verification codes or account numbers extracted from them. */
internal object ActionReport {
    private val dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.ROOT)

    private fun date(
        timestamp: Long,
        is24Hour: Boolean,
        locale: Locale,
    ): String {
        val time = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault())
        return dateFormat.format(time) + " " + ClockFormat.clock(time, is24Hour, locale)
    }

    internal fun csvCell(value: String): String {
        val cleaned = value.replace('\r', ' ').replace('\n', ' ')
        val safe = if (cleaned.trimStart().firstOrNull() in listOf('=', '+', '-', '@')) "'$cleaned" else cleaned
        return "\"${safe.replace("\"", "\"\"")}\""
    }

    fun writeCsv(
        output: OutputStream,
        rows: List<ActionReportRow>,
        is24Hour: Boolean,
        locale: Locale,
    ) {
        val writer = output.bufferedWriter(Charsets.UTF_8)
        writer.write("\uFEFF")
        writer.write("Gönderen;Tarih;Durum\r\n")
        rows.forEach { row ->
            val cells = listOf(row.sender, date(row.timestamp, is24Hour, locale), row.status)
            writer.write(cells.joinToString(";") { csvCell(it) })
            writer.write("\r\n")
        }
        writer.flush()
    }

    fun writePdf(
        output: OutputStream,
        rows: List<ActionReportRow>,
        is24Hour: Boolean,
        locale: Locale,
    ) {
        val document = PdfDocument()
        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 18f }
        val body = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 11f }
        try {
            val pages = rows.chunked(30).ifEmpty { listOf(emptyList()) }
            pages.forEachIndexed { index, pageRows ->
                val page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, index + 1).create())
                val canvas = page.canvas
                canvas.drawText("Mesaj İzi • İşlem Takip Raporu", 36f, 44f, title)
                canvas.drawText("Toplam: ${rows.size}  •  Sayfa: ${index + 1}/${pages.size}", 36f, 66f, body)
                canvas.drawText("Gönderen", 36f, 91f, body)
                canvas.drawText("Tarih", 265f, 91f, body)
                canvas.drawText("Durum", 410f, 91f, body)
                pageRows.forEachIndexed { rowIndex, row ->
                    val y = 116f + rowIndex * 22f
                    val sender = row.sender.replace('\n', ' ').replace('\r', ' ')
                    val length = body.breakText(sender, true, 205f, null)
                    canvas.drawText(sender.take(length), 36f, y, body)
                    canvas.drawText(date(row.timestamp, is24Hour, locale), 265f, y, body)
                    canvas.drawText(row.status, 410f, y, body)
                }
                document.finishPage(page)
            }
            document.writeTo(output)
        } finally {
            document.close()
        }
    }
}
