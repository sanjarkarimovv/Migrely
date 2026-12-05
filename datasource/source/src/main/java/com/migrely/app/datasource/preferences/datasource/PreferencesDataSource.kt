package com.migrely.app.datasource.preferences.datasource

import com.migrely.app.datasource.preferences.model.AttackFrequencyDataModel
import com.migrely.app.datasource.preferences.model.EntitlementDataModel
import com.migrely.app.datasource.preferences.model.GoalDataModel
import com.migrely.app.datasource.preferences.model.LaunchedPurchaseDataModel
import com.migrely.app.datasource.preferences.model.PaywallTriggerDataModel
import com.migrely.app.datasource.preferences.model.ReviewRequestsDataModel
import com.migrely.app.datasource.preferences.model.ThemeDataModel
import kotlinx.coroutines.flow.Flow

/**
 * The app's own settings that are not health records (BRD D78): onboarding's answers, "Track periods" and the theme.
 * They stay on this phone and in Android's backup, and are not part of a JSON backup. Reads never fail; a write that is
 * not saved throws [com.migrely.app.datasource.exception.FileDataException]. Every function blocks.
 */
interface PreferencesDataSource {
    fun onboardingFinished(): Boolean

    fun finishOnboarding()

    /** Null until the user answers; a value this version does not know reads as null. */
    fun goal(): GoalDataModel?

    fun setGoal(goal: GoalDataModel)

    fun attackFrequency(): AttackFrequencyDataModel?

    fun setAttackFrequency(frequency: AttackFrequencyDataModel)

    /** On until the user turns it off (BRD D79). */
    fun periodTracking(): Boolean

    fun setPeriodTracking(on: Boolean)

    /** Dark until the user chooses (BRD D94); a value this version does not know reads as dark. */
    fun theme(): ThemeDataModel

    fun setTheme(theme: ThemeDataModel)

    /** The theme now, then again whenever it changes, until the collector stops. */
    fun themeChanges(): Flow<ThemeDataModel>

    /**
     * The premium entitlement as last decided (BRD D106), or null before the first check or when
     * what is stored cannot be read. The purchase itself stays in Google Play. Unlike the settings,
     * it is not in Android's backup: a new install asks Google Play again (D115).
     */
    fun entitlement(): EntitlementDataModel?

    fun setEntitlement(entitlement: EntitlementDataModel)

    /** The purchase last asked of Google Play's sheet, kept with the entitlement, or null. */
    fun launchedPurchase(): LaunchedPurchaseDataModel?

    /** Keeps [launched] before the sheet opens; null forgets it. */
    fun setLaunchedPurchase(launched: LaunchedPurchaseDataModel?)

    /** Whether a paywall has shown itself for [trigger] (BRD D110). */
    fun paywallShown(trigger: PaywallTriggerDataModel): Boolean

    /** When a paywall last showed itself, in epoch milliseconds, or null. */
    fun lastPaywallShownMillis(): Long?

    fun markPaywallShown(trigger: PaywallTriggerDataModel, atMillis: Long)

    /** The trial end, in epoch milliseconds, whose home banner was dismissed, or null (D111). */
    fun trialBannerDismissedFor(): Long?

    fun dismissTrialBanner(trialEndMillis: Long)

    /** How many times the app has asked for a rating, and when it last did (BRD D131). */
    fun reviewRequests(): ReviewRequestsDataModel

    /** Counts one request for a rating, made at [atMillis], in one write (BRD D131). */
    fun markReviewRequested(atMillis: Long)

    /**
     * When a safety card (the first-10 card, "Still going?" or the medication overuse card) last appeared, in epoch
     * milliseconds, or null. Kept with the review marks (BRD D188).
     */
    fun safetyCardLastShownMillis(): Long?

    fun markSafetyCardShown(atMillis: Long)

    /** Whether the doctor report names Migrely on its last page; on until the user turns it off (BRD D186). */
    fun reportCreditShown(): Boolean

    fun setReportCreditShown(on: Boolean)

    /**
     * The doctor report's language picked on its screen, a tag such as "de", or null until one is picked, while the
     * report follows the app's language (BRD D309 (1)). Kept in this file, so Android's backup carries it, "Delete all
     * data" clears it and the JSON export leaves it out.
     */
    fun reportLanguage(): String?

    fun setReportLanguage(tag: String)

    /**
     * The language picked in Settings on Android 8 to 12, as a language tag, or null when Migrely matches the phone
     * (BRD D310 (2)). Android 13 and newer keep the pick in the system instead, and this is only read there to move an
     * older pick across (design D2).
     */
    fun appLanguage(): String?

    /** Keeps [tag], or forgets the pick when it is null. */
    fun setAppLanguage(tag: String?)

    /**
     * Forgets every setting, so the app starts as on a new phone (BRD D96). The entitlement goes
     * too and is read from Google Play again at the next check (D112).
     */
    fun clear()
}
