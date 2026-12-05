package com.migrely.app.l10n

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Test
import org.w3c.dom.Element

private const val RES = "features/report/ui/src/main/res"
private const val ICHD_SPANS = "pdf_ichd_spans"

/** The neutral "threshold" word, allowed only where the PDF names the ICHD-3 8.2 rule (medical rule 5). */
private val THRESHOLD = listOf("Schwelle", "umbral", "limiar", "seuil")

/**
 * Words the PDF never uses in any language (BRD D309 (6), medical rules 2, 4, 5, 8): no "chronic", no limit or
 * relief word, no "medical report", and Spanish never calls a span of dates "período".
 */
private val BANNED = listOf(
    "crónic", "crônic", "chroniq", "chronisch",
    "límite", "limite", "Grenzwert",
    "alivio", "alívio", "soulagement", "Linderung",
    "informe médico", "relatório médico", "rapport médical",
    "período", "periodo"
)

/**
 * The PDF's own words, read from the resources in every language, keep the medical reviewer's rules: the threshold
 * word only in [ICHD_SPANS], and none of [BANNED] anywhere. Portuguese "período" is allowed: only Spanish bans it.
 */
class ReportPdfWordsTest {
    private val root: File = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "settings.gradle.kts").isFile }

    /** Every `pdf_` string and plural item of a language folder, by key. */
    private fun pdfTexts(folder: String): List<Pair<String, String>> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File(root, "$RES/$folder/strings.xml"))
        val strings = document.getElementsByTagName("string").elements()
            .map { it.getAttribute("name") to it.textContent }
        val plurals = document.getElementsByTagName("plurals").elements()
            .flatMap { plural ->
                plural.getElementsByTagName("item").elements()
                    .map { plural.getAttribute("name") to it.textContent }
            }
        return (strings + plurals).filter { it.first.startsWith("pdf_") }
    }

    private fun org.w3c.dom.NodeList.elements(): List<Element> = List(length) {
        item(it) as Element
    }

    private val folders = listOf("values", "values-de", "values-es", "values-pt", "values-fr")

    @Test
    fun `The threshold word appears only in the ICHD-3 row`() {
        val misplaced = folders.flatMap { folder ->
            pdfTexts(folder).filter { (key, value) ->
                key != ICHD_SPANS && THRESHOLD.any { value.contains(it, ignoreCase = true) }
            }.map { "$folder ${it.first}: ${it.second}" }
        }

        assertEquals(emptyList<String>(), misplaced)
    }

    @Test
    fun `No banned word in any PDF text of any language`() {
        val found = folders.flatMap { folder ->
            pdfTexts(folder).flatMap { (key, value) ->
                BANNED.filter { word ->
                    value.contains(word, ignoreCase = true) &&
                        !(folder == "values-pt" && word == "período")
                }.map { "$folder $key: $it" }
            }
        }

        assertEquals(emptyList<String>(), found)
    }

    @Test
    fun `The ICHD-3 row names its threshold in each translated language`() {
        val rows = folders.drop(1).associateWith { folder ->
            pdfTexts(folder).toMap().getValue(ICHD_SPANS)
        }

        assertEquals(
            folders.drop(1).zip(THRESHOLD).toMap(),
            rows.mapValues { (_, value) ->
                THRESHOLD.single { value.contains(it, ignoreCase = true) }
            }
        )
    }
}
