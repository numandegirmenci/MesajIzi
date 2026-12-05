package app.clearsms.domain.categorizer

import app.clearsms.data.rules.RuleEngine
import app.clearsms.domain.model.Category
import app.clearsms.domain.model.SenderInfo
import app.clearsms.domain.model.SubCategory
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MessageInsightClassifierTest {
    @Test
    fun `Turkish institutional content has independent type and priority`() {
        val cases =
            listOf(
                Triple("Tesis kabul başvurunuz reddedilmiştir.", InsightKind.ACTION_REQUIRED, InsightPriority.HIGH),
                Triple("Anlaşma gücünü %22 oranında aştığınız tespit edildi.", InsightKind.ACTION_REQUIRED, InsightPriority.HIGH),
                Triple("Gecikmiş borcunuz bulunmaktadır.", InsightKind.ACTION_REQUIRED, InsightPriority.HIGH),
                Triple("Şüpheli işlem tespit edildi.", InsightKind.SECURITY, InsightPriority.HIGH),
                Triple("Adınıza kayıtlı hatları tanımadığınız kişilere vermeyiniz.", InsightKind.SECURITY, InsightPriority.NORMAL),
                Triple("15.12.2026 son ödeme tarihli faturanız.", InsightKind.PAYMENT, InsightPriority.NORMAL),
                Triple(
                    "Bölgedeki arıza için 2 saat içerisinde enerji verilmesi öngörülmektedir.",
                    InsightKind.OUTAGE,
                    InsightPriority.NORMAL,
                ),
                Triple("PLANLI ELEKTRIK KESINTISI", InsightKind.OUTAGE, InsightPriority.NORMAL),
                Triple("Planlanan çalışma tamamlanmış ve enerji sağlanmıştır.", InsightKind.INFORMATION, InsightPriority.LOW),
                Triple("Hizmet standartlarımızı geliştirmek adına görüşlerinizi önemsiyoruz.", InsightKind.SURVEY, InsightPriority.LOW),
                Triple("Ödemeniz alınmıştır.", InsightKind.INFORMATION, InsightPriority.NORMAL),
            )
        for ((body, kind, priority) in cases) {
            assertThat(MessageInsightClassifier.turkishIntent(body)).isEqualTo(MessageInsight(kind, priority))
        }
    }

    @Test
    fun `sender name alone cannot manufacture an insight`() {
        assertThat(MessageInsightClassifier.classify(Category.IMPORTANT, null, "Sayin musterimiz")).isNull()
    }

    @Test
    fun `real financial and verification evidence keeps precedence`() {
        val body = "Şüpheli işlem durumunda bankanızı arayın."
        assertThat(MessageInsightClassifier.classify(Category.IMPORTANT, SubCategory.TRANSACTION, body)?.kind)
            .isEqualTo(InsightKind.FINANCE)
        assertThat(MessageInsightClassifier.classify(Category.OTP, SubCategory.OTP, body)?.kind)
            .isEqualTo(InsightKind.VERIFICATION)
    }

    @Test
    fun `unrecognized institution with explicit rejection is actionable`() {
        val categorizer = MessageCategorizer(RuleEngine(), SenderIdLookup { null }, ContactLookup { false })
        val result = categorizer.categorize("YENIKURUM", "Başvurunuz reddedilmiştir.", emptyList(), emptyList())
        assertThat(result.category).isEqualTo(Category.IMPORTANT)
        assertThat(result.extracted[MessageInsightClassifier.KIND_KEY]).isEqualTo("ACTION_REQUIRED")
        assertThat(result.extracted[MessageInsightClassifier.PRIORITY_KEY]).isEqualTo("HIGH")
    }

    @Test
    fun `routine notices and actionable application updates differ`() {
        assertThat(MessageInsightClassifier.turkishIntent("Kesinti sona ermiş olup enerji verilmiştir."))
            .isEqualTo(MessageInsight(InsightKind.INFORMATION, InsightPriority.LOW))
        assertThat(MessageInsightClassifier.turkishIntent("VEFAT İLANI"))
            .isEqualTo(MessageInsight(InsightKind.INFORMATION, InsightPriority.LOW))
        assertThat(MessageInsightClassifier.turkishIntent("Başvurunuza not eklendi."))
            .isEqualTo(MessageInsight(InsightKind.ACTION_REQUIRED, InsightPriority.HIGH))
        assertThat(MessageInsightClassifier.turkishIntent("Onarım başvurusuna not eklendi."))
            .isEqualTo(MessageInsight(InsightKind.ACTION_REQUIRED, InsightPriority.HIGH))
    }

    @Test
    fun `routine institutional notices leave important folder but actionable ones remain`() {
        val categorizer =
            MessageCategorizer(
                RuleEngine(),
                SenderIdLookup { SenderInfo("Institution", Category.IMPORTANT, null) },
                ContactLookup { false },
            )
        val routine = categorizer.categorize("TESTKURUM", "VEFAT İLANI", emptyList(), emptyList())
        assertThat(routine.category).isEqualTo(Category.UNKNOWN)
        assertThat(routine.extracted[MessageInsightClassifier.PRIORITY_KEY]).isEqualTo("LOW")
        val action = categorizer.categorize("TESTKURUM", "Başvurunuza not eklendi.", emptyList(), emptyList())
        assertThat(action.category).isEqualTo(Category.IMPORTANT)
        assertThat(action.extracted[MessageInsightClassifier.PRIORITY_KEY]).isEqualTo("HIGH")
    }

    @Test
    fun `ordinary personal messages stay personal`() {
        assertThat(MessageInsightClassifier.classify(Category.PERSONAL, null, "Ankete katıl")).isNull()
    }
}
