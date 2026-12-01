package app.clearsms.domain.model

import app.clearsms.data.db.ReminderEntity
import app.clearsms.data.repository.ReminderDeduplication
import app.clearsms.domain.parser.AmountParser
import app.clearsms.domain.parser.CurrencyContext
import app.clearsms.domain.parser.CurrencyDetector
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ReminderMoneyFormatTest {
    @Test
    fun `Turkish utility amounts use lira not rupees`() {
        val currency = CurrencyDetector.detect("Fatura tutarı 513.45 TL", CurrencyContext.INDIA)
        assertThat(currency).isEqualTo("TRY")
        assertThat(AmountParser.parse("513.45", currency)).isEqualTo(513.45)
        assertThat(MoneyFormat.format(513.45, currency)).isEqualTo("₺513,45")
        assertThat(MoneyFormat.format(1234.5, currency)).isEqualTo("₺1.234,50")
    }

    @Test
    fun `different denominations never merge into a single bill`() {
        val first =
            ReminderEntity(
                id = 1,
                type = ReminderType.OTHER,
                bankName = "Example utility",
                label = "Abonelik 123456",
                rawSmsId = 1,
                createdAt = 1,
                currency = "TRY",
                totalDue = 100.0,
            )
        val second = first.copy(id = 2, rawSmsId = 2, currency = "USD")
        assertThat(ReminderDeduplication.dedupe(listOf(first, second))).hasSize(2)
    }
}
