package com.migrely.app.datasource.widget.datasource

/**
 * The launcher's own "add to home screen" dialog for Migrely's "Migraine started" widget (BRD D316, design D6). Nothing
 * is stored and nothing reports back: Migrely shows no message, whether the widget is added or not.
 */
interface HomeWidgetPinDataSource {
    /** Whether the launcher can pin a widget. Never fails: false when Android does not say. */
    fun isPinSupported(): Boolean

    /** Opens the launcher's dialog. Never fails: a launcher that cannot show it shows nothing. */
    fun requestPin()
}
