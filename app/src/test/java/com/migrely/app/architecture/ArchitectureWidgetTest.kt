package com.migrely.app.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.verify.assertFalse
import org.junit.Test

/**
 * The home-screen widget is stateless (BRD D316 (3), design D3): it never reads the diary, so it cannot show an
 * attack, go stale after process death, or touch the database from the launcher's broadcast.
 */
class ArchitectureWidgetTest {
    @Test
    fun `The widget reads no datasource, database, domain or WorkManager`() {
        Konsist.scopeFromPackage("com.migrely.app.widget..", sourceSetName = "main")
            .files
            .assertFalse { file ->
                file.imports.any { import ->
                    FORBIDDEN.any { import.name.startsWith(it) }
                }
            }
    }

    private companion object {
        val FORBIDDEN = listOf(
            "com.migrely.app.datasource.",
            "androidx.room.",
            "androidx.work.",
            "com.migrely.app.home.",
            "com.migrely.app.attack."
        )
    }
}
