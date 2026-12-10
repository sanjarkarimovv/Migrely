package com.migrely.app.attack.domain.usecase

import com.migrely.app.attack.domain.model.AddCustomTagRequestDomainModel
import com.migrely.app.attack.domain.model.AddCustomTagResultDomainModel
import com.migrely.app.attack.domain.model.AttackTagDomainModel
import com.migrely.app.attack.domain.model.CreateCustomTagResultDomainModel
import com.migrely.app.attack.domain.model.CustomTagCountResultDomainModel
import com.migrely.app.attack.domain.model.CustomTagDomainModel
import com.migrely.app.attack.domain.model.CustomTagLookupResultDomainModel
import com.migrely.app.attack.domain.model.CustomTagsResultDomainModel
import com.migrely.app.attack.domain.model.SymptomDomainModel
import com.migrely.app.attack.domain.model.TagKindDomainModel
import com.migrely.app.attack.domain.model.TriggerDomainModel
import com.migrely.app.attack.domain.model.WriteResultDomainModel
import com.migrely.app.attack.domain.model.customTag
import com.migrely.app.attack.domain.repository.CountActiveCustomTagsRepository
import com.migrely.app.attack.domain.repository.CreateCustomTagRepository
import com.migrely.app.attack.domain.repository.FindCustomTagRepository
import com.migrely.app.attack.domain.repository.GetCustomTagsOfKindRepository
import com.migrely.app.attack.domain.repository.GetTagNameRulesRepository
import com.migrely.app.attack.domain.repository.SelectAttackTagRepository
import com.migrely.app.attack.domain.repository.SetCustomTagArchivedRepository
import com.migrely.app.coroutine.CoroutineContextProvider
import com.migrely.app.names.domain.NameRules
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.given
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

class AddCustomTagUseCaseTest {
    private lateinit var classUnderTest: AddCustomTagUseCase
    private val findCustomTagRepository: FindCustomTagRepository = mock()
    private val getCustomTagsOfKindRepository: GetCustomTagsOfKindRepository = mock()
    private val getTagNameRulesRepository: GetTagNameRulesRepository = mock()
    private val countActiveCustomTagsRepository: CountActiveCustomTagsRepository = mock()
    private val createCustomTagRepository: CreateCustomTagRepository = mock()
    private val setCustomTagArchivedRepository: SetCustomTagArchivedRepository = mock()
    private val selectAttackTagRepository: SelectAttackTagRepository = mock()

    @Before
    fun setUp() {
        classUnderTest = AddCustomTagUseCase(
            findCustomTagRepository,
            getCustomTagsOfKindRepository,
            getTagNameRulesRepository,
            countActiveCustomTagsRepository,
            createCustomTagRepository,
            setCustomTagArchivedRepository,
            selectAttackTagRepository,
            CoroutineContextProvider.Default
        )
        given(
            selectAttackTagRepository.selectAttackTag(any(), any(), any())
        ).willReturn(WriteResultDomainModel.Written)
        given(
            findCustomTagRepository.customTag(any(), any())
        ).willReturn(CustomTagLookupResultDomainModel.None)
        given(countActiveCustomTagsRepository.activeCustomTagCount(any()))
            .willReturn(CustomTagCountResultDomainModel.Counted(3))
        given(getCustomTagsOfKindRepository.customTags(any()))
            .willReturn(CustomTagsResultDomainModel.Loaded(emptyList()))
        given(getTagNameRulesRepository.nameRules()).willReturn(NameRules.Plain)
        given(createCustomTagRepository.createCustomTag(any(), any(), any()))
            .willReturn(CreateCustomTagResultDomainModel.Created(customTag(id = "new")))
    }

    private fun givenStored(rules: NameRules, vararg tags: CustomTagDomainModel) {
        given(getTagNameRulesRepository.nameRules()).willReturn(rules)
        given(getCustomTagsOfKindRepository.customTags(TagKindDomainModel.Trigger))
            .willReturn(CustomTagsResultDomainModel.Loaded(tags.toList()))
    }

    private fun add(name: String, kind: TagKindDomainModel = TagKindDomainModel.Symptom) =
        classUnderTest.executeInBackground(AddCustomTagRequestDomainModel("a", kind, name))

    @Test
    fun `Given a new name when adding then creates it trimmed and selects it`() {
        val created = customTag(id = "n", name = "Jaw pain")
        given(
            createCustomTagRepository.createCustomTag(
                TagKindDomainModel.Symptom,
                "Jaw pain",
                "jaw pain"
            )
        )
            .willReturn(CreateCustomTagResultDomainModel.Created(created))

        val actual = add("  Jaw pain ")

        assertEquals(AddCustomTagResultDomainModel.Added(created), actual)
        verify(selectAttackTagRepository).selectAttackTag(
            "a",
            AttackTagDomainModel.Symptom(SymptomDomainModel.Custom(created)),
            true
        )
    }

    @Test
    fun `Given the same name in another case when adding then reuses the existing tag`() {
        val existing = customTag(id = "e", name = "Jaw pain")
        given(findCustomTagRepository.customTag(TagKindDomainModel.Symptom, "jaw pain"))
            .willReturn(CustomTagLookupResultDomainModel.Found(existing))

        val actual = add("jaw PAIN ")

        assertEquals(AddCustomTagResultDomainModel.Added(existing), actual)
        verify(createCustomTagRepository, never()).createCustomTag(any(), any(), any())
    }

    @Test
    fun `Given an archived match when adding then brings it back to the list`() {
        val archived =
            customTag(
                id = "e",
                kind = TagKindDomainModel.Trigger,
                name = "Perfume",
                archived = true
            )
        given(findCustomTagRepository.customTag(TagKindDomainModel.Trigger, "perfume"))
            .willReturn(CustomTagLookupResultDomainModel.Found(archived))
        given(
            setCustomTagArchivedRepository.setCustomTagArchived("e", false)
        ).willReturn(WriteResultDomainModel.Written)

        val actual = add("Perfume", TagKindDomainModel.Trigger)

        val restored = archived.copy(archived = false)
        assertEquals(AddCustomTagResultDomainModel.Added(restored), actual)
        verify(selectAttackTagRepository).selectAttackTag(
            "a",
            AttackTagDomainModel.Trigger(TriggerDomainModel.Custom(restored)),
            true
        )
    }

    @Test
    fun `Given only spaces when adding then invalid`() {
        assertEquals(AddCustomTagResultDomainModel.Invalid, add("   "))
    }

    @Test
    fun `Given 41 characters when adding then invalid`() {
        assertEquals(AddCustomTagResultDomainModel.Invalid, add("x".repeat(41)))
    }

    @Test
    fun `Given 40 characters when adding then created`() {
        val name = "x".repeat(40)
        given(createCustomTagRepository.createCustomTag(any(), any(), any()))
            .willReturn(CreateCustomTagResultDomainModel.Created(customTag(name = name)))

        assertEquals(AddCustomTagResultDomainModel.Added(customTag(name = name)), add(name))
    }

    @Test
    fun `Given 100 active tags when adding a new one then limit reached`() {
        given(countActiveCustomTagsRepository.activeCustomTagCount(TagKindDomainModel.Symptom))
            .willReturn(CustomTagCountResultDomainModel.Counted(100))

        assertEquals(AddCustomTagResultDomainModel.LimitReached, add("Jaw pain"))
        verify(createCustomTagRepository, never()).createCustomTag(any(), any(), any())
    }

    @Test
    fun `Given storage is full when creating then storage full`() {
        given(createCustomTagRepository.createCustomTag(any(), any(), any()))
            .willReturn(CreateCustomTagResultDomainModel.StorageFull)

        assertEquals(AddCustomTagResultDomainModel.StorageFull, add("Jaw pain"))
    }

    @Test
    fun `Given 100 active tags and an archived match when adding then limit reached`() {
        val archived = customTag(id = "e", name = "Jaw pain", archived = true)
        given(findCustomTagRepository.customTag(TagKindDomainModel.Symptom, "jaw pain"))
            .willReturn(CustomTagLookupResultDomainModel.Found(archived))
        given(countActiveCustomTagsRepository.activeCustomTagCount(TagKindDomainModel.Symptom))
            .willReturn(CustomTagCountResultDomainModel.Counted(100))

        assertEquals(AddCustomTagResultDomainModel.LimitReached, add("Jaw pain"))
        verify(setCustomTagArchivedRepository, never()).setCustomTagArchived(any(), any())
    }

    /** EC-L10N-91: every spelling of a stored Uzbek name reuses it; the typed name is never stored or rewritten. */
    @Test
    fun `Given the Uzbek app and a stored tag when adding another spelling then reuses it`() {
        val stored =
            customTag(id = "tea", kind = TagKindDomainModel.Trigger, name = "O\u02BBzbek choyi")
        givenStored(NameRules.Uzbek, customTag(id = "x", kind = TagKindDomainModel.Trigger), stored)
        val spellings = listOf(
            "\u00D6zbek \u00E7oyi",
            "O'zbek choyi",
            "O\u2018zbek choyi",
            "Ozbek choyi",
            "O\u0308zbek \u00E7oyi"
        )

        spellings.forEach {
            assertEquals(
                it,
                AddCustomTagResultDomainModel.Added(stored),
                add(it, TagKindDomainModel.Trigger)
            )
        }
        verify(createCustomTagRepository, never()).createCustomTag(any(), any(), any())
    }

    @Test
    fun `Given the Uzbek app and an archived other spelling when adding then brings it back`() {
        val stored =
            customTag(id = "tea", kind = TagKindDomainModel.Trigger, name = "Choy", archived = true)
        givenStored(NameRules.Uzbek, stored)
        given(setCustomTagArchivedRepository.setCustomTagArchived("tea", false))
            .willReturn(WriteResultDomainModel.Written)

        val actual = add("\u00C7oy", TagKindDomainModel.Trigger)

        assertEquals(AddCustomTagResultDomainModel.Added(stored.copy(archived = false)), actual)
    }

    @Test
    fun `Given German then schon is a new tag beside schön`() {
        givenStored(
            NameRules.Plain,
            customTag(id = "s", kind = TagKindDomainModel.Trigger, name = "sch\u00F6n")
        )

        add("schon", TagKindDomainModel.Trigger)

        verify(
            createCustomTagRepository
        ).createCustomTag(TagKindDomainModel.Trigger, "schon", "schon")
    }

    @Test
    fun `Given English then Bob's with another apostrophe reuses Bob’s`() {
        val stored =
            customTag(id = "b", kind = TagKindDomainModel.Trigger, name = "Bob\u2019s party")
        givenStored(NameRules.Plain, stored)

        assertEquals(
            AddCustomTagResultDomainModel.Added(stored),
            add("Bob's party", TagKindDomainModel.Trigger)
        )
    }

    @Test
    fun `Given the tags cannot be read for the check when adding then failed`() {
        given(
            getCustomTagsOfKindRepository.customTags(any())
        ).willReturn(CustomTagsResultDomainModel.Failed)

        assertEquals(AddCustomTagResultDomainModel.Failed, add("Jaw pain"))
        verify(createCustomTagRepository, never()).createCustomTag(any(), any(), any())
    }
}
