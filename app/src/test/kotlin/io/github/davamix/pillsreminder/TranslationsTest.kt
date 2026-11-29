package io.github.davamix.pillsreminder

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/**
 * The Spanish texts against the English ones (P9 SPEC §4.3.7, plan D-18), for what Lint's translation checks don't
 * see: the files mirror each other, the placeholders and the non-breaking spaces stay, and no text is left in English.
 * It reads the resource files in `src/main/res`, from the module's directory, where Gradle runs the unit tests.
 */
class TranslationsTest {
    @Test
    fun `the Spanish folder has a file for each English strings file, and no other`() {
        assertEquals(english.keys, spanish.keys)
    }

    @Test
    fun `each Spanish file has the strings and plurals of its English file, and no other`() {
        for ((file, texts) in english) {
            assertEquals(texts.keys, spanish[file]?.keys, file)
        }
    }

    @Test
    fun `each Spanish text has the placeholders of its English text, in any order`() {
        val wrong = translations.filter { placeholders(it.english) != placeholders(it.spanish) }
        assertTrue(wrong.isEmpty()) { "Placeholders differ in ${wrong.joinToString { it.where }}" }
    }

    @Test
    fun `each Spanish text keeps the non-breaking spaces of its English text`() {
        val wrong = translations.filter { nonBreakingSpaces(it.spanish) < nonBreakingSpaces(it.english) }
        assertTrue(wrong.isEmpty()) { "Non-breaking spaces lost in ${wrong.joinToString { it.where }}" }
    }

    @Test
    fun `no Spanish text is left as its English, apart from those that are the same in both languages`() {
        val same = translations.filter { it.spanish == it.english && it.name !in SAME_IN_BOTH }
        assertTrue(same.isEmpty()) { "Still in English: ${same.joinToString { it.where }}" }
    }

    @Test
    fun `the texts listed as the same in both languages exist, and are the same`() {
        val listed = translations.filter { it.name in SAME_IN_BOTH }
        assertEquals(SAME_IN_BOTH, listed.map { it.name }.toSet())
        val differ = listed.filter { it.spanish != it.english }
        assertTrue(differ.isEmpty()) { "Listed as the same, but translated: ${differ.joinToString { it.where }}" }
    }

    @Test
    fun `day and month names are in Spanish in the Spanish files`() {
        assertEquals("es", spanish["strings_common.xml"]?.get("date_locale")?.get(SINGLE))
    }

    @Test
    fun `the English files keep English day and month names`() {
        assertEquals("en", english["strings_common.xml"]?.get("date_locale")?.get(SINGLE))
    }

    /** A Spanish text, with the English text it translates. */
    private data class Translation(
        val file: String,
        val name: String,
        val quantity: String,
        val english: String,
        val spanish: String,
    ) {
        val where get() = if (quantity == SINGLE) "$file $name" else "$file $name ($quantity)"
    }

    private companion object {
        /** The quantity of a `<string>`, which has only one text. */
        const val SINGLE = ""

        /** Texts with no words, or with only a name, which read the same in Spanish. */
        val SAME_IN_BOTH =
            setOf(
                "date_pattern",
                "date_pattern_with_year",
                "day_and_time",
                "medicine_and_dose",
                "schedule_summary",
                "home_row_when",
                "home_minutes",
                "home_hours",
                "home_hours_minutes",
                "home_days_hours",
                "reminder_title",
                "reminder_text",
                "treatment_status_detail",
                "settings_hyperos_heading",
            )

        private val PLACEHOLDER = Regex("""%(\d+\$)?[a-z]""")

        /** How the resource files write a non-breaking space: as an escape, or as the character itself. */
        private const val NBSP_ESCAPE = "\\u00A0"

        val res = File("src/main/res")
        val english by lazy { folder("values") }
        val spanish by lazy { folder("values-es") }

        /** Every Spanish text, with its English one: for a plural form English hasn't, such as `many`, its `other`. */
        val translations by lazy {
            spanish.flatMap { (file, texts) ->
                texts.flatMap { (name, items) ->
                    val englishItems = english[file]?.get(name).orEmpty()
                    items.mapNotNull { (quantity, text) ->
                        (englishItems[quantity] ?: englishItems["other"])?.let { Translation(file, name, quantity, it, text) }
                    }
                }
            }
        }

        fun placeholders(text: String) =
            PLACEHOLDER
                .findAll(text)
                .map { it.value }
                .sorted()
                .toList()

        fun nonBreakingSpaces(text: String) = text.split(NBSP_ESCAPE).size - 1 + text.count { it == Char(0xA0) }

        /** The folder's `strings*.xml` files, by name: each text by its name, then by its quantity. */
        fun folder(name: String): Map<String, Map<String, Map<String, String>>> {
            val dir = File(res, name)
            check(dir.isDirectory) { "No folder ${dir.absolutePath}" }
            val files = dir.listFiles { file -> file.name.startsWith("strings") && file.name.endsWith(".xml") }.orEmpty()
            return files.sortedBy { it.name }.associate { it.name to texts(it) }
        }

        /** The translatable strings and plurals of [file]. */
        fun texts(file: File): Map<String, Map<String, String>> {
            val root =
                DocumentBuilderFactory
                    .newInstance()
                    .newDocumentBuilder()
                    .parse(file)
                    .documentElement
            return root
                .childElements()
                .filter { it.getAttribute("translatable") != "false" }
                .associate { element ->
                    val name = element.getAttribute("name")
                    name to
                        when (element.tagName) {
                            "string" -> mapOf(SINGLE to element.textContent)
                            "plurals" -> element.childElements().associate { it.getAttribute("quantity") to it.textContent }
                            else -> error("${file.name}: an unexpected <${element.tagName}>, $name")
                        }
                }
        }

        fun Element.childElements(): List<Element> = (0 until childNodes.length).map { childNodes.item(it) }.filterIsInstance<Element>()
    }
}
