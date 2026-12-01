package app.clearsms

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Keeps the generated translation status block in `README.md` honest.
 *
 * WHY: the README advertises per-language coverage, and a status table that
 * silently rots is worse than none. `scripts/translation_status.py` writes
 * the block; this test recomputes the same numbers straight from the
 * resource files and fails when the README disagrees, so a translation PR
 * that forgets to regenerate the table cannot land. The counting rule is
 * deliberately duplicated here rather than shelling out to Python: the
 * test must run wherever the unit tests run.
 *
 * Counting rule (identical to the script's docstring): denominator = every
 * `<string>`, `<plurals>` and `<string-array>` in `values/` without
 * `translatable="false"`, a plurals counting as ONE item; numerator = how
 * many of those names the locale's directory defines. Coverage measures
 * presence, not quality.
 *
 * Only genuine locale qualifiers (`ru`, `pt-rBR`, `b+sr+Latn`) count as
 * languages. `values-night` already exists in this repo and is a theme
 * qualifier, not a language; `values-v31`, `values-land`, `values-sw600dp`
 * and a locale combined with another qualifier are likewise excluded.
 */
class TranslationStatusTest {
    private val resDir = repoDir("app/src/main/res")
    private val readme = repoFile("README.md")

    @Test
    fun `README translation status block matches the resource files`() {
        val total = translatableNames(resDir.resolve("values"), respectFlag = true)
        val rows =
            localeDirs(resDir).map { (qualifier, dir) ->
                qualifier to (translatableNames(dir, respectFlag = false) intersect total).size
            }
        val expected = render(total.size, rows)
        val actual = markedBlock(readme.readText())
        assertWithMessage(
            "README.md translation status is stale - run python3 scripts/translation_status.py",
        ).that(actual).isEqualTo(expected)
    }

    @Test
    fun `the default locale has the expected shape`() {
        val values = resDir.resolve("values")
        val all = translatableNames(values, respectFlag = false)
        val translatable = translatableNames(values, respectFlag = true)
        // Sanity: there are many strings, and translatable="false" entries exist and are excluded.
        assertThat(translatable.size).isGreaterThan(500)
        assertThat(all.size).isGreaterThan(translatable.size)
        assertThat(translatable).doesNotContain("url_source_code")
        // The product name is translatable="false" (strings_notranslate.xml), so it is not
        // in the denominator: 742 items, not 743, as of the file split by translatability.
        assertThat(translatable).doesNotContain("app_name")
        assertThat(all).contains("app_name")
        assertThat(translatable).contains("nav_inbox")
    }

    @Test
    fun `values-night and other non-locale qualifiers are not languages`() {
        // The repo really has values-night; it must never appear in the table.
        assertThat(resDir.resolve("values-night").isDirectory).isTrue()
        assertThat(localeDirs(resDir).map { it.first }).doesNotContain("night")

        listOf("night", "v31", "land", "sw600dp", "ldrtl", "w820dp", "xhdpi", "ru-night", "en-rUS-v21", "car")
            .forEach { assertWithMessage(it).that(isLocaleQualifier(it)).isFalse() }
        listOf("ru", "de", "pt-rBR", "zh-rTW", "b+sr+Latn", "b+zh+Hans", "b+es+419")
            .forEach { assertWithMessage(it).that(isLocaleQualifier(it)).isTrue() }
    }

    @Test
    fun `a plurals counts as one item regardless of its quantities`() {
        val dir =
            java.nio.file.Files
                .createTempDirectory("values-xx")
                .toFile()
        try {
            dir.resolve("strings.xml").writeText(
                """
                <resources>
                    <string name="a">A</string>
                    <string name="b" translatable="false">B</string>
                    <plurals name="c">
                        <item quantity="one">%d</item>
                        <item quantity="few">%d</item>
                        <item quantity="many">%d</item>
                        <item quantity="other">%d</item>
                    </plurals>
                    <string-array name="d"><item>x</item><item>y</item></string-array>
                </resources>
                """.trimIndent(),
            )
            assertThat(translatableNames(dir, respectFlag = true)).containsExactly("a", "c", "d")
            assertThat(translatableNames(dir, respectFlag = false)).containsExactly("a", "b", "c", "d")
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `rendering with zero translations states that plainly`() {
        val block = render(742, emptyList())
        assertThat(block).contains("Henüz çeviri yok")
        assertThat(block).contains("742 çevrilebilir metin")
        assertThat(block).doesNotContain("| Dil |")
    }

    @Test
    fun `rendering a locale truncates the percentage and names the language`() {
        val block = render(742, listOf("ru" to 741, "b+sr+Latn" to 742))
        assertThat(block).contains("| Rusça | `ru` | 741 / 742 | 99% |")
        assertThat(block).contains("| Sırpça (Latin yazısı) | `b+sr+Latn` | 742 / 742 | 100% |")
        assertThat(block).contains("çeviri kalitesini ölçmez")
    }

    // --- the counting rule, mirrored from scripts/translation_status.py ---

    private val legacyLocale = Regex("^[a-z]{2}(-r[A-Z]{2})?$")
    private val bcp47Locale = Regex("^b\\+[a-zA-Z]{2,3}(\\+[a-zA-Z0-9]{1,8})*$")

    private fun isLocaleQualifier(qualifier: String) = legacyLocale.matches(qualifier) || bcp47Locale.matches(qualifier)

    private fun localeDirs(res: File): List<Pair<String, File>> =
        res
            .listFiles()!!
            .filter { it.isDirectory && it.name.startsWith("values-") }
            .map { it.name.removePrefix("values-") to it }
            .filter { isLocaleQualifier(it.first) }
            .sortedBy { it.first }

    private fun translatableNames(
        dir: File,
        respectFlag: Boolean,
    ): Set<String> {
        val factory = DocumentBuilderFactory.newInstance()
        val names = mutableSetOf<String>()
        dir.listFiles()!!.filter { it.extension == "xml" }.sortedBy { it.name }.forEach { file ->
            val root = factory.newDocumentBuilder().parse(file).documentElement
            if (root.tagName != "resources") return@forEach
            val children = root.childNodes
            for (i in 0 until children.length) {
                val el = children.item(i) as? org.w3c.dom.Element ?: continue
                if (el.tagName !in setOf("string", "plurals", "string-array")) continue
                if (respectFlag && el.getAttribute("translatable") == "false") continue
                el.getAttribute("name").takeIf { it.isNotEmpty() }?.let(names::add)
            }
        }
        return names
    }

    private fun render(
        total: Int,
        rows: List<Pair<String, Int>>,
    ): String {
        val lines = mutableListOf(GENERATED_NOTE)
        if (rows.isEmpty()) {
            lines +=
                "Henüz çeviri yok. Uygulama yalnızca İngilizce olarak sunuluyor; " +
                "$total çevrilebilir metin var (çoğul metinler bir kez sayılır). " +
                "Çeviri eklemek için [çeviri rehberine](docs/translating.md) bakın."
            return lines.joinToString("\n")
        }
        lines += "| Dil | Kod | Çevrilen | Kapsam |"
        lines += "| --- | --- | ---: | ---: |"
        rows.forEach { (code, count) ->
            val pct = if (total == 0) 0 else count * 100 / total
            lines += "| ${LANGUAGE_NAMES[code] ?: code} | `$code` | $count / $total | $pct% |"
        }
        lines += ""
        lines +=
            "Kapsam, İngilizce kaynaklardaki $total çevrilebilir öğeden " +
            "kaçının çevirisinin bulunduğunu gösterir (çoğullar bir kez sayılır); çeviri kalitesini ölçmez. " +
            "Güncellemek için `python3 scripts/translation_status.py` çalıştırın."
        return lines.joinToString("\n")
    }

    private fun markedBlock(readme: String): String {
        val start = readme.indexOf(START_MARKER)
        val end = readme.indexOf(END_MARKER)
        assertWithMessage("README.md must contain the translation-status markers").that(start).isAtLeast(0)
        assertThat(end).isGreaterThan(start)
        return readme.substring(start + START_MARKER.length, end).trim('\n')
    }

    private companion object {
        const val START_MARKER = "<!-- translation-status:start -->"
        const val END_MARKER = "<!-- translation-status:end -->"
        const val GENERATED_NOTE = "<!-- scripts/translation_status.py ile otomatik oluşturulur; elle düzenlemeyin. -->"

        /** Display names the script knows; anything else renders as its code. Keep in sync. */
        val LANGUAGE_NAMES =
            mapOf(
                "ar" to "Arapça",
                "bn" to "Bengalce",
                "cs" to "Çekçe",
                "da" to "Danca",
                "de" to "Almanca",
                "el" to "Yunanca",
                "es" to "İspanyolca",
                "fa" to "Farsça",
                "fi" to "Fince",
                "fr" to "Fransızca",
                "gu" to "Guceratça",
                "he" to "İbranice",
                "hi" to "Hintçe",
                "hu" to "Macarca",
                "id" to "Endonezce",
                "in" to "Endonezce",
                "it" to "İtalyanca",
                "iw" to "İbranice",
                "ja" to "Japonca",
                "kn" to "Kannada",
                "ko" to "Korece",
                "ml" to "Malayalam",
                "mr" to "Marathi",
                "nb" to "Norveççe (Bokmål)",
                "nl" to "Felemenkçe",
                "pl" to "Lehçe",
                "pt" to "Portekizce",
                "pt-rBR" to "Portekizce (Brezilya)",
                "pt-rPT" to "Portekizce (Portekiz)",
                "ro" to "Romence",
                "ru" to "Rusça",
                "sk" to "Slovakça",
                "sv" to "İsveççe",
                "ta" to "Tamilce",
                "te" to "Telugu",
                "th" to "Tayca",
                "tr" to "Türkçe",
                "uk" to "Ukraynaca",
                "vi" to "Vietnamca",
                "zh-rCN" to "Çince (Basitleştirilmiş)",
                "zh-rTW" to "Çince (Geleneksel)",
                "b+hi+Latn" to "Hintçe (Latin yazısı)",
                "b+sr+Latn" to "Sırpça (Latin yazısı)",
                "b+zh+Hans" to "Çince (Basitleştirilmiş)",
                "b+zh+Hant" to "Çince (Geleneksel)",
            )

        /** Locates a repo file whether the test runs from the module (`app/`) or the repo root. */
        fun repoFile(repoRelativePath: String): File =
            listOf(File(repoRelativePath), File(repoRelativePath.removePrefix("app/")), File("..", repoRelativePath))
                .firstOrNull { it.isFile }
                ?: error("Cannot locate $repoRelativePath from ${File(".").absolutePath}")

        fun repoDir(repoRelativePath: String): File =
            listOf(File(repoRelativePath), File(repoRelativePath.removePrefix("app/")), File("..", repoRelativePath))
                .firstOrNull { it.isDirectory }
                ?: error("Cannot locate $repoRelativePath from ${File(".").absolutePath}")
    }
}
