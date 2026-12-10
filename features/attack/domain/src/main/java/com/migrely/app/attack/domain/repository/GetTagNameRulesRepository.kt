package com.migrely.app.attack.domain.repository

import com.migrely.app.names.domain.NameRules

interface GetTagNameRulesRepository {
    /** The rules two tag names are compared by: Uzbek's when the screens are in Uzbek (BRD D312 (17) (b)). */
    fun nameRules(): NameRules
}
