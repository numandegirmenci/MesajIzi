package app.clearsms.domain.parser

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TurkishFinancialSafetyTest {
    @Test
    fun `failed Turkish payments cannot become transactions`() {
        val parser = TransactionParser()
        assertThat(parser.isFailedPayment("500 TL tutarındaki işleminiz gerçekleştirilemedi.")).isTrue()
        assertThat(parser.isFailedPayment("500 TL ödemeniz onaylanmadı.")).isTrue()
        assertThat(parser.isFailedPayment("500 TL ödemeniz alınmıştır.")).isFalse()
    }

    @Test
    fun `bill notices are not completed payments`() {
        val parser = TransactionParser()
        assertThat(parser.isStatementNotice("Faturanız düzenlenmiştir. Son ödeme tarihi 20.12.2026.")).isTrue()
        assertThat(parser.isStatementNotice("Ödeme yaptıysanız mesajı dikkate almayınız.")).isTrue()
        assertThat(parser.isStatementNotice("Kartınızla 150 TL işlem yapılmıştır.")).isFalse()
    }

    @Test
    fun `settled notices and requested refunds remain distinct`() {
        assertThat(GuardLibrary.matches(GuardId.SETTLED_PAYMENT, "Ödemeniz alınmıştır.")).isTrue()
        assertThat(GuardLibrary.matches(GuardId.SETTLED_PAYMENT, "Ödeme yaptıysanız mesajı dikkate almayınız.")).isFalse()
        val parser = TransactionParser()
        assertThat(parser.isPayoutInFlight("750 TL güvence bedelini şubelerimizden talep edebilirsiniz.")).isTrue()
        assertThat(parser.isPayoutInFlight("750 TL güvence bedeli hesabınıza yatırılmıştır.")).isFalse()
    }
}
