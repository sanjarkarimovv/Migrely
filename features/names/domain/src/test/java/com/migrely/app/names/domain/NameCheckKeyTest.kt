package com.migrely.app.names.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

private const val OKINA = "ʻ"
private const val DECOMPOSED_O_UMLAUT = "ö"

/** BRD EC-L10N-91, design D11: the spellings of one name that count as the same name, and those that do not. */
class NameCheckKeyTest {
    private fun uzbek(name: String) = NameCheckKey.of(name, NameRules.Uzbek)

    private fun plain(name: String) = NameCheckKey.of(name, NameRules.Plain)

    @Test
    fun `Given the Uzbek app then every spelling of "Oʻzbek choyi" is one name`() {
        val spellings = listOf(
            "O${OKINA}zbek choyi",
            "Özbek çoyi",
            "O'zbek choyi",
            "O‘zbek choyi",
            "O’zbek choyi",
            "O`zbek choyi",
            "Ozbek choyi",
            "${DECOMPOSED_O_UMLAUT.uppercase()}zbek çoyi",
            "  OZBEK CHOYI  "
        )

        assertEquals(spellings.toString(), 1, spellings.map(::uzbek).toSet().size)
    }

    @Test
    fun `Given the Uzbek app then ğ ş ç are gʻ sh ch, in either case`() {
        assertEquals(uzbek("G${OKINA}ishtli"), uzbek("ğiştli"))
        assertEquals(uzbek("SHOKOLAD"), uzbek("Şokolad"))
        assertEquals(uzbek("Choy"), uzbek("Çoy"))
    }

    @Test
    fun `Given the Uzbek app then the Turkish İ and ı are i`() {
        assertEquals(uzbek("ibuprofen"), uzbek("İbuprofen"))
        assertEquals(uzbek("ibuprofen"), uzbek("ıbuprofen"))
    }

    @Test
    fun `Given the Uzbek app then different names stay different`() {
        assertNotEquals(uzbek("Choy"), uzbek("Coy"))
        assertNotEquals(uzbek("Sut"), uzbek("Shut"))
    }

    @Test
    fun `Given German then schön and schon stay two names`() {
        assertNotEquals(plain("schön"), plain("schon"))
    }

    @Test
    fun `Given English then every apostrophe sign is one`() {
        listOf("Bob’s", "Bob${OKINA}s", "Bobʼs", "Bob`s", "Bob´s", "BOB'S").forEach {
            assertEquals(it, plain("Bob's"), plain(it))
        }
    }

    @Test
    fun `Given any language then a decomposed letter is its composed one`() {
        assertEquals(plain("Müdigkeit"), plain("Müdigkeit"))
    }

    @Test
    fun `Given the plain rules then Uzbek letters are not folded`() {
        assertNotEquals(plain("Özbek"), plain("O'zbek"))
    }
}
