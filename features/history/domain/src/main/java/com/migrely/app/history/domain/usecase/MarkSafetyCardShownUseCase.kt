package com.migrely.app.history.domain.usecase

import com.migrely.app.architecture.domain.usecase.BackgroundExecutingUseCase
import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.history.domain.repository.MarkSafetyCardShownRepository

/** The "15 or more migraine days" notice appeared: no rating is asked for in the next 3 days (BRD D188, D306). */
class MarkSafetyCardShownUseCase(
    private val markSafetyCardShownRepository: MarkSafetyCardShownRepository,
    coroutineContextProvider: CoroutineContextProvider
) : BackgroundExecutingUseCase<Unit, Unit>(coroutineContextProvider) {
    override fun executeInBackground(request: Unit) =
        markSafetyCardShownRepository.markSafetyCardShown()
}
