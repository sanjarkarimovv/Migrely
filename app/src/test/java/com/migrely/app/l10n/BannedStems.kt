package com.migrely.app.l10n

import java.text.Normalizer
import java.util.Locale

private val APOSTROPHES = Regex("[ʻ‘’ʼ'`´]")
private const val TUTUQ = "’"
private const val NO_VALUE = "-"
private const val COLUMNS = 6

/** How a rule's pattern meets a value. */
internal enum class StemKind {
    /** A word starts with it: "kuzat" finds "kuzatadi". */
    Stem,

    /** A whole word: "davr" but not "davri". */
    Word,

    /** Anywhere, across words: "tez yordam". */
    Phrase,

    /** A regular expression over the folded value. */
    Regex,

    /** The value must hold it as a phrase, as an emergency text its number. */
    Must
}

/**
 * One line of `l10n/<lang>/banned-stems.tsv`: in the values whose keys match [keys] and none of [except], the
 * [pattern] of [kind] is a finding of [group] (BRD D312 (17), EC-L10N-98). Keys are globs over the gate's text keys:
 * "overuse_*", "settings_warning_signs_list[5]" for an array item, "your_data_restored[one]" for a plural form.
 */
internal data class StemRule(
    val group: String,
    val keys: List<String>,
    val except: List<String>,
    val kind: StemKind,
    val pattern: String,
    val source: String
) {
    // A regular expression is written folded already: lower case, the tutuq ’ for every apostrophe.
    private val folded = if (kind == StemKind.Regex) pattern else fold(pattern)
    private val regex: kotlin.text.Regex? = when (kind) {
        StemKind.Word -> Regex(
            "(?<![\\p{L}\\p{N}$TUTUQ])${Regex.escape(folded)}(?![\\p{L}\\p{N}$TUTUQ])"
        )
        StemKind.Regex -> Regex(folded)
        else -> null
    }

    fun appliesTo(key: String): Boolean =
        keys.any { globMatches(it, key) } && except.none { globMatches(it, key) }

    /** Whether [value], folded, breaks this rule. */
    fun breaks(value: String): Boolean {
        val text = fold(value)
        return when (kind) {
            StemKind.Stem -> WORD.findAll(text).any { it.value.startsWith(folded) }
            StemKind.Word, StemKind.Regex -> checkNotNull(regex).containsMatchIn(text)
            StemKind.Phrase -> folded in text
            StemKind.Must -> folded !in text
        }
    }

    companion object {
        private val WORD = Regex("[\\p{L}\\p{N}$TUTUQ]+")

        fun parse(lines: List<String>): List<StemRule> = lines
            .filter { it.isNotBlank() && !it.startsWith("#") }
            .drop(1)
            .map { line ->
                val cells = line.split('\t')
                require(cells.size == COLUMNS) {
                    "banned-stems.tsv: $COLUMNS columns expected in \"$line\""
                }
                val (group, keys, except, kind, pattern) = cells
                StemRule(
                    group = group,
                    keys = keys.split(',').map(String::trim),
                    except = except.takeUnless {
                        it == NO_VALUE
                    }?.split(',')?.map(String::trim).orEmpty(),
                    kind = StemKind.valueOf(kind.replaceFirstChar { it.titlecase(Locale.ROOT) }),
                    pattern = pattern,
                    source = cells.last()
                )
            }
    }
}

/** NFC, every apostrophe sign as the tutuq ’, lower case: the forms a translator or a font may give one word. */
internal fun fold(text: String): String = Normalizer.normalize(
    text,
    Normalizer.Form.NFC
).replace(APOSTROPHES, TUTUQ).lowercase(Locale.ROOT)

private fun globMatches(glob: String, key: String): Boolean =
    Regex(glob.split('*').joinToString(".*") { Regex.escape(it) }).matches(key)
