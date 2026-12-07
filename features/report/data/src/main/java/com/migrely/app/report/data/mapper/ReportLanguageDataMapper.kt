package com.migrely.app.report.data.mapper

import com.migrely.app.report.domain.model.ReportLanguageDomainModel

/** A PDF language and its stored tag, the language subtag of the app's resources (BRD D309 (1)). */
class ReportLanguageDataMapper {
    fun toData(language: ReportLanguageDomainModel): String = when (language) {
        ReportLanguageDomainModel.English -> ENGLISH
        ReportLanguageDomainModel.German -> GERMAN
        ReportLanguageDomainModel.Spanish -> SPANISH
        ReportLanguageDomainModel.Portuguese -> PORTUGUESE
        ReportLanguageDomainModel.French -> FRENCH
        ReportLanguageDomainModel.Uzbek -> UZBEK
    }

    /** Null for a tag this version does not make PDFs in, so it reads as no pick. */
    fun toDomain(tag: String): ReportLanguageDomainModel? = when (tag) {
        ENGLISH -> ReportLanguageDomainModel.English
        GERMAN -> ReportLanguageDomainModel.German
        SPANISH -> ReportLanguageDomainModel.Spanish
        PORTUGUESE -> ReportLanguageDomainModel.Portuguese
        FRENCH -> ReportLanguageDomainModel.French
        UZBEK -> ReportLanguageDomainModel.Uzbek
        else -> null
    }

    private companion object {
        const val ENGLISH = "en"
        const val GERMAN = "de"
        const val SPANISH = "es"
        const val PORTUGUESE = "pt"
        const val FRENCH = "fr"
        const val UZBEK = "uz"
    }
}
