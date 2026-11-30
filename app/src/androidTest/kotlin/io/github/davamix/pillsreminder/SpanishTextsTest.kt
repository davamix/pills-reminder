package io.github.davamix.pillsreminder

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.davamix.pillsreminder.ui.common.DateTimeText
import io.github.davamix.pillsreminder.ui.common.DateTimeWords
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Locale

/**
 * The texts in each language, on Android's own java.time and plural rules (P9 SPEC §4.3.7, NF-8, NF-11), where
 * `TranslationsTest` only reads the files. Each test reads the resources in a context of its language, so it runs on
 * any device, whatever the language of the device or of the app. Times are written in 24-hour form, whatever the
 * device's setting. Test names are sentences with no punctuation but `-` (P1-D7).
 */
@RunWith(AndroidJUnit4::class)
class SpanishTextsTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val spanish = contextIn("es")
    private val english = contextIn("en")

    /** Monday 23 November 2026, the first day of the specification's example. */
    private val today = LocalDate.of(2026, 11, 23)

    @Test
    fun `Spanish dates have Spanish day and month names and words`() {
        assertEquals("es", spanish.getString(R.string.date_locale))
        val dates = dateTimeText(spanish)

        assertEquals("lun 23 nov", dates.date(today, today.minusDays(3)))
        assertEquals("mar 30 nov 2027", dates.date(LocalDate.of(2027, 11, 30), today))
        assertEquals("hoy 16:00", dates.dateTime(today.atTime(16, 0), today))
        assertEquals("mañana 00:00", dates.dateTime(today.plusDays(1).atTime(0, 0), today))
        assertEquals("ayer 23:50", dates.dateTime(today.minusDays(1).atTime(23, 50), today))
    }

    @Test
    fun `English dates have English day and month names and words`() {
        assertEquals("en", english.getString(R.string.date_locale))
        val dates = dateTimeText(english)

        assertEquals("Mon 23 Nov", dates.date(today, today.minusDays(3)))
        assertEquals("Tue 30 Nov 2027", dates.date(LocalDate.of(2027, 11, 30), today))
        assertEquals("Today 16:00", dates.dateTime(today.atTime(16, 0), today))
        assertEquals("Tomorrow 00:00", dates.dateTime(today.plusDays(1).atTime(0, 0), today))
        assertEquals("Yesterday 23:50", dates.dateTime(today.minusDays(1).atTime(23, 50), today))
    }

    @Test
    fun `every plural is a count or a unit name or the editor preview`() {
        val plurals =
            R.plurals::class.java.fields
                .map { it.getInt(null) }
                .toSet()

        assertEquals(COUNTS + UNIT_NAMES + PREVIEW, plurals)
    }

    @Test
    fun `every Spanish count formats with 1 and 2 and a million and holds the count`() = assertCounts(spanish)

    @Test
    fun `every English count formats with 1 and 2 and a million and holds the count`() = assertCounts(english)

    @Test
    fun `every Spanish unit name has a singular and a plural`() = assertUnitNames(spanish)

    @Test
    fun `every English unit name has a singular and a plural`() = assertUnitNames(english)

    @Test
    fun `the editor preview formats in Spanish with 1 and 2 and a million takes`() {
        assertEquals("1 toma: lun 23 nov, 16:00.", preview(spanish, 1))
        assertEquals("21 tomas. La última: lun 30 nov, 00:00.", preview(spanish, 21))
        assertEquals("1.000.000 tomas. La última: lun 30 nov, 00:00.", preview(spanish, 1_000_000))
    }

    @Test
    fun `the editor preview formats in English with 1 and 2 and a million takes`() {
        assertEquals("1 take, on Mon 23 Nov at 16:00.", preview(english, 1))
        assertEquals("21 takes. The last one is on Mon 30 Nov at 00:00.", preview(english, 21))
        assertEquals("1,000,000 takes. The last one is on Mon 30 Nov at 00:00.", preview(english, 1_000_000))
    }

    /**
     * Each count's text for 2 and for a million holds its count, and a million reads like 2 (Spanish's `many` form, for
     * a million, has the text of `other`). The `one` form may leave the count out: "Cada hora", "Every hour".
     */
    private fun assertCounts(language: Context) {
        for (id in COUNTS) {
            val name = language.resources.getResourceEntryName(id)
            val one = language.resources.getQuantityString(id, 1, 1)
            val two = language.resources.getQuantityString(id, 2, 2)
            val million = language.resources.getQuantityString(id, MILLION, MILLION)

            assertTrue("$name for 1 is empty", one.isNotBlank())
            assertTrue("$name for 2 has no count: $two", "2" in two)
            assertEquals("$name for a million", two.replace("2", "$MILLION"), million)
        }
    }

    /** Each unit name differs for 1 and for 2, and a million reads like 2: "hora", "horas", "horas". */
    private fun assertUnitNames(language: Context) {
        for (id in UNIT_NAMES) {
            val name = language.resources.getResourceEntryName(id)
            val one = language.resources.getQuantityString(id, 1)
            val two = language.resources.getQuantityString(id, 2)

            assertTrue("$name for 1 is empty", one.isNotBlank())
            assertNotEquals("$name for 1 and 2", one, two)
            assertEquals("$name for a million", two, language.resources.getQuantityString(id, MILLION))
        }
    }

    /** The editor's preview as the medicine editor writes it, with the count from the language's number format. */
    private fun preview(
        language: Context,
        count: Int,
    ): String {
        val dates = dateTimeText(language)
        val last = if (count == 1) LocalDateTime.of(2026, 11, 23, 16, 0) else LocalDateTime.of(2026, 11, 30, 0, 0)
        val number = dates.number(count.toLong())
        return language.resources.getQuantityString(
            R.plurals.editor_preview,
            count,
            number,
            dates.date(last.toLocalDate(), today),
            dates.time(last),
        )
    }

    private fun contextIn(language: String): Context {
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocales(LocaleList.forLanguageTags(language))
        return context.createConfigurationContext(configuration)
    }

    /** Dates and times as the app writes them in [language]'s resources, in 24-hour form. */
    private fun dateTimeText(language: Context) =
        DateTimeText(
            Locale.forLanguageTag(language.getString(R.string.date_locale)),
            true,
            DateTimeWords(
                today = language.getString(R.string.day_today),
                tomorrow = language.getString(R.string.day_tomorrow),
                yesterday = language.getString(R.string.day_yesterday),
                dayAndTime = language.getString(R.string.day_and_time),
                datePattern = language.getString(R.string.date_pattern),
                dateWithYearPattern = language.getString(R.string.date_pattern_with_year),
            ),
        )

    private companion object {
        const val MILLION = 1_000_000

        /** Plurals with the count in them, as `%d`. A new plural goes into one of the three sets. */
        val COUNTS =
            setOf(
                R.plurals.schedule_every_minutes,
                R.plurals.schedule_every_hours,
                R.plurals.schedule_every_days,
                R.plurals.schedule_every_weeks,
                R.plurals.schedule_for_days,
                R.plurals.schedule_for_weeks,
                R.plurals.home_days,
                R.plurals.home_check_warning,
                R.plurals.reminders_summary,
                R.plurals.settings_check_to_check,
            )

        /** A unit's name, without its count: "hora" or "horas". */
        val UNIT_NAMES = setOf(R.plurals.unit_minutes, R.plurals.unit_hours, R.plurals.unit_days, R.plurals.unit_weeks)

        /** The medicine editor's preview: the count as text, a date and a time. */
        val PREVIEW = setOf(R.plurals.editor_preview)
    }
}
