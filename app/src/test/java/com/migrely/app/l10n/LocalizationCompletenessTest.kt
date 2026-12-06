package com.migrely.app.l10n

import com.migrely.app.locale.APP_LANGUAGES
import java.io.File
import java.text.Normalizer
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element

private const val ENGLISH = "en"
private const val FRENCH = "fr"
private const val LONGEST_UNLISTED_WORD = 16
private val PLACEHOLDER = Regex("""%(\d+\$)?[-#+ 0,(]*\d*(\.\d+)?[a-zA-Z%]""")

// A word Android cannot break counts whole: letters joined by a hyphen (Android does not break at a written hyphen,
// ux R16, R18), a non-breaking hyphen (U+2011) or a no-break space (cr-de round 2).
private val WORD = Regex("""\p{L}+([-\u2011\u00A0]\p{L}+)*""")
private val LANGUAGE_FOLDER = Regex("""values-([a-z]{2,3})(-r[A-Z]{2})?""")
private val SKIPPED_FOLDERS = setOf("build", ".git", ".gradle", "node_modules", "website")
private val MAIN_RES = "src${File.separator}main${File.separator}res"
private val INVISIBLE_BREAKS = Regex("[\u00AD\u200B\u200C\u200D\u2060\uFEFF]")
private val ESCAPE = Regex("""\\(u[0-9a-fA-F]{4}|.)""")
private val UNESCAPED_QUOTE = Regex("""(?<!\\)"""")
private const val UNICODE_ESCAPE_LENGTH = 5
private const val HEX = 16
private val WALK_DATE = Regex("""\tseen \d{4}-\d{2}-\d{2}""")
private const val NOT_SEEN = "not yet seen"

// A number and its unit on one line (check 7): the units every language writes, and German's own.
private const val UNITS = """min\b|h\b|%%|mg\b"""
private val LANGUAGE_UNITS = mapOf("de" to """Min\.|Std\.|Tg\.|€""")

// Spaces and hyphens the brand fonts lack (check 8, design D5): Figtree has none of them, Fraunces only U+2010.
private val MISSING_GLYPHS = Regex("[\u202F\u2011\u2010\u2009\u2007]")

// French punctuation (check 9): a no-break space right before ? ! : ; » % and right after «, so a plain space and no
// space at all both fail ("Pourquoi ?" with a plain space, "Pourquoi?", "«texte»"). "?!" counts as one mark. A time
// ("20:00") and a URL are not punctuation and are taken out first.
private val FRENCH_MISSING_NO_BREAK_SPACE =
    Regex("""(?<![\u00A0?!])[?!]|(?<!\u00A0)[:;»%]|«(?!\u00A0)""")
private val FRENCH_NOT_PUNCTUATION = Regex("""\d:\d|\b[a-z][a-z0-9+.-]*://[^\s\u00A0]+""")

// Languages whose plural rules have "many" (CLDR): its value is the "other" text, byte for byte (check 10, D304 (8)).
private val LANGUAGES_WITH_MANY = setOf("es", "pt", FRENCH)
private val REQUIRED_QUANTITIES = setOf("one", "many", "other")

/**
 * No untranslated text passes the gate (BRD D195 (9), D304, EC-L10N-12, EC-L10N-13, EC-L10N-35; design D6 of the
 * German change and of add-es-pt-fr-localization). Android Lint checks strings inside a module that has a translation;
 * this test also sees a module with none, placeholders of every kind, copied English and long words. Each check runs
 * once per language in [APP_LANGUAGES] besides English, and every message names the language:
 * 1. every module's `values/strings.xml` has a `values-<lang>/strings.xml`;
 * 2. the names of strings, plurals and arrays match, after dropping `translatable="false"`;
 * 3. placeholders match as a multiset (a plural's `one` may drop the number), arrays have as many items;
 * 4. a value equal to English fails unless it is on the language's reviewed list `l10n/<lang>/same-as-english.txt`;
 * 5. a word over 16 characters, counted as [wordsOver] does, fails unless it is on `l10n/<lang>/long-words.txt` with
 *    its screen and the date of the walk where it was seen whole ("word<TAB>screen<TAB>seen YYYY-MM-DD");
 * 6. `res/xml/locales_config.xml`, [APP_LANGUAGES] and the translated folders name the same languages;
 * 7. no soft hyphen or zero-width character, and a number keeps its unit on its line (a no-break space);
 * 8. no U+202F, U+2011, U+2010, U+2009 or U+2007 in any value of any language, English included: the brand fonts lack
 *    them;
 * 9. French only: a no-break space right before "?", "!", ":", ";", "»" and "%" and right after "«" (a plain space
 *    and a missing space both fail; times like "20:00" and URLs are not punctuation), and the apostrophe ’ (U+2019),
 *    never the ASCII one;
 * 10. Spanish, Portuguese and French plurals have "one", "many" and "other", and "many" is "other" byte for byte.
 *
 * Values are read as aapt2 compiles them: Android's escapes (`\uXXXX`, `\n`, `\'`, `\"`, `\@`, `\?`) are decoded and
 * unescaped double quotes dropped, so an escaped soft hyphen is seen like a typed one.
 */
class LocalizationCompletenessTest {
    private val root: File = generateSequence(File("").absoluteFile) { it.parentFile }
        .first { File(it, "settings.gradle.kts").isFile }

    private val englishFiles: List<File> = root.walkTopDown()
        .onEnter { it.name !in SKIPPED_FOLDERS }
        .filter { it.path.endsWith("$MAIN_RES${File.separator}values${File.separator}strings.xml") }
        .sortedBy { it.path }
        .toList()

    private val translatedLanguages = (APP_LANGUAGES - ENGLISH).sorted()

    private val sameAsEnglish: Map<String, Set<String>> =
        translatedLanguages.associateWith { language ->
            listFile(language, "same-as-english.txt").map { it.substringBefore('\t') }.toSet()
        }

    private val longWords: Map<String, Map<String, String>> =
        translatedLanguages.associateWith { language ->
            listFile(language, "long-words.txt")
                .associate { it.substringBefore('\t') to it.substringAfter('\t', "") }
        }

    @Test
    fun `Every module with English strings has a file for each other language`() {
        assertTrue("No English strings found under $root", englishFiles.size >= 12)
        val missing = translatedLanguages.flatMap { language ->
            englishFiles.map { translation(it, language) }.filterNot(File::isFile)
                .map { "[$language] missing ${it.relativeTo(root)}" }
        }
        assertNoProblems(missing)
    }

    @Test
    fun `Every translation has the same names, placeholders and items as English`() {
        assertNoProblems(
            translations().flatMap { translation ->
                namesProblems(translation) + placeholderProblems(translation)
            }
        )
    }

    @Test
    fun `No translated value is a copy of English unless reviewed`() {
        assertNoProblems(
            translations().flatMap { translation ->
                val sources = translation.english.texts()
                val reviewed = sameAsEnglish.getValue(translation.language)
                translation.translated.texts()
                    .filter { (key, value) -> isUnreviewedCopy(value, sources[key], reviewed) }
                    .map { (key, value) -> "${translation.label}: $key copies English \"$value\"" }
            }
        )
    }

    @Test
    fun `No word over 16 letters unless seen in place`() {
        val unlisted = translations().flatMap { translation ->
            val listed = longWords.getValue(translation.language)
            translation.translated.texts().flatMap { (key, value) ->
                wordsOver(LONGEST_UNLISTED_WORD, value)
                    .filter { it !in listed }
                    .map { "${translation.label}: $key has \"$it\" (${it.length} letters)" }
            }
        }
        val unseen = longWords.flatMap { (language, words) ->
            words.filterValues { !WALK_DATE.containsMatchIn(it) || NOT_SEEN in it }.keys.map {
                "[$language] l10n/$language/long-words.txt: \"$it\" has no walk date " +
                    "(seen YYYY-MM-DD)"
            }
        }
        assertNoProblems(unlisted + unseen)
    }

    @Test
    fun `The system's app language list matches the translations`() {
        val config = parse(File(root, "app/src/main/res/xml/locales_config.xml"))
        val configured = config.getElementsByTagName("locale").let { nodes ->
            (0 until nodes.length).map { (nodes.item(it) as Element).getAttribute("android:name") }
        }.toSet()
        val folders = englishFiles.flatMap { english ->
            resFolder(english).listFiles().orEmpty()
                .filter { File(it, "strings.xml").isFile }
                .mapNotNull { LANGUAGE_FOLDER.matchEntire(it.name)?.groupValues?.get(1) }
        }.toSet() + ENGLISH

        assertEquals("locales_config.xml against APP_LANGUAGES", APP_LANGUAGES, configured)
        assertEquals("values-<lang> folders against APP_LANGUAGES", APP_LANGUAGES, folders)
    }

    /** The bundle keeps exactly these languages, unsplit, so a language picked in the app is installed (D310 (4)). */
    @Test
    fun `The bundle keeps the app's languages, and every install gets all of them`() {
        val build = File(root, "app/build.gradle.kts").readText()
        val filters = Regex("""localeFilters \+= listOf\(([^)]*)\)""").find(build)
            ?.groupValues?.get(1)
            ?.split(",")
            ?.map { it.trim().removeSurrounding("\"") }
            ?.toSet()

        assertEquals("localeFilters against APP_LANGUAGES", APP_LANGUAGES, filters)
        assertTrue(
            "the bundle's language split is off",
            Regex("""language \{\s*enableSplit = false\s*}""").containsMatchIn(build)
        )
    }

    @Test
    fun `No invisible break and no number apart from its unit`() {
        assertNoProblems(
            translations().flatMap { translation ->
                val units = listOfNotNull(UNITS, LANGUAGE_UNITS[translation.language])
                    .joinToString("|")
                val apart = Regex("""(\d|%(\d+\$)?d) ($units)""")
                translation.translated.texts().flatMap { (key, value) ->
                    listOfNotNull(
                        "${translation.label}: $key has a soft hyphen or zero-width character"
                            .takeIf { INVISIBLE_BREAKS.containsMatchIn(value) },
                        "${translation.label}: $key needs a no-break space before its unit"
                            .takeIf { apart.containsMatchIn(value) }
                    )
                }
            }
        )
    }

    @Test
    fun `No space or hyphen the brand fonts lack, in any language`() {
        val english = englishFiles.map { Strings.of(it, root) }
            .map { "[$ENGLISH] ${it.label}" to it }
        val translated = translations().map { it.label to it.translated }
        assertNoProblems(
            (english + translated).flatMap { (label, strings) ->
                // The untranslatable entries too: licence names and the share text reach the screen.
                (strings.texts() + strings.untranslatableTexts)
                    .filterValues(MISSING_GLYPHS::containsMatchIn).map { (key, value) ->
                        val found = MISSING_GLYPHS.findAll(value)
                            .joinToString { "U+%04X".format(it.value.single().code) }
                        "$label: $key has $found, which the brand fonts lack"
                    }
            }
        )
    }

    @Test
    fun `French punctuation keeps a no-break space and the typographic apostrophe`() {
        assertNoProblems(
            translations().filter { it.language == FRENCH }.flatMap { translation ->
                translation.translated.texts().flatMap { (key, value) ->
                    // A placeholder is not punctuation; a literal "%%" is a percent sign.
                    val text = value.replace(PLACEHOLDER) { if (it.value == "%%") "%" else "X" }
                        .replace(FRENCH_NOT_PUNCTUATION, "X")
                    val label = "${translation.label}: $key"
                    val missing = FRENCH_MISSING_NO_BREAK_SPACE.findAll(text)
                        .map { it.value }
                        .toSet()
                    listOfNotNull(
                        "$label has no no-break space (U+00A0) at French punctuation $missing: $text"
                            .takeIf { missing.isNotEmpty() },
                        "$label has an ASCII apostrophe (’ U+2019)".takeIf { '\'' in value }
                    )
                }
            }
        )
    }

    @Test
    fun `Plurals have one, many and other, many equal to other`() {
        assertNoProblems(
            translations().filter { it.language in LANGUAGES_WITH_MANY }.flatMap { translation ->
                translation.translated.plurals.flatMap { (key, items) ->
                    val missing = REQUIRED_QUANTITIES - items.keys
                    val label = "${translation.label}: plural $key"
                    listOfNotNull(
                        "$label lacks $missing".takeIf { missing.isNotEmpty() },
                        "$label many differs from other"
                            .takeIf { "many" in items && items["many"] != items["other"] }
                    )
                }
            }
        )
    }

    private fun translations(): List<Translation> = translatedLanguages.flatMap { language ->
        englishFiles.map { it to translation(it, language) }.filter { (_, file) -> file.isFile }
            .map { (english, file) ->
                Translation(language, Strings.of(english, root), Strings.of(file, root))
            }
    }

    private fun namesProblems(translation: Translation): List<String> =
        Kind.entries.flatMap { kind ->
            val expected = translation.english.names(kind)
            val actual = translation.translated.names(kind)
            (expected - actual).map { "${translation.label}: missing ${kind.tag} $it" } +
                (actual - expected).map { "${translation.label}: extra ${kind.tag} $it" }
        } + translation.translated.untranslatable.map {
            "${translation.label}: $it is marked not translatable"
        }

    private fun placeholderProblems(translation: Translation): List<String> {
        val (_, english, translated) = translation
        val label = translation.label
        val problems = mutableListOf<String>()
        english.strings.forEach { (key, source) ->
            val value = translated.strings[key] ?: return@forEach
            if (placeholders(source) != placeholders(value)) {
                problems += "$label: $key placeholders ${placeholders(value)}, " +
                    "English ${placeholders(source)}"
            }
        }
        english.plurals.forEach { (key, source) ->
            val items = translated.plurals[key] ?: return@forEach
            val other = source["other"].orEmpty()
            if (placeholders(items["other"].orEmpty()) != placeholders(other)) {
                problems += "$label: plural $key other placeholders differ from English"
            }
            items.filterKeys { it != "other" }.forEach { (quantity, value) ->
                if (!placeholders(other).toSet().containsAll(placeholders(value))) {
                    problems += "$label: plural $key $quantity has a placeholder " +
                        "English other lacks"
                }
            }
        }
        english.arrays.forEach { (key, source) ->
            val items = translated.arrays[key] ?: return@forEach
            if (items.size != source.size) {
                problems += "$label: array $key has ${items.size} items, English ${source.size}"
            }
            source.zip(items).forEachIndexed { index, (from, to) ->
                if (placeholders(from) != placeholders(to)) {
                    problems += "$label: array $key item $index placeholders differ"
                }
            }
        }
        return problems
    }

    private fun placeholders(value: String): List<String> =
        PLACEHOLDER.findAll(value).map { it.value }.sorted().toList()

    private fun isUnreviewedCopy(value: String, source: String?, reviewed: Set<String>): Boolean =
        value.trim() == source?.trim() &&
            WORD.containsMatchIn(value.replace(PLACEHOLDER, " ")) &&
            value.trim() !in reviewed

    private fun translation(english: File, language: String) =
        File(resFolder(english), "values-$language/strings.xml")

    /** The `res` folder of an English `res/values/strings.xml`. */
    private fun resFolder(english: File): File = english.resolve("../..").normalize()

    /** A reviewed list of [language]; a language with none yet has nothing on it. */
    private fun listFile(language: String, name: String): List<String> =
        File(root, "app/src/test/resources/l10n/$language/$name").takeIf(File::isFile)
            ?.readLines().orEmpty()
            .map(String::trimEnd)
            .filter { it.isNotBlank() && !it.startsWith("#") }

    private fun assertNoProblems(problems: List<String>) {
        assertTrue(
            "${problems.size} localization problem(s):\n" + problems.joinToString("\n"),
            problems.isEmpty()
        )
    }

    private enum class Kind(val tag: String) {
        Single("string"),
        Quantity("plurals"),
        Items("string-array")
    }

    /** One module's English strings and their translation into [language]. */
    private data class Translation(
        val language: String,
        val english: Strings,
        val translated: Strings
    ) {
        /** "[es] features/…/values-es/strings.xml", so every message names the language. */
        val label: String get() = "[$language] ${translated.label}"
    }

    /**
     * One `strings.xml`, with the entries marked `translatable="false"` set apart: their names, and their texts for the
     * checks that hold in every language (check 8).
     */
    private class Strings(
        val label: String,
        val strings: Map<String, String>,
        val plurals: Map<String, Map<String, String>>,
        val arrays: Map<String, List<String>>,
        val untranslatable: List<String>,
        val untranslatableTexts: Map<String, String>
    ) {
        fun names(kind: Kind): Set<String> = when (kind) {
            Kind.Single -> strings.keys
            Kind.Quantity -> plurals.keys
            Kind.Items -> arrays.keys
        }

        /** Every text, keyed so that the English and translated entries line up. */
        fun texts(): Map<String, String> = strings +
            plurals.flatMap { (key, items) -> items.map { (q, v) -> "$key[$q]" to v } } +
            arrays.flatMap { (key, items) -> items.mapIndexed { i, v -> "$key[$i]" to v } }

        companion object {
            fun of(file: File, root: File): Strings {
                val resources = parse(file).documentElement
                val elements = childElements(resources)
                val (kept, untranslatable) = elements.partition {
                    it.getAttribute("translatable") != "false"
                }
                return Strings(
                    label = file.relativeTo(root).path,
                    strings = kept.filter { it.tagName == Kind.Single.tag }
                        .associate { it.getAttribute("name") to decoded(it.textContent) },
                    plurals = kept.filter { it.tagName == Kind.Quantity.tag }.associate { plural ->
                        plural.getAttribute("name") to childElements(plural)
                            .associate { it.getAttribute("quantity") to decoded(it.textContent) }
                    },
                    arrays = kept.filter { it.tagName == Kind.Items.tag }.associate { array ->
                        array.getAttribute("name") to
                            childElements(array).map { decoded(it.textContent) }
                    },
                    untranslatable = untranslatable.map { it.getAttribute("name") },
                    untranslatableTexts = untranslatable.flatMap { element ->
                        val name = element.getAttribute("name")
                        if (element.tagName == Kind.Single.tag) {
                            listOf(name to decoded(element.textContent))
                        } else {
                            childElements(element).mapIndexed { i, item ->
                                "$name[$i]" to decoded(item.textContent)
                            }
                        }
                    }.toMap()
                )
            }
        }
    }
}

/** A value as aapt2 compiles it: unescaped double quotes dropped, escapes decoded. */
private fun decoded(raw: String): String =
    ESCAPE.replace(raw.replace(UNESCAPED_QUOTE, "")) { match ->
        val escaped = match.groupValues[1]
        when {
            escaped.length == UNICODE_ESCAPE_LENGTH ->
                escaped.drop(1).toInt(HEX).toChar().toString()
            escaped == "n" -> "\n"
            escaped == "t" -> "\t"
            else -> escaped
        }
    }

private fun parse(file: File) =
    DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)

private fun childElements(parent: Element): List<Element> =
    (0 until parent.childNodes.length).mapNotNull { parent.childNodes.item(it) as? Element }

/**
 * The words of [value] longer than [limit] characters, as the gate counts them (design D6, cr-de round 2): composed
 * (NFC), so a decomposed umlaut does not split a word; joined by a hyphen, a non-breaking hyphen or a no-break space;
 * and with each placeholder counted as letters of its own length, so "%1$s-Sicherung" is one word. The words are given
 * as written.
 */
internal fun wordsOver(limit: Int, value: String): List<String> {
    val text = Normalizer.normalize(value, Normalizer.Form.NFC).replace(INVISIBLE_BREAKS, "")
    val placeholdersAsLetters = PLACEHOLDER.replace(text) { "x".repeat(it.value.length) }
    return WORD.findAll(placeholdersAsLetters)
        .filter { it.value.length > limit }
        .map { text.substring(it.range) }
        .toList()
}
