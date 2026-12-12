package com.migrely.app.datasource.report.datasource

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.migrely.app.datasource.report.layout.ReportPageLayout
import com.migrely.app.datasource.report.layout.fittedBlocks
import com.migrely.app.datasource.report.model.ReportBlockDataModel
import com.migrely.app.datasource.report.model.ReportColumnDataModel
import com.migrely.app.datasource.report.model.ReportDayLevelDataModel
import com.migrely.app.datasource.report.model.ReportDocumentDataModel
import com.migrely.app.datasource.report.model.ReportFactDataModel
import com.migrely.app.datasource.report.model.ReportFollowedTableDataModel
import com.migrely.app.datasource.report.model.ReportHeatMonthDataModel
import com.migrely.app.datasource.report.model.ReportLegendDataModel
import com.migrely.app.datasource.report.model.ReportPaperDataModel
import java.io.File
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

private val WEEKDAYS = listOf("S", "M", "T", "W", "T", "F", "S")

/** Reports drawn with `PdfDocument` into the cache (change add-doctor-report). */
@RunWith(AndroidJUnit4::class)
class ReportDocumentDataSourceImplTest {
    private val cache =
        File(
            ApplicationProvider.getApplicationContext<android.content.Context>().cacheDir,
            "report-test"
        )
    private val written = mutableListOf<File>()
    private val classUnderTest = ReportDocumentDataSourceImpl(cache) { file ->
        written += file
        "content://test/${file.name}"
    }

    @Before
    fun setUp() {
        cache.deleteRecursively()
    }

    private fun document(
        rows: Int,
        maxPages: Int = 50,
        paper: ReportPaperDataModel = ReportPaperDataModel.A4
    ) = ReportDocumentDataModel(
        fileName = "migrely-report-2026-10-25.pdf",
        paper = paper,
        footer = "Patient-entered data. Not a diagnosis.",
        pageLabel = "Page %1\$d of %2\$d",
        maxPages = maxPages,
        blocks = listOf(
            ReportBlockDataModel.Title("Migraine diary report"),
            ReportBlockDataModel.Facts(
                listOf(ReportFactDataModel("Migraine days a month", "5.9"))
            ),
            ReportBlockDataModel.Heading("Calendar"),
            ReportBlockDataModel.HeatMap(
                weekdays = WEEKDAYS,
                months = List(3) { month ->
                    ReportHeatMonthDataModel(
                        "Month $month",
                        leadingEmptyDays = month,
                        levels = List(31) { ReportDayLevelDataModel.entries[it % 6] }
                    )
                },
                legend = ReportDayLevelDataModel.entries.drop(1).map {
                    ReportLegendDataModel(it, it.name)
                }
            ),
            ReportBlockDataModel.PageBreak,
            ReportBlockDataModel.Heading("Attacks"),
            ReportBlockDataModel.Table(
                columns = listOf(
                    ReportColumnDataModel("Start", 2f),
                    ReportColumnDataModel("Note", 3f)
                ),
                rows = List(rows) {
                    listOf("2026-10-${it % 28 + 1} 09:00", "Ko‘p uxlamadim, «shovqin» $it")
                },
                shortenedNote = "Showing the latest %1\$d of %2\$d attacks."
            )
        )
    )

    private fun pagesOf(file: File): Int =
        PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)).use {
            it.pageCount
        }

    @Test
    fun whenWritten_thenAFinishedFileAndItsUri_andNothingPartial() {
        val uri = classUnderTest.write(document(rows = 10))

        val file = written.single()
        assertEquals("content://test/migrely-report-2026-10-25.pdf", uri)
        assertEquals("reports", file.parentFile!!.parentFile!!.name)
        assertTrue(file.length() > 0)
        assertEquals(2, pagesOf(file))
        assertFalse(File(file.parentFile, file.name + ".partial").exists())
    }

    @Test
    fun givenTooManyAttacks_whenWritten_thenTheReportStaysWithinItsPages() {
        classUnderTest.write(document(rows = 3_000, maxPages = 6))

        assertEquals(6, pagesOf(written.single()))
    }

    @Test
    fun givenLetterPaper_whenWritten_thenLetterPages() {
        classUnderTest.write(document(rows = 1, paper = ReportPaperDataModel.Letter))

        PdfRenderer(
            ParcelFileDescriptor.open(written.single(), ParcelFileDescriptor.MODE_READ_ONLY)
        ).use {
            it.openPage(0).use { page -> assertEquals(612 to 792, page.width to page.height) }
        }
    }

    @Test
    fun whenCleaningUp_thenPartialAndDayOldFilesGo_andTodaysStay() {
        val directory = File(cache, "reports").apply { mkdirs() }
        val now = Instant.parse("2026-10-25T10:00:00Z")
        val partial = File(directory, "a.pdf.partial").apply { writeText("x") }
        val old = File(directory, "old.pdf").apply {
            writeText("x")
            setLastModified(now.minusSeconds(90_000).toEpochMilli())
        }
        val fresh = File(directory, "fresh.pdf").apply {
            writeText("x")
            setLastModified(now.minusSeconds(3_600).toEpochMilli())
        }

        classUnderTest.cleanUp(now)

        assertEquals(listOf(false, false, true), listOf(partial, old, fresh).map(File::exists))
    }

    @Test
    fun givenTwoReportsTheSameDay_whenWritten_thenEachHasItsOwnFile() {
        classUnderTest.write(document(rows = 1))
        classUnderTest.write(document(rows = 2))

        assertEquals(2, written.map { it.absolutePath }.toSet().size)
        assertTrue(written.all(File::exists))
    }

    @Test
    fun givenMoreMonthsThanPagesAllow_whenWritten_thenTheLastPagesAreCutAtTheLimit() {
        val months = List(120) { month ->
            ReportHeatMonthDataModel("Month $month", 0, List(30) { ReportDayLevelDataModel.Mild })
        }
        val long = document(rows = 0, maxPages = 3).copy(
            blocks = listOf(ReportBlockDataModel.HeatMap(WEEKDAYS, months, emptyList()))
        )

        classUnderTest.write(long)

        assertEquals(3, pagesOf(written.single()))
    }

    @Test
    fun givenAVeryLongNote_whenWritten_thenItsRowStillFitsOnAPage() {
        val note = List(2_000) { "line $it" }.joinToString("\n")
        val tall = document(rows = 0).copy(
            blocks = listOf(
                ReportBlockDataModel.Table(
                    columns = listOf(ReportColumnDataModel("Note", 1f)),
                    rows = listOf(listOf(note)),
                    shortenedNote = null
                )
            )
        )

        classUnderTest.write(tall)

        assertEquals(1, pagesOf(written.single()))
    }

    @Test
    fun whenCleaningUp_thenOldReportsInTheirFoldersGoToo() {
        classUnderTest.write(document(rows = 1))
        val file = written.single()
        file.setLastModified(Instant.parse("2026-10-20T10:00:00Z").toEpochMilli())

        classUnderTest.cleanUp(Instant.parse("2026-10-25T10:00:00Z"))

        assertFalse(file.exists())
        assertFalse(file.parentFile!!.exists())
    }

    /**
     * The heaviest report (D315 (8), EC-REP-31): 24 months, 900 migraines each with a note. It stays within 50 pages;
     * the month table keeps all 25 rows, and only the migraines and their notes are shortened, each saying so.
     */
    @Test
    fun givenTwentyFourHeavyMonthsWithNotes_whenWritten_thenAtMost50Pages_andTheMonthTableWhole() {
        val monthTable = ReportBlockDataModel.Table(
            columns = listOf(
                ReportColumnDataModel("Month", 1.2f),
                ReportColumnDataModel("Days in this report", 1f),
                ReportColumnDataModel("Migraine days", 1f),
                ReportColumnDataModel("Days with attack medication", 1.4f)
            ),
            rows = List(25) {
                listOf("12\u00A0–\u00A030 September 2026", "19", "Nothing logged", "31")
            }
        )
        val migraines = ReportBlockDataModel.Table(
            columns = List(8) { ReportColumnDataModel("Column $it", 1f) },
            rows = List(900) {
                listOf(
                    "1 Oct 2026, 09:00",
                    "2 h 5 min",
                    "7 · Severe",
                    "Bed rest",
                    "Left side",
                    "Nausea, Aura",
                    "Stress",
                    "Ibuprofen 400 mg"
                )
            },
            shortenedNote = "Showing the latest %1\$d of %2\$d migraines."
        )
        val notes = ReportBlockDataModel.Table(
            columns = listOf(ReportColumnDataModel("Date", 1f), ReportColumnDataModel("Note", 5f)),
            rows = List(900) {
                listOf(
                    "1 Oct 2026",
                    "Slept badly, stress at work, skipped lunch. ".repeat(3) + it
                )
            },
            follows = ReportFollowedTableDataModel(
                migraines,
                List(900) {
                    it
                },
                "Notes from the latest %1\$d migraines."
            )
        )
        val heavy = document(rows = 0).copy(
            blocks = listOf(
                ReportBlockDataModel.Title("Migraine diary report"),
                ReportBlockDataModel.Facts(
                    List(7) {
                        ReportFactDataModel("Fact $it", "5.9 (18 days in all)")
                    }
                ),
                ReportBlockDataModel.Heading("Month by month"),
                monthTable,
                ReportBlockDataModel.Heading("Calendar"),
                ReportBlockDataModel.HeatMap(
                    WEEKDAYS,
                    List(25) {
                        ReportHeatMonthDataModel(
                            "Month $it",
                            it % 7,
                            List(30) {
                                ReportDayLevelDataModel.Severe
                            }
                        )
                    },
                    emptyList()
                ),
                ReportBlockDataModel.PageBreak,
                ReportBlockDataModel.Heading("Migraines"),
                migraines,
                ReportBlockDataModel.Heading("Notes"),
                notes
            )
        )

        val layout = ReportPageLayout(heavy)
        val fitted = fittedBlocks(heavy.blocks, heavy.maxPages, layout::pageCount)
        classUnderTest.write(heavy)

        assertTrue(pagesOf(written.single()) <= 50)
        assertTrue(fitted.any { it === monthTable })
        assertEquals(25, (fitted[3] as ReportBlockDataModel.Table).rows.size)
        val tables = fitted.filterIsInstance<ReportBlockDataModel.Table>()
        assertTrue(tables[1].rows.size < 900)
        assertTrue(tables[2].rows.size < 900)
        assertTrue(
            fitted.filterIsInstance<ReportBlockDataModel.Paragraph>().map { it.text }.toString(),
            fitted.filterIsInstance<ReportBlockDataModel.Paragraph>().size == 2
        )
    }

    /**
     * A heading never stays alone at a page's foot (walk T103, ux §5): with a 13-row month table above it, "Calendar"
     * goes over with its first row of months, so page 1 is the same as when a page break comes before it.
     */
    @Test
    fun givenRoomForAHeadingButNotItsCalendarRow_whenWritten_thenTheHeadingGoesOverWithIt() {
        val table = { rows: Int ->
            ReportBlockDataModel.Table(
                columns = listOf(
                    ReportColumnDataModel("Month", 1f),
                    ReportColumnDataModel("Days", 1f)
                ),
                rows = List(rows) { listOf("October 2026", "31") }
            )
        }
        val layout = ReportPageLayout(document(rows = 0))
        val rows = (1..200).last {
            layout.pageCount(listOf(table(it), ReportBlockDataModel.Heading("Calendar"))) ==
                1
        }
        val heatMap = ReportBlockDataModel.HeatMap(
            WEEKDAYS,
            List(3) {
                ReportHeatMonthDataModel("Month $it", 0, List(31) { ReportDayLevelDataModel.Mild })
            },
            emptyList()
        )
        val together = listOf(table(rows), ReportBlockDataModel.Heading("Calendar"), heatMap)
        val broken =
            listOf(
                table(rows),
                ReportBlockDataModel.PageBreak,
                ReportBlockDataModel.Heading("Calendar"),
                heatMap
            )

        classUnderTest.write(document(rows = 0).copy(blocks = together))
        classUnderTest.write(document(rows = 0).copy(blocks = broken))

        val (first, second) = written.map { firstPageOf(it) }
        assertEquals(2, written.map(::pagesOf).distinct().single())
        assertTrue("the heading stayed on page 1", first.sameAs(second))
    }

    private fun firstPageOf(file: File): Bitmap = PdfRenderer(
        ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    ).use { pdf ->
        pdf.openPage(0).use { page ->
            Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888).also {
                it.eraseColor(android.graphics.Color.WHITE)
                page.render(it, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            }
        }
    }
}
