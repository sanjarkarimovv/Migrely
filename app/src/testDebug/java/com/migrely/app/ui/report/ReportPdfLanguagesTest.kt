package com.migrely.app.ui.report

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import com.migrely.app.datasource.report.model.ReportBlockDataModel
import com.migrely.app.datasource.report.model.ReportDocumentDataModel
import com.migrely.app.datasource.report.model.ReportPaperDataModel
import com.migrely.app.di.reportDateTimeFormatter
import com.migrely.app.locale.ResourceReportStringsFactory
import com.migrely.app.report.data.mapper.ReportDocumentMapper
import com.migrely.app.report.data.strings.ReportText
import com.migrely.app.report.domain.model.ReportAttackDomainModel
import com.migrely.app.report.domain.model.ReportBuiltInTagDomainModel
import com.migrely.app.report.domain.model.ReportDatesDomainModel
import com.migrely.app.report.domain.model.ReportDayLevelDomainModel
import com.migrely.app.report.domain.model.ReportDomainModel
import com.migrely.app.report.domain.model.ReportLanguageDomainModel
import com.migrely.app.report.domain.model.ReportMedicationDomainModel
import com.migrely.app.report.domain.model.ReportMedicationKindDomainModel
import com.migrely.app.report.domain.model.ReportMonthDomainModel
import com.migrely.app.report.domain.model.ReportNoteDomainModel
import com.migrely.app.report.domain.model.ReportPainLevelDomainModel
import com.migrely.app.report.domain.model.ReportSummaryDomainModel
import com.migrely.app.report.domain.model.ReportTagDomainModel
import com.migrely.app.report.ui.R as ReportR
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

private val TASHKENT: ZoneId = ZoneId.of("Asia/Tashkent")
private val LANGUAGES = listOf("en", "de", "es", "pt", "fr", "uz")

/**
 * How each language quotes the credit line in the switch's summary (D304: de „…“, es and pt “…”, fr «⍽…⍽»; uz «…»,
 * ux U2).
 */
private val QUOTED = mapOf(
    "en" to "One small line on the last page: “%s”",
    "de" to "Eine kleine Zeile auf der letzten Seite: „%s“",
    "es" to "Una línea pequeña en la última página: “%s”",
    "pt" to "Uma linha pequena na última página: “%s”",
    "fr" to "Une petite ligne sur la dernière page : « %s »",
    "uz" to "Oxirgi sahifada bitta ki\u00E7ik qator: \u00AB%s\u00BB"
)

/**
 * The PDF from the app's real resources, through the mapper as `:app` wires it (BRD D309, design D1, D2): the words,
 * the zero, the all-day row and the times in each report language, and the credit switch quoting the PDF's own line
 * (legal condition 3). The resources of the report's ui module and the mapper of its data module meet only here.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class)
class ReportPdfLanguagesTest {
    private val context: Context = RuntimeEnvironment.getApplication()
    private var appLocale: Locale = Locale.US
    private var phoneLocale: Locale = Locale.US
    private var is24Hour = false
    private val factory = ResourceReportStringsFactory(context, { appLocale }, { phoneLocale })
    private val mapper = ReportDocumentMapper(reportDateTimeFormatter { is24Hour })

    private fun pdf(
        language: String,
        report: ReportDomainModel = report()
    ): ReportDocumentDataModel =
        mapper.toData(report, ReportPaperDataModel.A4, TASHKENT, factory.create(language))

    private fun in_(language: String): Context = context.createConfigurationContext(
        Configuration(context.resources.configuration).apply {
            setLocale(Locale.forLanguageTag(language))
        }
    )

    @Test
    fun `The credit switch quotes the PDF's credit line exactly, in each of the app's languages`() {
        LANGUAGES.forEach { language ->
            val credit = pdf(language).credit!!
            val summary = in_(
                language
            ).getString(ReportR.string.report_credit_switch_summary, credit)

            assertEquals(language, String.format(QUOTED.getValue(language), credit), summary)
            assertEquals(language, in_(language).getString(ReportR.string.pdf_credit), credit)
        }
    }

    @Test
    fun `The credit line and the first page's Made with Migrely are in the report's language`() {
        val credits = LANGUAGES.associateWith { pdf(it).credit!! }

        assertEquals(LANGUAGES.size, credits.values.toSet().size)
        assertTrue(credits.getValue("de").startsWith("Erstellt mit Migrely"))
        assertTrue(
            (
                pdf(
                    "fr"
                ).blocks[1] as ReportBlockDataModel.Paragraph
                ).text.contains("Réalisé avec Migrely le")
        )
    }

    /** CLDR puts 0 in "one" for Portuguese, so "0 dia" would print without the zero's own line (ux 170, medical). */
    @Test
    fun `Given a total of 0 in Brazilian Portuguese then 0 dias no total`() {
        val quiet = report().copy(
            summary = SUMMARY.copy(migraineDays = 0, migraineDaysPerMonth = 0.0)
        )

        val facts = pdf(
            "pt",
            quiet
        ).blocks.filterIsInstance<ReportBlockDataModel.Facts>().single().facts

        assertEquals("0,0 (0 dias no total)", facts[0].value)
    }

    @Test
    fun `Given German then fixed words are German, and the note stays as typed (EC-REP-16)`() {
        val document = pdf("de")
        val rows = document.blocks.filterIsInstance<ReportBlockDataModel.Table>().first().rows

        assertEquals(
            "Von der Patientin oder dem Patienten selbst eingetragene Daten. Keine Diagnose.",
            document.footer
        )
        assertEquals("Ganzer Tag", rows[0][1])
        assertTrue(rows[0][0].endsWith(", ganzer Tag"))
        assertEquals(
            listOf("Linke Seite", "Übelkeit, Ko‘ngil aynishi", "Stress"),
            rows[0].subList(4, 7)
        )
        assertEquals(
            listOf(listOf("20. Okt. 2026", "Took ibuprofen")),
            document.blocks.filterIsInstance<ReportBlockDataModel.Table>().last().rows
        )
    }

    /**
     * EC-L10N-99: an Uzbek PDF from a German app has Android's words in the new letters, and an English PDF from the
     * Uzbek app has none of them; typed names and notes stay as typed in both (EC-L10N-92).
     */
    @Test
    fun `Given an Uzbek PDF from a German app then new letters, typed text as typed`() {
        appLocale = Locale.GERMANY

        val document = pdf("uz", typedReport())

        val heatMap = document.blocks.filterIsInstance<ReportBlockDataModel.HeatMap>().single()
        val weekdays = heatMap.weekdays
        assertTrue(weekdays.toString(), weekdays.containsAll(listOf("\u00C7", "\u015E")))
        assertFalse(
            weekdays.toString(),
            weekdays.any {
                it.startsWith("Ch") || it.startsWith("Sh")
            }
        )
        assertTypedTextAsTyped(document)
    }

    @Test
    fun `Given an English PDF from the Uzbek app then no new letters, typed text as typed`() {
        appLocale = Locale.forLanguageTag("uz-UZ")

        val document = pdf("en", typedReport())

        val heatMap = document.blocks.filterIsInstance<ReportBlockDataModel.HeatMap>().single()
        assertEquals(setOf("M", "T", "W", "F", "S"), heatMap.weekdays.toSet())
        assertFalse(
            document.toString(),
            document.toString().contains(
                Regex("[\u00D6\u00F6\u011E\u011F\u015E\u015F\u00C7\u00E7]")
            )
        )
        assertTypedTextAsTyped(document)
    }

    private fun assertTypedTextAsTyped(document: ReportDocumentDataModel) {
        val text = document.toString()
        TYPED.forEach { assertTrue(it, text.contains(it)) }
    }

    @Test
    fun `The French helped header is the medical CHANGE, word for word`() {
        val medications = pdf("fr").blocks.filterIsInstance<ReportBlockDataModel.Table>()[1]

        assertEquals("A beaucoup ou totalement aidé", medications.columns.last().title)
    }

    /** EC-REP-14: a Spanish app on a 12-hour US phone, the PDF in English, and the other way round. */
    @Test
    fun `Given a language unlike the app's then its own time words, the phone's region`() {
        appLocale = Locale.forLanguageTag("es-US")
        val english = pdf(
            "en"
        ).blocks.filterIsInstance<ReportBlockDataModel.Table>().first().rows[1][0]
        appLocale = Locale.US
        val spanish = pdf(
            "es"
        ).blocks.filterIsInstance<ReportBlockDataModel.Table>().first().rows[1][0]

        assertTrue(english, english.contains("PM"))
        assertFalse(english, english.contains("p."))
        assertTrue(spanish, spanish.contains("p.") && spanish.contains("m."))
        // The time, after the date, never breaks inside "2:30 p. m.".
        assertFalse(spanish, spanish.substringAfter(", ").contains(' '))
        assertEquals(
            Locale.forLanguageTag("es-US"),
            factory.create("es").locale
        )
    }

    @Test
    fun `Every text of every language comes from a resource, none is empty`() {
        LANGUAGES.forEach { language ->
            val strings = factory.create(language)
            ReportText.entries.forEach { text ->
                assertTrue("$language $text", strings.text(text).isNotBlank())
            }
            ReportBuiltInTagDomainModel.entries.forEach { tag ->
                assertTrue("$language $tag", strings.tag(tag).isNotBlank())
            }
        }
    }
}

private val SUMMARY = ReportSummaryDomainModel(
    days = 92,
    migraineDays = 18,
    migraineDaysPerMonth = 5.9,
    attacksStarted = 2,
    attackMedicationDays = 9,
    attackMedicationDaysPerMonth = 2.9,
    overuseSpans = emptyList(),
    bedRestAttacks = 1,
    averagePeak = ReportPainLevelDomainModel.Moderate,
    chronic = false
)

/** An all-day migraine on 20 October in Tashkent, then a timed one at 14:30 the next day. */
private fun report() = ReportDomainModel(
    dates = ReportDatesDomainModel(LocalDate.of(2026, 7, 26), LocalDate.of(2026, 10, 25)),
    madeOn = LocalDate.of(2026, 10, 25),
    summary = SUMMARY,
    monthRows = emptyList(),
    months = listOf(
        ReportMonthDomainModel(YearMonth.of(2026, 10), List(31) { ReportDayLevelDomainModel.Mild })
    ),
    attacks = listOf(
        attack(Instant.parse("2026-10-19T19:00:00Z"), Instant.parse("2026-10-20T18:59:00Z")),
        attack(Instant.parse("2026-10-21T09:30:00Z"), Instant.parse("2026-10-21T11:00:00Z"))
    ),
    medications = listOf(
        ReportMedicationDomainModel(
            "Ibuprofen 400 mg",
            ReportMedicationKindDomainModel.Acute,
            null,
            2,
            2,
            2,
            1
        )
    ),
    notes = listOf(ReportNoteDomainModel(LocalDate.of(2026, 10, 20), "Took ibuprofen", 0)),
    includeCredit = true,
    language = ReportLanguageDomainModel.English
)

/** Typed text in the 1995 letters (sh, ch, o' and oʻ) that no converter may touch (EC-L10N-92). */
private val TYPED = listOf("Shokolad", "Choy", "o'z", "o\u02BBz", "Shifo 200 mg")

private fun typedReport() = report().copy(
    medications = report().medications.map { it.copy(name = "Shifo 200 mg") },
    notes = listOf(
        ReportNoteDomainModel(LocalDate.of(2026, 10, 20), "o'z uyimda, o\u02BBz vaqtida", 0)
    ),
    attacks = report().attacks.map {
        it.copy(
            symptoms = listOf(ReportTagDomainModel.Typed("Choy")),
            triggers = listOf(ReportTagDomainModel.Typed("Shokolad")),
            medications = listOf("Shifo 200 mg")
        )
    }
)

private fun attack(start: Instant, end: Instant) = ReportAttackDomainModel(
    start = start,
    zone = TASHKENT,
    end = end,
    peakIntensity = 5,
    functionalImpact = 1,
    note = "Took ibuprofen",
    locations = listOf(ReportTagDomainModel.BuiltIn(ReportBuiltInTagDomainModel.LeftSide)),
    symptoms = listOf(
        ReportTagDomainModel.BuiltIn(ReportBuiltInTagDomainModel.Nausea),
        ReportTagDomainModel.Typed("Ko‘ngil aynishi")
    ),
    triggers = listOf(ReportTagDomainModel.BuiltIn(ReportBuiltInTagDomainModel.Stress)),
    medications = listOf("Ibuprofen 400 mg")
)
