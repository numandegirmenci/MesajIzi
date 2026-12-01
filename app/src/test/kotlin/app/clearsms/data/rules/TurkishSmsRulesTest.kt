package app.clearsms.data.rules

import app.clearsms.domain.parser.AmountParser
import app.clearsms.domain.parser.CurrencyContext
import app.clearsms.domain.parser.CurrencyDetector
import app.clearsms.domain.parser.ReminderParser
import com.google.common.truth.Truth.assertThat
import kotlinx.serialization.json.Json
import org.junit.Test
import java.io.File
import java.time.LocalDate

class TurkishSmsRulesTest {
    private val document =
        Json { ignoreUnknownKeys = true }.decodeFromString(
            RuleDocument.serializer(),
            listOf(File("src/main/assets/default_rules.json"), File("app/src/main/assets/default_rules.json"))
                .first { it.exists() }
                .readText(),
        )
    private val engine =
        RuleEngine(currencyOf = { CurrencyDetector.detect(it, CurrencyContext("TRY")) })

    @Test
    fun `Turkish provider messages match expected rules`() {
        val examples =
            listOf(
                Triple(
                    "ASAT",
                    "12345678 NOLU SOZLESMEYE AIT 15.12.2026 SON ODEME TARIHLI 323.20 TL FATURANIZ DUZENLENMISTIR.",
                    "tr-utility-bill-date-before",
                ),
                Triple(
                    "SEPAŞENERJI",
                    "15.12.2026 son ödeme tarihli tüketim bedeli 999,90 TL olup, 100,00 TL devlet desteği sonrasında " +
                        "ödenmesi gereken fatura tutarı 899,90 TL'dir.",
                    "tr-utility-bill-subsidy",
                ),
                Triple(
                    "BEDAS",
                    "1234567890 hizmet numarali aboneliginizin baglanti anlasma gucunu %22 oraninda astiginiz tespit " +
                        "edilmistir.",
                    "tr-utility-power",
                ),
                Triple(
                    "YAPIKREDI",
                    "4321 ile biten world gold kartinizla 01.12.2026 saat 12:10'de,ORNEK MAGAZA is yerinden 1.234,50 " +
                        "TL islem yapilmistir.",
                    "tr-bank-card",
                ),
                Triple(
                    "IS BANKASI",
                    "123456 IsCep telefon tanimi icin Mobil Onay Kodunuz. 01.12.2026.",
                    "tr-otp-prefix",
                ),
                Triple(
                    "VODAFONE",
                    "Tek kullanımlık şifreniz: 1234. Güvenliğiniz için şifrenizi paylaşmayınız.",
                    "tr-otp-suffix",
                ),
                Triple(
                    "MEPAS",
                    "1234567 nolu elektrik aboneliginize ait guvence bedeli borcunuzun son odeme tarihinin yarın " +
                        "oldugunu hatirlatiriz.",
                    "tr-utility-bill-relative",
                ),
                Triple(
                    "DICLEELKTRK",
                    "12345678 tesisat numaralı aboneliğiniz için planlanan çalışma tamamlanmış ve enerji " +
                        "sağlanmıştır.",
                    "tr-utility-restored",
                ),
            )
        for ((sender, body, id) in examples) {
            val result = engine.evaluate(document.rules, sender, body, LocalDate.of(2026, 12, 1))
            assertThat(result?.matchedRuleId).isEqualTo(id)
        }
    }

    @Test
    fun `Turkish codes institution notices and campaigns are recognized`() {
        val examples =
            listOf(
                Triple(
                    "BAH.BLD.SFR",
                    "123456: Doğrulama Kodu ile E-belediyeye giriş yapabilirsiniz B002",
                    "tr-otp-colon-prefix",
                ),
                Triple(
                    "ITO",
                    "İTO SMS Onay Kodu : 654321 B016",
                    "tr-otp-short-suffix",
                ),
                Triple(
                    "CANKIRI BLD",
                    "Emlak, Ctv ve Ilan Reklam vergilerinin 2.taksit son odeme gunu 30.11.2026 " +
                        "gunudur.",
                    "tr-municipal-tax-date",
                ),
                Triple(
                    "İPEKYOLUBLD",
                    "Son Gün 30 KASIM. Değerli Mükellefimiz, Emlak Vergisi 2. Dönem ödemeleri " +
                        "için son gün 30 Kasım.",
                    "tr-municipal-tax-date",
                ),
                Triple(
                    "TRENDYOL GO",
                    "1 TL'ye maden suyu. SMS Ret için TGORET yazıp 1234'e gönderin.",
                    "tr-retail-promo",
                ),
                Triple(
                    "TEKNOSA",
                    "Muhteşem Kasım Finali! Avantajlı fiyatlar, peşin fiyatına taksit ve vade " +
                        "fırsatları.",
                    "tr-retail-promo",
                ),
                Triple(
                    "GONEN BLD.",
                    "Kitap Günleri kapsamında söyleşi ve masal atölyesi düzenleniyor.",
                    "tr-municipal-culture",
                ),
                Triple(
                    "ASAT",
                    "12345678 NOLU SOZLESMEYE AIT 15.12.2026 SON ODEME TARIHLI 323.20 TL " +
                        "FATURANIZ DUZENLENMISTIR.",
                    "tr-utility-bill-date-before",
                ),
                Triple(
                    "KONYAALTIBL",
                    "30.11.2026 TARIHINE KADAR ODENMESI GEREKEN 220,48 TL BORCUNUZ BULUNMAKTADIR.",
                    "tr-municipal-tax-date-amount",
                ),
                Triple(
                    "PTT",
                    "Barkodlu gönderiniz adresinize teslim edilmiştir.",
                    "tr-service-fallback",
                ),
                Triple(
                    "TEKNOSA",
                    "Siparişiniz hazırlanıyor. Kampanya detayları için mağazaya başvurun.",
                    "tr-retail-order",
                ),
            )
        for ((sender, body, id) in examples) {
            val result = engine.evaluate(document.rules, sender, body, LocalDate.of(2026, 12, 1))
            assertThat(result?.matchedRuleId).isEqualTo(id)
        }
    }

    @Test
    fun `Turkish month names resolve against message year`() {
        val anchor = LocalDate.of(2026, 11, 30)
        assertThat(ReminderParser().parseDate("30 KASIM", anchor)).isEqualTo(anchor)
        assertThat(ReminderParser().parseDate("15 Aralık 2026", anchor)).isEqualTo(LocalDate.of(2026, 12, 15))
    }

    @Test
    fun `lira formats and message relative dates are parsed safely`() {
        assertThat(AmountParser.parse("323.20", "TRY")).isEqualTo(323.2)
        assertThat(AmountParser.parse("1.234,50", "TRY")).isEqualTo(1234.5)
        assertThat(AmountParser.parse("1.234", "TRY")).isEqualTo(1234.0)
        assertThat(CurrencyDetector.detect("323.20 TL", CurrencyContext.INDIA)).isEqualTo("TRY")
        val anchor = LocalDate.of(2026, 12, 1)
        assertThat(ReminderParser().parseDate("15.12.2026", anchor)).isEqualTo(LocalDate.of(2026, 12, 15))
        assertThat(ReminderParser().parseDate("yarın", anchor)).isEqualTo(anchor.plusDays(1))
    }
}
