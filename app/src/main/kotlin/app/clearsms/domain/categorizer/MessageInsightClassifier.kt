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
            """vadesi (?:gecmis|gecikmis)""",
            """odenmemis (?:elektrik |su )?(?:fatura|borc)""",
            """(?:elektrik|enerji|su).{0,50}borc.{0,80}kesilece""",
            """odeme yapilmamasi halinde.{0,80}kesilece""",
            """basvuru(?:nuza|suna) not eklen""",
            """basvurunuz.{0,80}(?:duzeltme|iade edil|eksik belge)""",
            """yasal takip""",
            """icra takibi""",
            """odeme basarisiz""",
            """odemeniz gerceklesmedi""",
            """borc.{0,100}(?:kesilece|kesilmis|kesme ihbar)""",
            """eksik evrak""",
            """isleminizi tamamlamaniz gerekmektedir""",
            """(?:ruhsat|abonelik|basvuru).{0,80}(?:eksik|reddedil|iptal edilecektir)""",
            """(?:belge|evrak).{0,70}(?:tamamlamaniz|ibraz etmeniz|iletmeniz)""",
            """(?:odeme|borc).{0,70}(?:gecikme|gecikmistir)""",
            """(?:faaliyet|hizmet).{0,80}(?:durdurulacaktir|aski(?:ya)? alinacaktir)""",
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
            """ariza (?:basariyla )?giderilmis""",
            """kesinti.{0,50}sona erdi""",
            """kesinti sona ermistir""",
            """planlanan calisma tamamlanmis""",
            """kesinti sona ermis""",
            """kesinti.{0,60}giderilmis""",
            """enerji (?:yeniden )?verilmistir""",
            """su (?:yeniden )?verilmistir""",
        )
    private val outage =
        intentPattern(
            """elektrik kesinti""",
            """su kesinti""",
            """planli kesinti""",
            """planli (?:elektrik|su) kesinti""",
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
    private val routine =
        intentPattern(
            """vefat ilani""",
            """cenaze namazi""",
            """kandiliniz(?:i)? (?:mubarek|kutla)""",
            """(?:mevlid|mevlit|regaip|mira[cç]|berat) kandili.{0,80}kutla""",
            """bayraminiz(?:i)? (?:kutla|mubarek)""",
            """cumhuriyet bayraminiz(?:i)? kutla""",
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
        Normalizer
            .normalize(
                body.take(MessageCategorizer.MAX_EVAL_BODY_LENGTH).lowercase(Locale.ROOT).replace('ı', 'i'),
                Normalizer.Form.NFD,
            ).replace(marks, "")
            .replace(spaces, " ")

    /** High-confidence Turkish intent signals, never sender-name alone. */
    fun turkishIntent(body: String): MessageInsight? {
        val text = normalized(body)
        val kind =
            when {
                rejected.containsMatchIn(text) || action.containsMatchIn(text) -> InsightKind.ACTION_REQUIRED
                securityHigh.containsMatchIn(text) -> InsightKind.SECURITY
                due.containsMatchIn(text) -> InsightKind.PAYMENT
                securityNotice.containsMatchIn(text) -> InsightKind.SECURITY
                restored.containsMatchIn(text) -> InsightKind.INFORMATION
                outage.containsMatchIn(text) -> InsightKind.OUTAGE
                survey.containsMatchIn(text) -> InsightKind.SURVEY
                routine.containsMatchIn(text) -> InsightKind.INFORMATION
                information.containsMatchIn(text) -> InsightKind.INFORMATION
                else -> return null
            }
        val routineNotice = restored.containsMatchIn(text) || routine.containsMatchIn(text)
        val priority =
            when {
                kind == InsightKind.ACTION_REQUIRED -> InsightPriority.HIGH
                kind == InsightKind.SECURITY && securityHigh.containsMatchIn(text) -> InsightPriority.HIGH
                kind == InsightKind.SURVEY -> InsightPriority.LOW
                kind == InsightKind.INFORMATION && routineNotice -> InsightPriority.LOW
                else -> InsightPriority.NORMAL
            }
        return MessageInsight(kind, priority)
    }

    /** Preserve OTP, actual transactions, and scam flags ahead of advisory phrases. */
    fun classify(
        category: Category,
        subCategory: SubCategory?,
        body: String,
    ): MessageInsight? {
        if (subCategory == SubCategory.SCAM) return MessageInsight(InsightKind.SECURITY, InsightPriority.HIGH)
        if (category == Category.OTP || subCategory == SubCategory.OTP) {
            return MessageInsight(InsightKind.VERIFICATION, InsightPriority.HIGH)
        }
        if (subCategory == SubCategory.TRANSACTION) return MessageInsight(InsightKind.FINANCE, InsightPriority.NORMAL)
        if (category == Category.PERSONAL || category == Category.SPAM) return null
        turkishIntent(body)?.let { return it }
        val kind =
            when (subCategory) {
                SubCategory.BILL -> InsightKind.PAYMENT
                SubCategory.RECHARGE, SubCategory.INVESTMENT, SubCategory.MUTUAL_FUND -> InsightKind.FINANCE
                SubCategory.DELIVERY, SubCategory.TRAVEL, SubCategory.APPOINTMENT -> InsightKind.INFORMATION
                else -> return null
            }
        return MessageInsight(kind, InsightPriority.NORMAL)
    }
}
