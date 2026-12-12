package com.migrely.app.ui.main

import android.content.Intent
import com.migrely.app.ACTION_START_ATTACK

/** Whether the intent the app opens with asks for something the user just tapped. */
internal class LaunchTapRule {
    /**
     * True when "Migraine started" asks for an attack and the start is not decided yet. Once it is,
     * a recreated activity restores its back stack instead. After the last screen was closed with
     * Back, Recents hands the shortcut's intent back; that is not a tap and starts nothing (#385).
     */
    fun startsAttack(action: String?, flags: Int, startDecided: Boolean): Boolean =
        !startDecided && action == ACTION_START_ATTACK && isTap(flags)

    /** False for an intent Android hands back when the app is opened from Recents. */
    fun isTap(flags: Int): Boolean = flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY == 0
}
