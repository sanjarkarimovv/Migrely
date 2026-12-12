package com.migrely.app.settings.presentation.mapper

import com.migrely.app.settings.domain.model.AppLanguageDomainModel
import com.migrely.app.settings.domain.model.SettingsDomainModel
import com.migrely.app.settings.domain.model.ThemeDomainModel
import com.migrely.app.settings.presentation.model.AppLanguagePresentationModel
import com.migrely.app.settings.presentation.model.SettingsPresentationModel
import com.migrely.app.settings.presentation.model.ThemePresentationModel
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized

class SettingsPresentationMapperTest {
    @Test
    fun `When mapping then Track periods, the theme and the version as they are`() {
        listOf(true, false).forEach {
            assertEquals(
                SettingsPresentationModel(
                    it,
                    ThemePresentationModel.System,
                    AppLanguagePresentationModel.German,
                    "1.2.0",
                    true,
                    true
                ),
                SettingsPresentationMapper(
                    ThemePresentationMapper(),
                    AppLanguagePresentationMapper()
                ).toPresentation(
                    SettingsDomainModel(
                        it,
                        ThemeDomainModel.System,
                        AppLanguageDomainModel.German,
                        "1.2.0",
                        false,
                        true
                    )
                )
            )
        }
    }

    @Test
    fun `Share and rate show only when no attack is known to be in progress`() {
        mapOf(false to true, true to false, null to false).forEach { (attack, shown) ->
            assertEquals(
                "attack in progress: $attack",
                shown,
                SettingsPresentationMapper(
                    ThemePresentationMapper(),
                    AppLanguagePresentationMapper()
                ).toPresentation(
                    SettingsDomainModel(
                        true,
                        ThemeDomainModel.Dark,
                        AppLanguageDomainModel.MatchPhone,
                        "1.4.0",
                        attack,
                        true
                    )
                ).showShareAndRate
            )
        }
    }

    /** As Share and rate, and only where the launcher can pin (BRD D316, EC-WID-21). */
    @Test
    fun `The widget row shows only when no attack is known and the launcher can pin`() {
        listOf(
            Triple(false, true, true),
            Triple(false, false, false),
            Triple(true, true, false),
            Triple(null, true, false)
        ).forEach { (attack, supported, shown) ->
            assertEquals(
                "attack in progress: $attack, pin supported: $supported",
                shown,
                SettingsPresentationMapper(
                    ThemePresentationMapper(),
                    AppLanguagePresentationMapper()
                ).toPresentation(
                    SettingsDomainModel(
                        true,
                        ThemeDomainModel.Dark,
                        AppLanguageDomainModel.MatchPhone,
                        "1.9.0",
                        attack,
                        supported
                    )
                ).showWidgetRow
            )
        }
    }
}

@RunWith(Parameterized::class)
class ThemeMappersTest(
    private val domain: ThemeDomainModel,
    private val presentation: ThemePresentationModel
) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0} is {1}")
        fun parameters() = listOf(
            arrayOf(ThemeDomainModel.Dark, ThemePresentationModel.Dark),
            arrayOf(ThemeDomainModel.Light, ThemePresentationModel.Light),
            arrayOf(ThemeDomainModel.System, ThemePresentationModel.System)
        )
    }

    @Test
    fun `When mapping either way then the same theme`() {
        assertEquals(presentation, ThemePresentationMapper().toPresentation(domain))
        assertEquals(domain, ThemeDomainMapper().toDomain(presentation))
    }
}

@RunWith(Parameterized::class)
class AppLanguageMappersTest(
    private val domain: AppLanguageDomainModel,
    private val presentation: AppLanguagePresentationModel
) {
    companion object {
        @JvmStatic
        @Parameterized.Parameters(name = "{0} is {1}")
        fun parameters() = listOf(
            arrayOf(AppLanguageDomainModel.MatchPhone, AppLanguagePresentationModel.MatchPhone),
            arrayOf(AppLanguageDomainModel.English, AppLanguagePresentationModel.English),
            arrayOf(AppLanguageDomainModel.German, AppLanguagePresentationModel.German),
            arrayOf(AppLanguageDomainModel.Spanish, AppLanguagePresentationModel.Spanish),
            arrayOf(AppLanguageDomainModel.Portuguese, AppLanguagePresentationModel.Portuguese),
            arrayOf(AppLanguageDomainModel.French, AppLanguagePresentationModel.French),
            arrayOf(AppLanguageDomainModel.Uzbek, AppLanguagePresentationModel.Uzbek)
        )
    }

    @Test
    fun `When mapping either way then the same language`() {
        assertEquals(presentation, AppLanguagePresentationMapper().toPresentation(domain))
        assertEquals(domain, AppLanguageDomainMapper().toDomain(presentation))
    }
}
