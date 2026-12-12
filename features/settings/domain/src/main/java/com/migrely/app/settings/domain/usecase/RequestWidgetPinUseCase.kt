package com.migrely.app.settings.domain.usecase

import com.migrely.app.architecture.domain.usecase.BackgroundExecutingUseCase
import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.settings.domain.repository.RequestWidgetPinRepository

/**
 * Opens the launcher's own dialog to add the "Migraine started" widget (BRD D316 (7), EC-WID-21). Nothing is stored,
 * and nothing comes back: Migrely says nothing whether the widget is added or not.
 */
class RequestWidgetPinUseCase(
    private val requestWidgetPinRepository: RequestWidgetPinRepository,
    coroutineContextProvider: CoroutineContextProvider
) : BackgroundExecutingUseCase<Unit, Unit>(coroutineContextProvider) {
    override fun executeInBackground(request: Unit) = requestWidgetPinRepository.requestWidgetPin()
}
