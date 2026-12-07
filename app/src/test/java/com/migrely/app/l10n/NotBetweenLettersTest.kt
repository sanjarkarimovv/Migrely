package com.migrely.app.l10n

import org.junit.Assert.assertEquals
import org.junit.Test

private const val TUTUQ = '’'
private val INSIDE = setOf(TUTUQ.code)

/** Check 13's rule (EC-L10N-85): the tutuq stands only between two letters. */
class NotBetweenLettersTest {
    private fun found(text: String) = notBetweenLetters(text, INSIDE).map { it.second }

    @Test
    fun `Given the tutuq inside words then nothing is found`() {
        assertEquals(emptyList<Int>(), found("Ma${TUTUQ}lumot va san${TUTUQ}at"))
    }

    @Test
    fun `Given the tutuq first, last or as a quotation mark then each is found where it stands`() {
        assertEquals(listOf(0, 7, 9, 17), found("${TUTUQ}Ism so$TUTUQ ${TUTUQ}Migrely$TUTUQ"))
    }

    @Test
    fun `Given the tutuq by a digit or a space then it is found`() {
        assertEquals(listOf(1, 5), found("7$TUTUQ a $TUTUQ"))
    }

    @Test
    fun `Given a letter beyond the basic plane before the tutuq then the index counts its two chars`() {
        assertEquals(listOf(4), found("𝐀a $TUTUQ"))
    }

    @Test
    fun `Given a character not on the list then it is never found`() {
        assertEquals(emptyList<Pair<Int, Int>>(), notBetweenLetters("'a' ‘", INSIDE))
    }
}
