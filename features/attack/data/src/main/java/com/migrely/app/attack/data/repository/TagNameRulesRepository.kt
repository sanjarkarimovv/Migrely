package com.migrely.app.attack.data.repository

import com.migrely.app.attack.domain.repository.GetTagNameRulesRepository
import com.migrely.app.datasource.language.datasource.ScreenLanguageDataSource
import com.migrely.app.names.domain.NameRules

/** Uzbek's rules for tag names while the screens are in Uzbek, the plain ones otherwise (design D11). */
class TagNameRulesRepository(private val screenLanguageDataSource: ScreenLanguageDataSource) :
    GetTagNameRulesRepository {
    override fun nameRules(): NameRules =
        if (screenLanguageDataSource.screenLanguage() == UZBEK) NameRules.Uzbek else NameRules.Plain

    private companion object {
        const val UZBEK = "uz"
    }
}
