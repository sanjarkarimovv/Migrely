# Tasks

- BRD: D315, EC-REP-26 to EC-REP-37.
- Gate: `./gradlew assembleDebug test ktlintCheck detekt lint`.
- Evidence goes in `migrely-work/pdf-clinical-t103/`.
- Before task 4: ux-designer gives the column weights and partial-row typography, and medical-reviewer passes the
  strings.

## 0. Review before code

- [ ] 0.1 ux-designer writes `docs/ux/t103-month-table.md`. It covers:
  - the column weights, A4 and Letter;
  - how a partial month row reads;
  - the final English for the 3 new keys;
  - the check that "Nothing logged" reads right in a count cell.
  Verify: the file exists on this branch.
- [ ] 0.2 medical-reviewer PASS on the 3 new keys in 6 languages, on the 3 reused keys in their new place, and on the
  no-trend rule (D315 (5)). Verify: the PASS is recorded in `docs/ux/t103-month-table.md`.

## 1. Domain

- [ ] 1.1 Add `ReportMonthRowDomainModel`, `ReportMonthCountsDomainModel` and `ReportDomainModel.monthRows`.
  `ReportCalculator.monthRows` shares the summary's date sets (design D1). Tests:
  - every scenario of the spec;
  - the totals invariant on seeded random records;
  - no rows for a single month.
  Verify: `./gradlew :features:report:domain:test` green, and a mutation that counts whole months turns it red.
- [ ] 1.2 `CreateReportUseCase` fills `monthRows`. Verify: its test asserts rows for a 3-month period.

## 2. Data

- [ ] 2.1 Add the `ReportText` keys `HeadingMonths`, `ColumnMonth` and `ColumnDaysInReport`. `ReportDocumentMapper` adds
  the heading and the table after the summary, with no `shortenedNote`, and puts "Nothing logged" in empty months.
  Tests: block order, the single-month case, empty months, integer formatting in de and fr.
  Verify: `./gradlew :features:report:data:test` green.

## 3. Strings

- [ ] 3.1 Add `pdf_heading_months`, `pdf_col_month` and `pdf_col_days_in_report` to `features/report/ui` `values`, `-de`,
  `-es`, `-pt`, `-fr` and `-uz` (Uzbek in the new alphabet, D312). Map them in `app/.../ResourceReportStrings.kt`.
  Verify: the gate's translation check passes, and removing one `-uz` key turns it red.

## 4. Layout checks

- [ ] 4.1 Extend `ReportLanguagesFittingTest` and `ReportDocumentDataSourceImplTest` with:
  - the month table in 6 languages on A4 and Letter;
  - 24 months with 900 attacks and notes, at 50 pages or fewer.
  Verify: `ANDROID_SERIAL=emulator-5570 ./gradlew :datasource:implementation:connectedDebugAndroidTest` green for those
  classes.

## 5. Verify

- [ ] 5.1 Run the gate. Verify: `./gradlew assembleDebug test ktlintCheck detekt lint` exits 0, with the log saved.
- [ ] 5.2 Device walk on emulator-5570 (API 36), plus one report on API 26. Make 3-month reports in en, de and uz, and
  12- and 24-month custom ranges. Check the rows against History's month summaries and the summary totals, and record
  the 6 PDFs as evidence. Verify: the PDFs and a notes file are in the evidence folder.
- [ ] 5.3 `:app:checkReleasePermissions` passes, unchanged. Verify: the command exits 0.
- [ ] 5.4 code-reviewer, then qa-engineer on the diff (time-boxed, handbook §1a). Verify: the review and the Go/No-Go
  record are linked in the PR.

## 6. Docs

- [ ] 6.1 Archive the change into `openspec/specs/doctor-report`, and mark BRD §13 row 75 as done. Verify:
  `openspec validate --strict` passes after the archive.
