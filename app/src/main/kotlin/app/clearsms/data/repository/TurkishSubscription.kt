package app.clearsms.data.repository

/** Only runs for recognized Turkish utility notices. Never guesses from arbitrary digits. */
internal object TurkishSubscription {
    private val before =
        Regex(
            "(?i)(?<!\\d)(\\d{3,20})(?!\\d)\\s*(?:['’]?\\s*)?" +
                "(?:numaral[iIİı]|nolu|no\\.?['’]?\\s*lu)\\s*" +
                "(?:\\(beyan\\s+no\\s*:\\s*\\d+\\)\\s*)?(?:elektrik\\s+)?" +
                "(?:abone|tesisat|hizmet|s[öoÖO]zle[şsŞS]me|hesap)",
        )
    private val after =
        Regex(
            "(?i)(?:abone(?:lik)?|tesisat|hizmet|s[öoÖO]zle[şsŞS]me(?:\\s+hesap)?|s[öoÖO]z\\.?)" +
                "\\s*(?:numaras[iIİı]|no\\.?)[\\s.:]*(\\d{3,20})(?!\\d)",
        )
    private val middle =
        Regex(
            "(?i)(?<!\\d)(\\d{3,20})(?!\\d)\\s+(?:tesisat|hizmet\\s+numaral[iIİı]|" +
                "s[öoÖO]zle[şsŞS]me\\s+(?:hesap\\s+)?(?:no\\.?|numaral[iIİı]))",
        )

    fun number(body: String): String? =
        before.find(body)?.groupValues?.get(1)
            ?: after.find(body)?.groupValues?.get(1)
            ?: middle.find(body)?.groupValues?.get(1)
}
