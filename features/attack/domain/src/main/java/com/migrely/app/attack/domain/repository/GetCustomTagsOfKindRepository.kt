package com.migrely.app.attack.domain.repository

import com.migrely.app.attack.domain.model.CustomTagsResultDomainModel
import com.migrely.app.attack.domain.model.TagKindDomainModel

interface GetCustomTagsOfKindRepository {
    /** Every tag of [kind], archived ones included, for the duplicate check (design D11). */
    fun customTags(kind: TagKindDomainModel): CustomTagsResultDomainModel
}
