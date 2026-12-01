package app.clearsms.domain.categorizer

import app.clearsms.domain.model.Category
import app.clearsms.domain.model.SubCategory
import java.text.Normalizer
import java.util.Locale

/** A message's meaning is independent of its legacy inbox folder. */
enum class InsightKind {
    ACTION_REQUIRED,
    PAYMENT,
    FINANCE,
    SECURITY,
    OUTAGE,
    SURVEY,
    INFORMATION,
    VERIFICATION,
}

enum class InsightPriority {
    HIGH,
    NORMAL,
    LOW,
}

data class MessageInsight(
    val kind: InsightKind,
    val priority: InsightPriority,
)

object MessageInsightClassifier {
    const val KIND_KEY = "insight_kind"
    const val PRIORITY_KEY = "insight_priority"

    private val marks = Regex("\\p{M}+")
    private val spaces = Regex("\\s+")
    private val rejected =
        Regex(
            """\b(?:basvurunuz|talebiniz|muracaatiniz)\b.{0,100}\b(?:reddedil|olumsuz|eksik evrak)""",
        )
    private val action =
        intentPattern(
            """guc asim""",
            """anlasma guc.{0,100}(?:astig|asil|uzerinde)""",
            """gecikmis borc""",
            """yasal takip""",
            """icra takibi""",
            """odeme basarisiz""",
            """odemeniz gerceklesmedi""",
            """borc.{0,100}(?:kesilece|kesilmis|kesme ihbar)""",
            """eksik evrak""",
            """isleminizi tamamlamaniz gerekmektedir""",
        )
    private val securityHigh =
        intentPattern(
            """supheli islem""",
            """yetkisiz islem""",
            """izniniz disinda""",
            """bilginiz disinda""",
            """hesabiniz bloke""",
            """kartiniz bloke""",
            """sim kart degisikligi""",
            """sim kart degisimi""",
        )
    private val securityNotice =
        intentPattern(
            """adiniza kayitli hatlar""",
            """hatlarinizi.{0,100}tanima""",
            """guvenlik uyarisi""",
            """dolandiricilik konusunda""",
            """sifrenizi kimseyle paylasmayin""",
        )
    private val due =
        intentPattern(
            """son odeme tarih""",
            """son odeme gun""",
            """odemeniz gereken""",
            """odenmesi gereken""",
            """faturanin son odeme""",
            """vadesi gelen""",
            """faturaniz duzenlenmis""",
            """faturaniz olusturulmus""",
            """vergi borcunuz""",
        )
    private val restored =
        intentPattern(
            """enerji saglanmistir""",
            """enerji verilmistir""",
            """ariza giderilmistir""",
            """kesinti sona ermistir""",
            """planlanan calisma tamamlanmis""",
        )
    private val outage =
        intentPattern(
            """elektrik kesinti""",
            """su kesinti""",
            """planli kesinti""",
            """planli calisma""",
            """planlanan calisma""",
            """enerji verilmesi""",
            """enerji verilemeyecektir""",
            """ariza nedeniyle""",
            """bolgedeki ariza""",
        )
    private val survey =
        intentPattern(
            """memnuniyet anket""",
            """anketimize""",
            """anketimizi""",
            """ankete katil""",
            """hizmet standartlarimizi gelistirmek""",
            """goruslerinizi onemsiyoruz""",
            """memnuniyetinizi olcmek""",
        )
    private val information =
        intentPattern(
            """basvurunuz onaylanmis""",
            """talebiniz tamamlanmis""",
            """odemeniz alinmis""",
            """odemeniz gerceklesmis""",
            """guvence bedeli iadesi""",
            """aboneliginiz sonlandirilmis""",
        )

    private fun intentPattern(vararg alternatives: String): Regex =
        Regex(alternatives.joinToString(separator = "|", prefix = """\b(?:""", postfix = ")"))

    private fun normalized(body: String): String =
        Normalizer.normalize(
            body.take(MessageCategorizer.MAX_EVAL_BODY_LENGTH).lowercase(Locale.ROOT).replace('ı', 'i'),
            Normalizer.Form.NFD,
        ).replace(marks, "").replace(spaces, " ")

    /** High-confidence Turkish intent signals, never sender-name alone. */
    fun turkishIntent(body: String): MessageInsight? {
        val text = normalized(body)
        return when {
            rejected.containsMatchIn(text) || action.containsMatchIn(text) ->
                MessageInsight(InsightKind.ACTION_REQUIRED, InsightPriority.HIGH)

            securityHigh.containsMatchIn(text) -> MessageInsight(InsightKind.SECURITY, InsightPriority.HIGH)
            due.containsMatchIn(text) -> MessageInsight(InsightKind.PAYMENT, InsightPriority.NORMAL)
            securityNotice.containsMatchIn(text) -> MessageInsight(InsightKind.SECURITY, InsightPriority.NORMAL)
            restored.containsMatchIn(text) -> MessageInsight(InsightKind.INFORMATION, InsightPriority.LOW)
            outage.containsMatchIn(text) -> MessageInsight(InsightKind.OUTAGE, InsightPriority.NORMAL)
            survey.containsMatchIn(text) -> MessageInsight(InsightKind.SURVEY, InsightPriority.LOW)
            information.containsMatchIn(text) -> MessageInsight(InsightKind.INFORMATION, InsightPriority.NORMAL)
            else -> null
        }
    }

    /** Preserve OTP, actual transactions, and scam flags ahead of advisory phrases. */
    fun classify(
        category: Category,
        subCategory: SubCategory?,
        body: String,
    ): MessageInsight? =
        when {
            subCategory == SubCategory.SCAM -> MessageInsight(InsightKind.SECURITY, InsightPriority.HIGH)
            category == Category.OTP || subCategory == SubCategory.OTP ->
                MessageInsight(InsightKind.VERIFICATION, InsightPriority.HIGH)

            subCategory == SubCategory.TRANSACTION -> MessageInsight(InsightKind.FINANCE, InsightPriority.NORMAL)
            category == Category.PERSONAL || category == Category.SPAM -> null
            else ->
                turkishIntent(body)
                    ?: when (subCategory) {
                        SubCategory.BILL -> MessageInsight(InsightKind.PAYMENT, InsightPriority.NORMAL)
                        SubCategory.RECHARGE, SubCategory.INVESTMENT, SubCategory.MUTUAL_FUND ->
                            MessageInsight(InsightKind.FINANCE, InsightPriority.NORMAL)

                        SubCategory.DELIVERY, SubCategory.TRAVEL, SubCategory.APPOINTMENT ->
                            MessageInsight(InsightKind.INFORMATION, InsightPriority.NORMAL)

                        else -> null
                    }
        }
}
