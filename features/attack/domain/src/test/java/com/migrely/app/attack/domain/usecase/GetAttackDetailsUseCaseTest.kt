package com.migrely.app.attack.domain.usecase

import com.migrely.app.attack.domain.model.AllDaySwitchDomainModel
import com.migrely.app.attack.domain.model.AttackDetailsDomainModel
import com.migrely.app.attack.domain.model.AttackDetailsLookupResultDomainModel
import com.migrely.app.attack.domain.model.AttackDetailsResultDomainModel
import com.migrely.app.attack.domain.model.AttackDetailsScreenDomainModel
import com.migrely.app.attack.domain.model.CurrentTimeDomainModel
import com.migrely.app.attack.domain.model.CustomTagsResultDomainModel
import com.migrely.app.attack.domain.model.FIXTURE_NOW
import com.migrely.app.attack.domain.model.FIXTURE_ZONE
import com.migrely.app.attack.domain.model.TagKindDomainModel
import com.migrely.app.attack.domain.model.attackDetails
import com.migrely.app.attack.domain.model.customTag
import com.migrely.app.attack.domain.repository.GetActiveCustomTagsRepository
import com.migrely.app.attack.domain.repository.GetAttackDetailsRepository
import com.migrely.app.attack.domain.repository.GetCurrentTimeRepository
import com.migrely.app.coroutine.CoroutineContextProvider
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.given
import org.mockito.kotlin.mock

class GetAttackDetailsUseCaseTest {
    private lateinit var classUnderTest: GetAttackDetailsUseCase
    private val getAttackDetailsRepository: GetAttackDetailsRepository = mock()
    private val getActiveCustomTagsRepository: GetActiveCustomTagsRepository = mock()
    private val getCurrentTimeRepository: GetCurrentTimeRepository = mock()

    @Before
    fun setUp() {
        classUnderTest = GetAttackDetailsUseCase(
            getAttackDetailsRepository,
            getActiveCustomTagsRepository,
            getCurrentTimeRepository,
            CoroutineContextProvider.Default
        )
        given(
            getCurrentTimeRepository.currentTime()
        ).willReturn(CurrentTimeDomainModel(FIXTURE_NOW, FIXTURE_ZONE))
    }

    @Test
    fun `Given the attack and tags load when executing then returns the screen`() {
        val symptom = customTag(id = "s", kind = TagKindDomainModel.Symptom)
        val trigger = customTag(id = "t", kind = TagKindDomainModel.Trigger, name = "Perfume")
        given(getAttackDetailsRepository.attackDetails("a"))
            .willReturn(AttackDetailsLookupResultDomainModel.Found(attackDetails()))
        given(getActiveCustomTagsRepository.activeCustomTags(TagKindDomainModel.Symptom))
            .willReturn(CustomTagsResultDomainModel.Loaded(listOf(symptom)))
        given(getActiveCustomTagsRepository.activeCustomTags(TagKindDomainModel.Trigger))
            .willReturn(CustomTagsResultDomainModel.Loaded(listOf(trigger)))

        val actual = classUnderTest.executeInBackground("a")

        assertEquals(
            AttackDetailsResultDomainModel.Loaded(
                AttackDetailsScreenDomainModel(
                    attackDetails(),
                    listOf(symptom),
                    listOf(trigger),
                    FIXTURE_NOW,
                    AllDaySwitchDomainModel.NotYet
                )
            ),
            actual
        )
    }

    @Test
    fun `Given the attack is gone when executing then not found`() {
        given(getAttackDetailsRepository.attackDetails("a"))
            .willReturn(AttackDetailsLookupResultDomainModel.NotFound)

        assertEquals(
            AttackDetailsResultDomainModel.NotFound,
            classUnderTest.executeInBackground("a")
        )
    }

    @Test
    fun `Given custom tags fail to load when executing then failed`() {
        given(getAttackDetailsRepository.attackDetails("a"))
            .willReturn(AttackDetailsLookupResultDomainModel.Found(attackDetails()))
        given(getActiveCustomTagsRepository.activeCustomTags(TagKindDomainModel.Symptom))
            .willReturn(CustomTagsResultDomainModel.Failed)

        assertEquals(AttackDetailsResultDomainModel.Failed, classUnderTest.executeInBackground("a"))
    }

    private fun allDaySwitchOf(attack: AttackDetailsDomainModel): AllDaySwitchDomainModel {
        given(getAttackDetailsRepository.attackDetails("a"))
            .willReturn(AttackDetailsLookupResultDomainModel.Found(attack))
        given(getActiveCustomTagsRepository.activeCustomTags(TagKindDomainModel.Symptom))
            .willReturn(CustomTagsResultDomainModel.Loaded(emptyList()))
        given(getActiveCustomTagsRepository.activeCustomTags(TagKindDomainModel.Trigger))
            .willReturn(CustomTagsResultDomainModel.Loaded(emptyList()))
        val loaded = classUnderTest.executeInBackground(
            "a"
        ) as AttackDetailsResultDomainModel.Loaded
        return loaded.screen.allDay
    }

    @Test
    fun `Given an attack in progress when executing then all day is not offered`() {
        assertEquals(
            AllDaySwitchDomainModel.NotOffered,
            allDaySwitchOf(attackDetails(end = null))
        )
    }

    @Test
    fun `Given an attack that started today when executing then all day is not yet possible`() {
        // 14:00 to 17:00 on 23 October in Tashkent; it is 20:00 there.
        assertEquals(AllDaySwitchDomainModel.NotYet, allDaySwitchOf(attackDetails()))
    }

    @Test
    fun `Given a timed attack of an earlier day when executing then all day is off`() {
        // 14:00 to 17:00 on 20 October in Tashkent.
        val attack = attackDetails(
            start = Instant.parse("2026-10-20T09:00:00Z"),
            end = Instant.parse("2026-10-20T12:00:00Z")
        )

        assertEquals(AllDaySwitchDomainModel.Off, allDaySwitchOf(attack))
    }

    @Test
    fun `Given an all-day attack when executing then all day is on with its date and yesterday`() {
        // 20 October 00:00 to 23:59 in Tashkent.
        val attack = attackDetails(
            start = Instant.parse("2026-10-19T19:00:00Z"),
            end = Instant.parse("2026-10-20T18:59:00Z")
        )

        assertEquals(
            AllDaySwitchDomainModel.On(
                date = LocalDate.parse("2026-10-20"),
                latestDate = LocalDate.parse("2026-10-22")
            ),
            allDaySwitchOf(attack)
        )
    }

    @Test
    fun `Given an all-day attack logged in Tashkent read in Berlin when executing then still on`() {
        // The phone's zone plays no part: the attack's own zone decides (BRD D308 (10)).
        given(getCurrentTimeRepository.currentTime())
            .willReturn(CurrentTimeDomainModel(FIXTURE_NOW, ZoneId.of("Europe/Berlin")))
        val attack = attackDetails(
            start = Instant.parse("2026-10-19T19:00:00Z"),
            end = Instant.parse("2026-10-20T18:59:00Z")
        )

        assertEquals(
            AllDaySwitchDomainModel.On(
                LocalDate.parse("2026-10-20"),
                LocalDate.parse("2026-10-22")
            ),
            allDaySwitchOf(attack)
        )
    }
}
