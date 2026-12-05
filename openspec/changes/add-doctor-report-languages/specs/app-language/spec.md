## REMOVED Requirements

### Requirement: The paywall names the PDF's language
**Reason**: Before a purchase the PDF is in the app's language, so the "PDF is in English" line would be false
(BRD D309 (8), legal-finance-analyst PASS 2026-12-06).
**Migration**: `subscription_pdf_language_note` and `PdfLanguageNoteShownResolver` are removed; a phone language outside
the five gives an English app and an English PDF, which needs no line.
