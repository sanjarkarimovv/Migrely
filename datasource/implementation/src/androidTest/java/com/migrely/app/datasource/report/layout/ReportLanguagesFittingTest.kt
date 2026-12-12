package com.migrely.app.datasource.report.layout

import android.icu.text.DateIntervalFormat
import android.icu.util.DateInterval
import android.icu.util.TimeZone
import android.text.StaticLayout
import android.text.format.DateFormat
import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.migrely.app.datasource.report.model.ReportBlockDataModel
import com.migrely.app.datasource.report.model.ReportColumnDataModel
import com.migrely.app.datasource.report.model.ReportDocumentDataModel
import com.migrely.app.datasource.report.model.ReportPaperDataModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** A table column of the PDF: its header, its weight as the report mapper gives it, and its fixed cell texts. */
private data class Column(val title: String, val weight: Float, val cells: List<String>)

private data class Language(
    val tag: String,
    val credit: String,
    val period: String,
    val days: String,
    val tables: List<List<Column>>
)

/**
 * Each language's `pdf_` texts as the resources hold them (`features/report/ui`, generated from the passed ux table and
 * checked against it by `gen_strings.py check`); the column weights are `ReportDocumentMapper`'s. This module cannot
 * read the ui module's resources, so they are copied here; a changed translation is copied again with the table.
 */
private val LANGUAGES = listOf(
    Language(
        tag = "en-US",
        credit =
        "Made with Migrely, a personal migraine diary app. Not a medical " +
            "device. migrely.health",
        period = "%1\$s to %2\$s (%3\$s). Made with Migrely on %4\$s.",
        days = "366 days",
        tables = listOf(
            listOf(
                Column("Start", 1.5f, listOf()),
                Column("Duration", 1.0f, listOf("All day", "In progress")),
                Column("Peak", 1.2f, listOf("Moderate", "Not logged")),
                Column(
                    "Impact",
                    1.0f,
                    listOf("No impact", "Less active", "Had to stop", "Bed rest")
                ),
                Column("Where it hurts", 1.3f, listOf()),
                Column("Symptoms", 1.4f, listOf()),
                Column("Triggers", 1.4f, listOf()),
                Column("Medications", 1.4f, listOf())
            ),
            listOf(
                Column("Medication", 2.0f, listOf()),
                Column(
                    "Type",
                    1.6f,
                    listOf(
                        "Preventive",
                        "Simple painkiller",
                        "Triptan",
                        "Combination or other",
                        "For attacks, type not sure"
                    )
                ),
                Column("Intakes", 0.8f, listOf()),
                Column("Days used", 0.8f, listOf()),
                Column("Helped a lot or completely", 1.6f, listOf("Not asked"))
            )
        )
    ),
    Language(
        tag = "de-DE",
        credit =
        "Erstellt mit Migrely, einer persönlichen Migränetagebuch-App. Kein " +
            "Medizinprodukt. migrely.health",
        period = "%1\$s bis %2\$s (%3\$s). Erstellt mit Migrely am %4\$s.",
        days = "366 Tage",
        tables = listOf(
            listOf(
                Column("Beginn", 1.5f, listOf()),
                Column("Dauer", 1.0f, listOf("Ganzer Tag", "Läuft noch")),
                Column("Stärkster Schmerz", 1.2f, listOf("Mäßig", "Nicht notiert")),
                Column(
                    "Auswirkung",
                    1.0f,
                    listOf("Keine Einschränkung", "Weniger aktiv", "Musste aufhören", "Bettruhe")
                ),
                Column("Wo es wehtut", 1.3f, listOf()),
                Column("Symptome", 1.4f, listOf()),
                Column("Auslöser", 1.4f, listOf()),
                Column("Medikamente", 1.4f, listOf())
            ),
            listOf(
                Column("Medikament", 2.0f, listOf()),
                Column(
                    "Typ",
                    1.6f,
                    listOf(
                        "Vorbeugend",
                        "Einfaches Schmerzmittel",
                        "Triptan",
                        "Kombipräparat oder anderes",
                        "Bei Attacken, Typ: nicht sicher"
                    )
                ),
                Column("Einnahmen", 0.8f, listOf()),
                Column("Tage mit Einnahme", 0.8f, listOf()),
                Column("Deutlich oder vollständig geholfen", 1.6f, listOf("Nicht gefragt"))
            )
        )
    ),
    Language(
        tag = "es-ES",
        credit =
        "Hecho con Migrely, una app personal de diario de migraña. No es un " +
            "dispositivo médico (producto sanitario). migrely.health",
        period = "Del %1\$s al %2\$s (%3\$s). Hecho con Migrely el %4\$s.",
        days = "366 días",
        tables = listOf(
            listOf(
                Column("Inicio", 1.5f, listOf()),
                Column("Duración", 1.0f, listOf("Todo el día", "En curso")),
                Column("Dolor máximo", 1.2f, listOf("Moderado", "Sin anotar")),
                Column(
                    "Impacto",
                    1.0f,
                    listOf("Sin impacto", "Menos actividad", "Tuve que parar", "Reposo en cama")
                ),
                Column("Dónde duele", 1.3f, listOf()),
                Column("Síntomas", 1.4f, listOf()),
                Column("Desencadenantes", 1.4f, listOf()),
                Column("Medicamentos", 1.4f, listOf())
            ),
            listOf(
                Column("Medicamento", 2.0f, listOf()),
                Column(
                    "Tipo",
                    1.6f,
                    listOf(
                        "Preventivo",
                        "Analgésico simple",
                        "Triptán",
                        "Combinación u otro",
                        "Para una crisis, tipo: no lo sé"
                    )
                ),
                Column("Tomas", 0.8f, listOf()),
                Column("Días de uso", 0.8f, listOf()),
                Column("Ayudó mucho o por completo", 1.6f, listOf("No se preguntó"))
            )
        )
    ),
    Language(
        tag = "pt-BR",
        credit =
        "Feito com o Migrely, um app pessoal de diário de enxaqueca. Não é um " +
            "dispositivo médico. migrely.health",
        period = "De %1\$s a %2\$s (%3\$s). Feito com o Migrely em %4\$s.",
        days = "366 dias",
        tables = listOf(
            listOf(
                Column("Começo", 1.5f, listOf()),
                Column("Duração", 1.0f, listOf("O dia todo", "Em andamento")),
                Column("Dor máxima", 1.2f, listOf("Moderada", "Sem anotação")),
                Column(
                    "Impacto",
                    1.0f,
                    listOf("Sem impacto", "Menos atividade", "Tive que parar", "Repouso na cama")
                ),
                Column("Onde dói", 1.3f, listOf()),
                Column("Sintomas", 1.4f, listOf()),
                Column("Gatilhos", 1.4f, listOf()),
                Column("Medicamentos", 1.4f, listOf())
            ),
            listOf(
                Column("Medicamento", 2.0f, listOf()),
                Column(
                    "Tipo",
                    1.6f,
                    listOf(
                        "Preventivo",
                        "Analgésico simples",
                        "Triptana",
                        "Combinação ou outro",
                        "Para uma crise, tipo: não sei"
                    )
                ),
                Column("Tomadas", 0.8f, listOf()),
                Column("Dias de uso", 0.8f, listOf()),
                Column("Ajudou muito ou totalmente", 1.6f, listOf("Não perguntado"))
            )
        )
    ),
    Language(
        tag = "fr-FR",
        credit =
        "Réalisé avec Migrely, une application personnelle de journal de " +
            "migraine. Ce n’est pas un dispositif médical. migrely.health",
        period = "Du %1\$s au %2\$s (%3\$s). Réalisé avec Migrely le %4\$s.",
        days = "366 jours",
        tables = listOf(
            listOf(
                Column("Début", 1.5f, listOf()),
                Column("Durée", 1.0f, listOf("Toute la journée", "En cours")),
                Column("Douleur maximale", 1.2f, listOf("Modérée", "Non notée")),
                Column(
                    "Impact",
                    1.0f,
                    listOf("Aucun impact", "Activité réduite", "J’ai dû arrêter", "Repos au lit")
                ),
                Column("Localisation", 1.3f, listOf()),
                Column("Symptômes", 1.4f, listOf()),
                Column("Déclencheurs", 1.4f, listOf()),
                Column("Médicaments", 1.4f, listOf())
            ),
            listOf(
                Column("Médicament", 2.0f, listOf()),
                Column(
                    "Catégorie",
                    1.6f,
                    listOf(
                        "Préventif",
                        "Antalgique simple",
                        "Triptan",
                        "Combiné ou autre",
                        "Pour une crise, catégorie\u00A0: je ne sais pas"
                    )
                ),
                Column("Prises", 0.8f, listOf()),
                Column("Jours de prise", 0.8f, listOf()),
                Column("A beaucoup ou totalement aidé", 1.6f, listOf("Non demandé"))
            )
        )
    )
)

/** A month table's fixed words in one language (D315, ux §2): its headers and "Nothing logged". */
private data class MonthTable(val tag: String, val headers: List<String>, val nothingLogged: String)

/** ux M1's weights, as `ReportDocumentMapper` gives them: Month, Days in this report, Migraine days, medication days. */
private val MONTH_WEIGHTS = listOf(1.2f, 1f, 1f, 1.4f)

/** The month table's `pdf_` texts in the six languages, copied from the resources as [LANGUAGES] are. */
private val MONTH_TABLES = listOf(
    MonthTable(
        "en-US",
        listOf("Month", "Days in this report", "Migraine days", "Days with attack medication"),
        "Nothing logged"
    ),
    MonthTable(
        "de-DE",
        listOf("Monat", "Tage in diesem Bericht", "Migränetage", "Tage mit Akutmedikation"),
        "Nichts notiert"
    ),
    MonthTable(
        "es-ES",
        listOf(
            "Mes",
            "Días en este informe",
            "Días con migraña",
            "Días con medicación para las crisis"
        ),
        "Nada anotado"
    ),
    MonthTable(
        "pt-BR",
        listOf(
            "Mês",
            "Dias neste relatório",
            "Dias com enxaqueca",
            "Dias com medicamento para crise"
        ),
        "Nada anotado"
    ),
    MonthTable(
        "fr-FR",
        listOf(
            "Mois",
            "Jours dans ce rapport",
            "Jours de migraine",
            "Jours avec traitement de crise"
        ),
        "Rien de noté"
    ),
    MonthTable(
        "uz-UZ",
        listOf("Oy", "Hisobotdagi kunlar", "Migrenli kunlar", "Xuruj dorisi qabul qilingan kunlar"),
        "Heç narsa yozilmagan"
    )
)

/**
 * ICU's interval of two dates in UTC, month in full, as the app's `ReportModule` asks for it. With [noBreak], the step
 * `ReportDateTimeFormatter.formatMonthPart` takes after it: spaces and thin spaces no-break, hyphens non-breaking. The
 * Uzbek month names ICU gives need no letter change (ux M2), so the converter is left out here.
 */
private fun monthPart(
    from: LocalDate,
    to: LocalDate,
    locale: Locale,
    noBreak: Boolean = true
): String {
    val millis = { date: LocalDate -> date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli() }
    val text = DateIntervalFormat.getInstance("yMMMMd", locale)
        .apply { timeZone = TimeZone.GMT_ZONE }
        .format(DateInterval(millis(from), millis(to)))
    return if (noBreak) {
        text.replace(' ', '\u00A0').replace('\u2009', '\u00A0').replace('-', '\u2011')
    } else {
        text
    }
}

/**
 * The PDF fits in each of its 5 languages (BRD D309 (4), design D4, task 2.4), drawn with the device's own font: the
 * credit line and the first page's "Made with Migrely on <date>." each on one line (legal condition 3), and no word of
 * a column's header or fixed cell broken inside, on A4 and Letter.
 */
@RunWith(AndroidJUnit4::class)
class ReportLanguagesFittingTest {
    private fun layout(paper: ReportPaperDataModel) = ReportPageLayout(
        ReportDocumentDataModel(
            fileName = "migrely-report.pdf",
            paper = paper,
            footer = "",
            pageLabel = "%1\$d / %2\$d",
            maxPages = 1,
            credit = null,
            blocks = emptyList()
        )
    )

    /** The widest date of [locale]'s medium form in 2026, on the 28th of each month. */
    private fun widestDate(locale: Locale, layout: ReportPageLayout): String {
        val formatter = DateTimeFormatter.ofPattern(
            DateFormat.getBestDateTimePattern(locale, "yMMMd"),
            locale
        )
        return (1..12).map { formatter.format(LocalDate.of(2026, it, 28)) }
            .maxBy { layout.paragraphLayout(it).getLineWidth(0) }
    }

    @Test
    fun givenEachLanguage_thenTheCreditIsOneLineWithNoEllipsis() {
        val failures = LANGUAGES.flatMap { language ->
            ReportPaperDataModel.entries.mapNotNull { paper ->
                val credit = layout(paper).creditLayout(language.credit)
                "${language.tag} $paper: ${credit.lineCount} lines"
                    .takeIf { credit.lineCount != 1 || credit.getEllipsisCount(0) != 0 }
            }
        }

        assertEquals(emptyList<String>(), failures)
    }

    @Test
    fun givenEachLanguage_thenMadeWithMigrelyOnItsDateIsOneLine() {
        val failures = LANGUAGES.flatMap { language ->
            val locale = Locale.forLanguageTag(language.tag)
            ReportPaperDataModel.entries.mapNotNull { paper ->
                val layout = layout(paper)
                val date = widestDate(locale, layout)
                val text = String.format(locale, language.period, date, date, language.days, date)
                val madeWith = text.substringAfter("). ")
                val lines = layout.paragraphLayout(text)
                val first = lines.getLineForOffset(text.length - madeWith.length)
                "${language.tag} $paper: \"$madeWith\" breaks"
                    .takeIf {
                        first != lines.getLineForOffset(text.length - 1) ||
                            lines.getEllipsisCount(first) != 0
                    }
            }
        }

        assertEquals(emptyList<String>(), failures)
    }

    @Test
    fun givenEachLanguage_thenNoHeaderOrFixedCellBreaksInsideAWord() {
        val failures = LANGUAGES.flatMap { language ->
            ReportPaperDataModel.entries.flatMap { paper ->
                language.tables.flatMap { columns ->
                    val rows = (0 until columns.maxOf { it.cells.size }).map { row ->
                        columns.map { it.cells.getOrElse(row) { "" } }
                    }
                    val table = ReportBlockDataModel.Table(
                        columns = columns.map { ReportColumnDataModel(it.title, it.weight) },
                        rows = rows
                    )
                    layout(paper).tableLayouts(table).flatten().filter { it.breaksInsideAWord() }
                        .map { "${language.tag} $paper: \"${it.text}\"" }
                }
            }
        }

        assertEquals(emptyList<String>(), failures)
    }

    /** Every English word fits its share, so English columns keep their weights, as before 1.7.0. */
    @Test
    fun givenEnglish_thenEachColumnKeepsItsWeightedWidth() {
        val english = LANGUAGES.first()
        ReportPaperDataModel.entries.forEach { paper ->
            english.tables.forEach { columns ->
                val table = ReportBlockDataModel.Table(
                    columns = columns.map { ReportColumnDataModel(it.title, it.weight) },
                    rows = emptyList()
                )
                val total = columns.sumOf { it.weight.toDouble() }.toFloat()
                val shares = columns.map { ((paper.width - 80) * it.weight / total - 6).toInt() }

                assertEquals(
                    "$paper",
                    shares,
                    layout(paper).tableLayouts(table).single().map {
                        it.width
                    }
                )
            }
        }
    }

    /** A word wider than a quarter of the page, as a pasted link, is cut as before and takes no more. */
    @Test
    fun givenAPastedLinkInANote_thenItsColumnTakesAtMostAQuarter() {
        val link = "https://example.org/" + "a".repeat(200)
        val table = ReportBlockDataModel.Table(
            columns = listOf(
                ReportColumnDataModel("Date", 1f),
                ReportColumnDataModel("Date", 1f),
                ReportColumnDataModel("Date", 1f),
                ReportColumnDataModel("Date", 1f),
                ReportColumnDataModel("Note", 1f)
            ),
            rows = listOf(listOf("", "", "", "", link))
        )
        val paper = ReportPaperDataModel.A4

        val widths = layout(paper).tableLayouts(table).first().map { it.width }

        // The cap: a quarter of the content width, padding included; the others share the rest.
        assertEquals(((paper.width - 80) * 0.25f).toInt(), widths.last())
        assertEquals(
            List(4) {
                (((paper.width - 80) * 0.75f - 6) / 4 - 6).toInt()
            },
            widths.dropLast(1)
        )
    }

    /**
     * Long typed words give way first (code review M1): a German A4 row with an unknown-zone label,
     * a long typed symptom and trigger still keeps every header word and "Keine Einschränkung" whole.
     */
    @Test
    fun givenLongTypedWords_thenHeadersAndFixedWordsStayWhole() {
        val columns = LANGUAGES.single { it.tag == "de-DE" }.tables.first()
        val typed = columns.indices.map { column ->
            when (column) {
                0 -> "27. Nov. 2026, 12:27 (America/Argentina/ComodRivadavia, in UTC angezeigt)"
                3 -> "Keine Einschränkung"
                5 -> "Nackenverspannungskopfschmerz"
                6 -> "Menstruationsbeschwerden"
                else -> ""
            }
        }
        val table = ReportBlockDataModel.Table(
            columns = columns.map { ReportColumnDataModel(it.title, it.weight) },
            rows = listOf(typed)
        )

        val (headers, row) = layout(ReportPaperDataModel.A4).tableLayouts(table)

        assertEquals(
            emptyList<String>(),
            headers.filter {
                it.breaksInsideAWord()
            }.map { "${it.text}" }
        )
        assertEquals(false, row[3].breaksInsideAWord())
    }

    /**
     * The month table (D315, EC-REP-32, EC-REP-38, ux M1, M2): every cell on one line in the six languages on A4 and
     * Letter: each whole month of 2026 as the calendar titles it, each month's range 12 to 28 and 1 to 11, one day,
     * "Nothing logged" and a count; no header breaks inside a word. The header line counts are logged (ux expects 1).
     */
    @Test
    fun givenEachLanguage_thenEveryMonthTableCellIsOneLine_andNoHeaderBreaksInsideAWord() {
        val failures = MONTH_TABLES.flatMap { language ->
            val locale = Locale.forLanguageTag(language.tag)
            val title = DateTimeFormatter.ofPattern(
                DateFormat.getBestDateTimePattern(locale, "yMMMM"),
                locale
            )
            val months = (1..12).map { YearMonth.of(2026, it) }
            val monthCells =
                months.map { title.format(it).replaceFirstChar { c -> c.titlecase(locale) } } +
                    months.flatMap {
                        listOf(
                            monthPart(it.atDay(12), it.atDay(28), locale),
                            monthPart(it.atDay(1), it.atDay(11), locale),
                            monthPart(it.atDay(1), it.atDay(1), locale)
                        )
                    }
            val rows = monthCells.map {
                listOf(it, "31", language.nothingLogged, language.nothingLogged)
            }
            val table = ReportBlockDataModel.Table(
                columns = language.headers.zip(MONTH_WEIGHTS) { title, weight ->
                    ReportColumnDataModel(title, weight)
                },
                rows = rows
            )
            ReportPaperDataModel.entries.flatMap { paper ->
                val (headers, cells) = layout(paper).tableLayouts(table).let {
                    it.first() to
                        it.drop(1).flatten()
                }
                Log.i(
                    "T103",
                    "${language.tag} $paper header lines ${headers.map { it.lineCount }}, " +
                        "widths ${headers.map { it.width }}, first range \"${rows[12].first()}\""
                )
                headers.filter {
                    it.breaksInsideAWord()
                }.map { "${language.tag} $paper header \"${it.text}\"" } +
                    cells.filter { it.lineCount != 1 || it.breaksInsideAWord() }
                        .map { "${language.tag} $paper cell \"${it.text}\" ${it.lineCount} lines" }
            }
        }

        assertEquals(emptyList<String>(), failures)
    }

    /**
     * The no-break step is what keeps a range whole where its column is narrow (ux M2): the Uzbek range ICU gives
     * breaks after its hyphen, the same range made no-break stays one line (the check's negative control).
     */
    @Test
    fun givenANarrowMonthColumn_thenOnlyTheNoBreakRangeStaysWhole() {
        val uzbek = Locale.forLanguageTag("uz-UZ")
        val from = LocalDate.of(2026, 9, 12)
        val to = LocalDate.of(2026, 9, 30)
        fun layoutOf(range: String) = layout(ReportPaperDataModel.A4).tableLayouts(
            ReportBlockDataModel.Table(
                columns = listOf(ReportColumnDataModel("Oy", 0.3f), ReportColumnDataModel("", 6f)),
                rows = listOf(listOf(range, ""))
            )
        )[1][0]

        val raw = layoutOf(monthPart(from, to, uzbek, noBreak = false))
        val noBreak = layoutOf(monthPart(from, to, uzbek))

        assertEquals("\"${raw.text}\" breaks", true, raw.lineCount > 1)
        assertEquals("\"${noBreak.text}\"", 1, noBreak.lineCount)
    }

    /** A line that starts after neither a space nor a hyphen, or text cut by an ellipsis. */
    private fun StaticLayout.breaksInsideAWord(): Boolean = (0 until lineCount).any { line ->
        val start = getLineStart(line)
        getEllipsisCount(line) != 0 ||
            (line > 0 && !text[start - 1].isWhitespace() && text[start - 1] != '-')
    }
}
