package app.clearsms.data.repository

import app.clearsms.domain.categorizer.InsightKind
import java.text.Normalizer
import java.util.Locale
import java.util.concurrent.TimeUnit

/** Local, explicit natural-language shortcuts. Ordinary queries still use FTS. */
internal data class SmartInsightQuery(
    val kind: InsightKind,
    val days: Long? = null,
    val electricOnly: Boolean = false,
) {
    val pattern: String get() = "%\"insight_kind\":\"${kind.name}\"%"

    fun cutoff(
        now: Long,
        existing: Long?,
    ): Long? {
        val relative = days?.let { now - TimeUnit.DAYS.toMillis(it) }
        return listOfNotNull(relative, existing).maxOrNull()
    }

    companion object {
        private val marks = Regex("\\p{M}+")
        private val whitespace = Regex("\\s+")

        fun parse(query: String): SmartInsightQuery? {
            val text =
                Normalizer
                    .normalize(query.lowercase(Locale.ROOT).replace('ı', 'i'), Normalizer.Form.NFD)
                    .replace(marks, "")
                    .replace(whitespace, " ")
                    .trim()
            val kind =
                when (text) {
                    "islem yapmam gereken mesajlar", "islem gerekli", "action required" -> InsightKind.ACTION_REQUIRED
                    "faturalarimi goster", "fatura mesajlari", "payment messages" -> InsightKind.PAYMENT
                    "son bir aydaki elektrik kesintileri", "kesinti mesajlari", "outage messages" -> InsightKind.OUTAGE
                    "guvenlik uyarilari", "security alerts" -> InsightKind.SECURITY
                    else -> return null
                }
            return SmartInsightQuery(
                kind = kind,
                days = if (text.startsWith("son bir aydaki")) 30 else null,
                electricOnly = text.contains("elektrik"),
            )
        }
    }
}
