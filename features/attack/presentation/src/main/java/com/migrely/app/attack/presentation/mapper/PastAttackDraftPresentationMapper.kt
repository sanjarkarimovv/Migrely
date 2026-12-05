package com.migrely.app.attack.presentation.mapper

import com.migrely.app.attack.domain.model.PastAttackDraftDomainModel
import com.migrely.app.attack.presentation.model.PastAttackDraftPresentationModel

class PastAttackDraftPresentationMapper {
    fun toPresentation(draft: PastAttackDraftDomainModel) = PastAttackDraftPresentationModel(
        start = draft.start,
        end = draft.end,
        zone = draft.zone,
        latestAllDayDate = draft.latestAllDayDate
    )
}
