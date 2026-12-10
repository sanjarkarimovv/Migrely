package com.migrely.app.l10n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** How a line of `banned-stems.tsv` meets a value (check 14 of [LocalizationCompletenessTest]). */
class BannedStemsTest {
    private fun rule(kind: StemKind, pattern: String, keys: String = "*", except: String = "-") =
        StemRule.parse(
            listOf(
                "group\tkeys\texcept\tkind\tpattern\tsource",
                "g\t$keys\t$except\t$kind\t$pattern\ts"
            )
        )
            .single()

    @Test
    fun `A stem starts a word, in any case and any apostrophe sign`() {
        val stem = rule(StemKind.Stem, "me’yor")

        assertTrue(stem.breaks("Bu MEʻYORDAN oşmaydi"))
        assertTrue(stem.breaks("me'yor"))
        assertFalse(stem.breaks("ame’yor"))
    }

    @Test
    fun `A stem in NFD is found as in NFC`() {
        assertTrue(rule(StemKind.Stem, "köp").breaks("köpinça"))
    }

    @Test
    fun `A word is whole, a phrase anywhere`() {
        assertTrue(rule(StemKind.Word, "davr").breaks("Bu davr."))
        assertFalse(rule(StemKind.Word, "davr").breaks("hayz davri"))
        assertTrue(rule(StemKind.Phrase, "tez yordam").breaks("Tez yordam çaqiring"))
    }

    @Test
    fun `A must breaks when the phrase is missing`() {
        assertFalse(
            rule(StemKind.Must, "tez yordam raqam").breaks("tez yordam raqamiga qönğiroq qiling")
        )
        assertTrue(rule(StemKind.Must, "tez yordam raqam").breaks("103 ga qönğiroq qiling"))
    }

    @Test
    fun `A regex is matched over the folded value`() {
        val regex = rule(StemKind.Regex, "(?<![\\p{L}’])foyda(?!lan)")

        assertTrue(regex.breaks("Foydasi bor"))
        assertFalse(regex.breaks("Kundalikdan foydalaning"))
    }

    @Test
    fun `Keys are globs, array items and exceptions included`() {
        val scoped =
            rule(StemKind.Phrase, "x", keys = "overuse_*,list[5]", except = "overuse_title")

        assertEquals(
            listOf(true, true, false, false),
            listOf("overuse_body", "list[5]", "overuse_title", "list[50]").map(scoped::appliesTo)
        )
    }
}
